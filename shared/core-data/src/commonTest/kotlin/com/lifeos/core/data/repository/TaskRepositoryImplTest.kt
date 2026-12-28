package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Subtask
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.TopicId
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TaskRepositoryImplTest {
    private val dao = FakeTaskDao()
    private val tx = DirectTransactions()
    private val repo = TaskRepositoryImpl(dao, tx)
    private val day = LocalDate(2026, 12, 1)

    private fun sub(id: String, done: Boolean = false) = Subtask(SubtaskId(id), "زیرکار $id", done)
    private fun task(
        id: String = "t1",
        title: String = "کار",
        topic: String? = null,
        subs: List<Subtask> = emptyList(),
    ) = Task(
        TaskId(id), title, TaskCategory.WORK, TaskPriority.HIGH,
        topicId = topic?.let { TopicId(it) }, subtasks = subs,
    )

    @Test
    fun emptyListIsSuccess() = runTest {
        assertEquals(emptyList(), repo.getAll().getOrNull())
    }

    @Test
    fun upsertThenGetKeepsFieldsAndSubtaskOrder() = runTest {
        val t = task("t1", topic = "p1", subs = listOf(sub("s2"), sub("s1", done = true))).copy(
            dueDate = day, description = "شرح", isMajorMission = true,
        )
        assertTrue(repo.upsert(t).isSuccess)
        assertEquals(t, repo.getById(TaskId("t1")).getOrNull())
    }

    @Test
    fun completedTaskKeepsItsCompletionDate() = runTest {
        val t = task().copy(status = TaskStatus.COMPLETED, completedOn = day)
        repo.upsert(t)
        assertEquals(t, repo.getById(TaskId("t1")).getOrNull())
    }

    @Test
    fun upsertAgainReplacesSubtasksAndHeader() = runTest {
        repo.upsert(task("t1", subs = listOf(sub("s1"))))
        val changed = task("t1", title = "عنوان جدید", subs = listOf(sub("s3")))
        assertTrue(repo.upsert(changed).isSuccess)
        assertEquals(1, dao.taskRows.size)
        assertEquals(listOf("s3"), dao.subtaskRows.keys.toList())
        assertEquals(changed, repo.getById(TaskId("t1")).getOrNull())
    }

    @Test
    fun getAllGroupsSubtasksPerTask() = runTest {
        repo.upsert(task("t1", title = "الف", subs = listOf(sub("s1"))))
        repo.upsert(task("t2", title = "ب", subs = listOf(sub("s2"), sub("s3"))))
        val all = repo.getAll().getOrNull().orEmpty()
        assertEquals(listOf("t1", "t2"), all.map { it.id.value })
        assertEquals(listOf(1, 2), all.map { it.subtasks.size })
    }

    @Test
    fun getByTopicReturnsOnlyThatTopicsTasks() = runTest {
        repo.upsert(task("t1", topic = "p1", subs = listOf(sub("s1"))))
        repo.upsert(task("t2", topic = "p2"))
        repo.upsert(task("t3", topic = null))
        val result = repo.getByTopic(TopicId("p1")).getOrNull().orEmpty()
        assertEquals(listOf("t1"), result.map { it.id.value })
        assertEquals(1, result.single().subtasks.size)
    }

    @Test
    fun missingTaskIsNotFound() = runTest {
        val failure = assertIs<AppResult.Failure>(repo.getById(TaskId("nope")))
        assertIs<AppError.NotFound>(failure.error)
    }

    @Test
    fun deleteRemovesTaskAndItsSubtasks() = runTest {
        repo.upsert(task("t1", subs = listOf(sub("s1"))))
        assertTrue(repo.delete(TaskId("t1")).isSuccess)
        assertTrue(dao.taskRows.isEmpty() && dao.subtaskRows.isEmpty())
    }

    @Test
    fun multiRowWritesRunInsideATransaction() = runTest {
        repo.upsert(task("t1"))
        repo.delete(TaskId("t1"))
        assertEquals(2, tx.calls)
    }

    @Test
    fun corruptRowBecomesStorageFailureNotACrash() = runTest {
        repo.upsert(task("t1"))
        dao.taskRows["t1"] = dao.taskRows.getValue("t1").copy(category = "BAD")
        val failure = assertIs<AppResult.Failure>(repo.getById(TaskId("t1")))
        assertIs<AppError.Storage>(failure.error)
    }

    @Test
    fun storageErrorBecomesFailureWithoutLeakingDetails() = runTest {
        dao.failWith = IllegalStateException("card 6037-1234 amount 5000")
        val failure = assertIs<AppResult.Failure>(repo.getAll())
        val error = assertIs<AppError.Storage>(failure.error)
        assertTrue("6037" !in error.message && "5000" !in error.message)
        assertIs<AppResult.Failure>(repo.upsert(task()))
        assertIs<AppResult.Failure>(repo.getByTopic(TopicId("p1")))
    }
}
