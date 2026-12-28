package com.lifeos.core.data

import com.lifeos.core.data.backup.BackupSerializer
import com.lifeos.core.data.backup.BackupSnapshot
import com.lifeos.core.data.repository.RoomTransactionRunner
import com.lifeos.core.data.repository.TaskRepositoryImpl
import com.lifeos.core.data.repository.TopicRepositoryImpl
import com.lifeos.core.domain.model.*
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.*

class WorkspaceStorageTest {
    private val day = LocalDate(2026, 12, 27)
    private val folder = Topic(TopicId("root"), "پروژه‌ها", day, isFolder = true)
    private val page = Topic(TopicId("page"), "طراحی", day, parentId = folder.id,
        blocks = listOf(TopicBlock("first", BlockKind.CODE, "var n = 2\n// نمونه"),
            TopicBlock("second", BlockKind.DONE, "بازبینی")))
    private val task = Task(TaskId("task"), "طرح", TaskCategory.WORK, TaskPriority.HIGH,
        topicId = page.id, subtasks = listOf(Subtask(SubtaskId("s"), "نسخهٔ اولیه")))
    private val moved = task.copy(status = TaskStatus.COMPLETED, completedOn = day, boardIndex = 1)

    @Test fun blockOrderAndCardPositionsSurviveRoundTrip() = runTest {
        val db = newInMemoryDatabase()
        try {
            val topics = TopicRepositoryImpl(db.topicDao())
            val tasks = TaskRepositoryImpl(db.taskDao(), RoomTransactionRunner(db))
            assertTrue(topics.upsert(folder).isSuccess)
            assertTrue(topics.upsert(page).isSuccess)
            assertTrue(tasks.upsert(task).isSuccess)
            assertTrue(BoardStore(db).applyMove(listOf(moved)).isSuccess)
            assertEquals(folder, topics.getById(folder.id).getOrNull())
            assertEquals(page, topics.getById(page.id).getOrNull())
            assertEquals(moved, tasks.getById(task.id).getOrNull())
        } finally {
            db.close()
        }
    }

    @Test fun staleDragRollsBackWholeColumn() = runTest {
        val db = newInMemoryDatabase()
        try {
            val tasks = TaskRepositoryImpl(db.taskDao(), RoomTransactionRunner(db))
            assertTrue(tasks.upsert(task).isSuccess)
            val missing = moved.copy(id = TaskId("gone"))
            assertFalse(BoardStore(db).applyMove(listOf(moved, missing)).isSuccess)
            assertEquals(task, tasks.getById(task.id).getOrNull())
        } finally {
            db.close()
        }
    }

    @Test fun backupKeepsBlockTypesFolderAndBoardOrder() {
        val snapshot = BackupSnapshot(tasks = listOf(moved), topics = listOf(folder, page))
        assertEquals(snapshot, BackupSerializer.decode(BackupSerializer.encode(snapshot)).getOrNull())
    }
}
