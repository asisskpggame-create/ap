package com.lifeos.core.data

import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.*
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.*

class WorkspaceExtrasTest {
    private val day = LocalDate(2026, 12, 27)
    private val topic = Topic(TopicId("topic"), "روزانه", day)
    private val photo = TopicMessage("m", "topic", 300, "photo", "عکس")

    private fun database(test: suspend (AppDatabase, WorkspaceExtras) -> Unit) = runTest {
        val db = newInMemoryDatabase()
        try {
            WorkspaceJournal(db).save(topic, 1)
            test(db, WorkspaceExtras(db))
        } finally { db.close() }
    }

    @Test fun messagesAndAttachmentsHaveOneLifetime() = database { db, store ->
        assertFails { store.send(photo, "") }
        assertTrue(store.thread("topic", 10).isEmpty())
        store.send(photo, "YWJj")
        store.send(TopicMessage("r", "topic", 400, "text", "پاسخ", "m"), null)
        assertEquals("r", store.thread("topic", 1).single().id)
        assertEquals("r", store.latest().getValue("topic").id)
        store.edit(photo.copy(pinned = true))
        assertEquals("m", store.pinned("topic").single().id)
        assertEquals(4L, db.extrasDao().mediaSize())
        val journal = WorkspaceJournal(db)
        journal.trashTopic(topic.id, 500)
        assertEquals("YWJj", store.attachment("m"))
        journal.purge(journal.library().single())
        assertTrue(store.thread("topic", 10).isEmpty())
        assertEquals(0L, db.extrasDao().mediaSize())
    }

    @Test fun partialFullAndUndoAreExclusive() = database { db, store ->
        val habit = Habit(HabitId("h"), "آب", day, target = 8, unit = "لیوان")
        db.habitDao().insert(habit.toEntity())
        store.record(habit, day, 3)
        assertFails { store.record(habit, day, 9) }
        assertEquals(3, store.amounts().single().amount)
        assertTrue(db.habitDao().getAllCheckIns().isEmpty())
        store.record(habit, day, 8)
        assertTrue(store.amounts().isEmpty())
        assertEquals(1, db.habitDao().getAllCheckIns().size)
        store.record(habit, day, 0)
        assertTrue(db.habitDao().getAllCheckIns().isEmpty())
    }

    @Test fun portableMessagesAndLegacyRows() = database { db, store ->
        val old = db.snapshot().copy(schema = 6)
        store.send(photo, "YWJj")
        val password = "test-archive-1405".toCharArray()
        for (rows in listOf(old, db.snapshot())) {
            val target = newInMemoryDatabase()
            try {
                val bytes = SecureArchive.encrypt(rows, password)
                target.importRows(SecureArchive.decrypt(bytes.inputStream(), password))
                assertEquals(rows.copy(schema = 7), target.snapshot())
            } finally { target.close() }
        }
    }
}
