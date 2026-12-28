package com.lifeos.core.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.repository.RoomTransactionRunner
import com.lifeos.core.data.repository.TaskRepositoryImpl
import com.lifeos.core.domain.model.*
import java.nio.file.Files
import kotlin.test.*
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class WorkspaceJournalTest {
    private val day = LocalDate(2026, 12, 27)
    private val note = Topic(TopicId("n"), "درس", day, blocks = listOf(TopicBlock("b", BlockKind.TEXT, "نسخه اول")))
    private val task = Task(TaskId("t"), "تکلیف", TaskCategory.STUDY, TaskPriority.HIGH,
        topicId = note.id, subtasks = listOf(Subtask(SubtaskId("s"), "اول", true)), boardIndex = 2)
    private fun test(block: suspend (AppDatabase, WorkspaceJournal) -> Unit) = runTest {
        val db = newInMemoryDatabase()
        try { block(db, WorkspaceJournal(db)) } finally { db.close() }
    }

    @Test fun reopenAfterInvalidInputPreservesLastValidNoteAndDraft() = runTest {
        val dir = Files.createTempDirectory("journal-test")
        val path = dir.resolve("work.db").toString()
        fun open() = Room.databaseBuilder<AppDatabase>(path).setDriver(BundledSQLiteDriver()).build()
        val draft = WritingDraft(note.copy(blocks = listOf(TopicBlock("b", BlockKind.HEADING, "بعد"))), "", "۱۴۰")
        try {
            val db = open()
            try {
                WorkspaceJournal(db).apply {
                    save(note, 0L)
                    stage(draft.copy(deadline = "۱"), 10L)
                    stage(draft, 20L)
                }
            } finally { db.close() }
            val second = open()
            try {
                val store = WorkspaceJournal(second)
                assertEquals(note, second.topicDao().getAll().single().toDomain())
                assertEquals(draft, store.preview(store.library().single()).draft)
                store.save(draft.content, 30L, finishDraft = true)
                assertTrue(store.library().isEmpty())
                assertEquals(note, store.preview(store.history(note.id).single()).topic)
            } finally { second.close() }
        } finally { dir.toFile().deleteRecursively() }
    }

    @Test fun sameBatchCoalescesAndRestoringCanBeUndone() = test { db, store ->
        store.save(note, 10)
        store.save(note.copy(title = "دوم"), 20, "a")
        val latest = note.copy(title = "سوم")
        store.save(latest, 25, "a")
        store.save(latest, 26)
        val first = store.history(note.id).single()
        assertEquals(note, store.preview(first).topic)
        store.restoreTopic(first, 30) { it }
        assertEquals(note, db.topicDao().getAll().single().toDomain())
        val newest = store.history(note.id).first()
        assertEquals(latest, store.preview(newest).topic)
        store.restoreTopic(newest, 40) { it }
        assertEquals(latest, db.topicDao().getAll().single().toDomain())
        assertFails { store.purge(first) }
    }

    @Test fun limitIsPerDocumentAndDoesNotExpireTrash() = test { _, store ->
        val other = note.copy(id = TopicId("other"))
        store.save(other, 1)
        store.save(other.copy(title = "تغییر"), 2)
        store.trashTopic(other.id, 3)
        repeat(62) { store.save(note.copy(title = it.toString()), 1) }
        assertEquals(50, store.history(note.id).size)
        assertEquals("60", store.history(note.id).first().label)
        assertEquals(1, store.history(other.id).size)
        assertEquals(other.id.value, store.library().single().owner)
    }

    @Test fun folderWithChildrenCannotBeRemoved() = test { db, store ->
        val folder = Topic(TopicId("folder"), "پوشه", day, isFolder = true)
        store.save(folder, 0)
        store.save(note.copy(parentId = folder.id), 1)
        assertFails { store.trashTopic(folder.id, 2) }
        assertEquals(2, db.topicDao().getAll().size)
        assertTrue(store.library().isEmpty())
    }

    @Test fun restoringTaskKeepsSubtasksAndLinksAndRejectsStaleActions() = test { db, store ->
        store.save(note, 1)
        val tasks = TaskRepositoryImpl(db.taskDao(), RoomTransactionRunner(db))
        assertTrue(tasks.upsert(task).isSuccess)
        store.trashTask(task.id, 2)
        val entry = store.library().single()
        assertTrue(tasks.getAll().getOrNull()!!.isEmpty())
        assertEquals(task, store.preview(entry).task)
        store.restoreTask(entry)
        assertEquals(task, tasks.getAll().getOrNull()!!.single())
        assertFails { store.purge(entry) }
        assertFails { store.restoreTask(entry) }
    }

    @Test fun purgeUnlinksButNeverDeletesAssociatedTasks() = test { db, store ->
        store.save(note, 1)
        store.save(note.copy(title = "دفتر"), 2)
        val tasks = TaskRepositoryImpl(db.taskDao(), RoomTransactionRunner(db))
        assertTrue(tasks.upsert(task).isSuccess)
        store.trashTopic(note.id, 3)
        assertFails { store.save(note, 4) }
        val entry = store.library().single()
        store.restoreTopic(entry, 5) { it }
        assertEquals(note.id, tasks.getAll().getOrNull()!!.single().topicId)
        store.trashTopic(note.id, 6)
        store.purge(store.library().single())
        assertTrue(store.history(note.id).isEmpty())
        assertEquals(task.copy(topicId = null), tasks.getAll().getOrNull()!!.single())
    }

    @Test fun restoredVersionCannotBeMaskedByAnUnfinishedDraft() = test { _, store ->
        store.save(note, 1)
        store.save(note.copy(title = "ویرایش"), 2)
        val draft = WritingDraft(note, "بعدی", "۱۴")
        store.stage(draft, 3)
        store.restoreTopic(store.history(note.id).single(), 4) { it }
        assertNull(store.draft(note.id))
        val row = store.library().single()
        assertEquals(JournalKind.TRASH_DRAFT, row.kind)
        assertEquals(draft, store.preview(row).draft)
    }

    @Test fun discardedDraftRecoversIndependently() = test { _, store ->
        val draft = WritingDraft(note, "", "ناقص")
        store.stage(draft, 1)
        store.trashDraft(store.library().single(), 2)
        val entry = store.library().single()
        assertEquals(JournalKind.TRASH_DRAFT, entry.kind)
        val newId = TopicId("copy")
        store.restoreDraft(entry, newId, 3)
        assertEquals(note.copy(id = newId), store.draft(newId)?.content)
        assertEquals("", store.draft(newId)?.title)
        assertEquals(1, store.library().size)
    }
}
