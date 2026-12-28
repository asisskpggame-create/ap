package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TopicId

interface TaskRepository {
    suspend fun getAll(): AppResult<List<Task>>
    suspend fun getByTopic(topicId: TopicId): AppResult<List<Task>>
    suspend fun getById(id: TaskId): AppResult<Task>
    suspend fun upsert(task: Task): AppResult<Unit>
    suspend fun delete(id: TaskId): AppResult<Unit>
}
