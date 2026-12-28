package com.lifeos.core.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lifeos.core.data.repository.RoomTransactionRunner
import com.lifeos.core.data.repository.TaskRepositoryImpl
import com.lifeos.core.domain.model.Subtask
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class RoomTaskStorageTest {
    private val task = Task(
        TaskId("t1"), "خرید", TaskCategory.PERSONAL, TaskPriority.HIGH,
        dueDate = LocalDate(2026, 12, 27),
        subtasks = listOf(Subtask(SubtaskId("s1"), "شیر"), Subtask(SubtaskId("s2"), "نان", true)),
    )

    private fun AppDatabase.tasks() = TaskRepositoryImpl(taskDao(), RoomTransactionRunner(this))

    @Test
    fun survivesReopenEditCompleteAndDelete() = runTest {
        val dir = Files.createTempDirectory("life-os-test")
        fun open() = Room.databaseBuilder<AppDatabase>(dir.resolve("test.db").toString())
            .setDriver(BundledSQLiteDriver()).build()
        try {
            val first = open()
            try {
                assertTrue(first.tasks().upsert(task).isSuccess)
            } finally {
                first.close()
            }
            val second = open()
            try {
                val repo = second.tasks()
                assertEquals(listOf(task), repo.getAll().getOrNull())
                val done = task.copy(title = "خرید هفتگی", status = TaskStatus.COMPLETED,
                    completedOn = task.dueDate, subtasks = task.subtasks.reversed())
                assertTrue(repo.upsert(done).isSuccess)
                assertEquals(done, repo.getById(task.id).getOrNull())
                assertTrue(repo.delete(task.id).isSuccess)
                assertEquals(emptyList(), repo.getAll().getOrNull())
                assertTrue(second.taskDao().getAllSubtasks().isEmpty())
            } finally {
                second.close()
            }
        } finally {
            dir.toFile().deleteRecursively()
        }
    }

    @Test
    fun failedChildInsertRollsBackTitleAndOriginalChildren() = runTest {
        val db = newInMemoryDatabase()
        try {
            val repo = db.tasks()
            val other = task.copy(id = TaskId("t2"), subtasks = listOf(Subtask(SubtaskId("s3"), "میوه")))
            assertTrue(repo.upsert(task).isSuccess)
            assertTrue(repo.upsert(other).isSuccess)
            // A subtask id belongs to the other task. The insert must fail after deleting the old rows.
            assertFalse(repo.upsert(task.copy(title = "تغییر", subtasks = other.subtasks)).isSuccess)
            assertEquals(task, repo.getById(task.id).getOrNull())
            assertEquals(other, repo.getById(other.id).getOrNull())
        } finally {
            db.close()
        }
    }
}
