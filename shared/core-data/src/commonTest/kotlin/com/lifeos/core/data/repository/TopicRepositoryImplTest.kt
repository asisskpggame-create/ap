package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TopicRepositoryImplTest {
    private val dao = FakeTopicDao()
    private val repo = TopicRepositoryImpl(dao)
    private val topic = Topic(
        TopicId("p1"), "زبان", LocalDate(2026, 12, 1),
        tag = "یادگیری", priority = TaskPriority.HIGH, endDate = LocalDate(2027, 3, 1),
        colorArgb = 0xFF2196F3, iconKey = "book",
    )

    @Test
    fun emptyListIsSuccess() = runTest {
        assertEquals(emptyList(), repo.getAll().getOrNull())
    }

    @Test
    fun upsertInsertsThenUpdatesKeepingAllFields() = runTest {
        assertTrue(repo.upsert(topic).isSuccess)
        assertEquals(topic, repo.getById(TopicId("p1")).getOrNull())
        val archived = topic.copy(isArchived = true)
        assertTrue(repo.upsert(archived).isSuccess)
        assertEquals(1, dao.rows.size)
        assertEquals(archived, repo.getById(TopicId("p1")).getOrNull())
    }

    @Test
    fun missingTopicIsNotFound() = runTest {
        val failure = assertIs<AppResult.Failure>(repo.getById(TopicId("nope")))
        assertIs<AppError.NotFound>(failure.error)
    }

    @Test
    fun deleteIsRefusedAndChangesNothing() = runTest {
        repo.upsert(topic)
        val failure = assertIs<AppResult.Failure>(repo.delete(TopicId("p1")))
        assertIs<AppError.Validation>(failure.error)
        assertEquals(1, dao.rows.size)
    }

    @Test
    fun storageErrorBecomesFailureWithoutLeakingDetails() = runTest {
        dao.failWith = IllegalStateException("amount 5000")
        val failure = assertIs<AppResult.Failure>(repo.getAll())
        val error = assertIs<AppError.Storage>(failure.error)
        assertTrue("5000" !in error.message)
        assertIs<AppResult.Failure>(repo.upsert(topic))
    }
}
