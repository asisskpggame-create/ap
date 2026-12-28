package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.TopicDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import com.lifeos.core.domain.repository.TopicRepository

class TopicRepositoryImpl(private val dao: TopicDao) : TopicRepository {
    override suspend fun getAll(): AppResult<List<Topic>> = storageCall { dao.getAll().map { it.toDomain() } }

    override suspend fun getById(id: TopicId): AppResult<Topic> {
        val result = storageCall { dao.getById(id.value)?.toDomain() }
        return when (result) {
            is AppResult.Failure -> result
            is AppResult.Success -> result.value
                ?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.NotFound("Topic not found"))
        }
    }

    override suspend fun upsert(topic: Topic): AppResult<Unit> = storageCall {
        val entity = topic.toEntity()
        if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
    }

    /**
     * OPEN DECISION: what happens to tasks of a deleted topic is not decided (see [TopicDao]), so deleting is refused
     * and nothing is changed. To hide a topic use `upsert(topic.copy(isArchived = true))`.
     */
    override suspend fun delete(id: TopicId): AppResult<Unit> =
        AppResult.Failure(AppError.Validation("Topics cannot be deleted yet; archive the topic instead"))
}
