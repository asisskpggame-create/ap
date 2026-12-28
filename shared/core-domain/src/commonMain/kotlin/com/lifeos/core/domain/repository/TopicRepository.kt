package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId

interface TopicRepository {
    suspend fun getAll(): AppResult<List<Topic>>
    suspend fun getById(id: TopicId): AppResult<Topic>
    suspend fun upsert(topic: Topic): AppResult<Unit>
    suspend fun delete(id: TopicId): AppResult<Unit>
}
