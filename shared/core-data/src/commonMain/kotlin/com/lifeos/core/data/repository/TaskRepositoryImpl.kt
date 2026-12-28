package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.TaskDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.data.entity.toSubtaskEntities
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TopicId
import com.lifeos.core.domain.repository.TaskRepository

class TaskRepositoryImpl(
    private val dao: TaskDao,
    private val transactions: TransactionRunner,
) : TaskRepository {

    override suspend fun getAll(): AppResult<List<Task>> = storageCall {
        val subtasksByTask = dao.getAllSubtasks().groupBy { it.taskId }
        dao.getAll().map { it.toDomain(subtasksByTask[it.id].orEmpty()) }
    }

    /** Filters in memory (no extra DAO query yet); only rows of this topic are converted. */
    override suspend fun getByTopic(topicId: TopicId): AppResult<List<Task>> = storageCall {
        val subtasksByTask = dao.getAllSubtasks().groupBy { it.taskId }
        dao.getAll()
            .filter { it.topicId == topicId.value }
            .map { it.toDomain(subtasksByTask[it.id].orEmpty()) }
    }

    override suspend fun getById(id: TaskId): AppResult<Task> {
        val result = storageCall { dao.getById(id.value)?.let { it.toDomain(dao.getSubtasksOf(it.id)) } }
        return when (result) {
            is AppResult.Failure -> result
            is AppResult.Success -> result.value
                ?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.NotFound("Task not found"))
        }
    }

    /** Header and subtasks are replaced together in one transaction. */
    override suspend fun upsert(task: Task): AppResult<Unit> = storageCall {
        val entity = task.toEntity()
        val subtaskRows = task.toSubtaskEntities()
        transactions.execute {
            if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
            dao.deleteSubtasksOf(entity.id)
            if (subtaskRows.isNotEmpty()) dao.insertSubtasks(subtaskRows)
        }
    }

    override suspend fun delete(id: TaskId): AppResult<Unit> = storageCall {
        transactions.execute {
            dao.deleteSubtasksOf(id.value)
            dao.delete(id.value)
        }
    }
}
