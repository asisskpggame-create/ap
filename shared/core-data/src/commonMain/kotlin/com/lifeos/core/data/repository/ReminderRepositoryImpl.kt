package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.ReminderDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.repository.ReminderRepository

class ReminderRepositoryImpl(private val dao: ReminderDao) : ReminderRepository {
    override suspend fun getAll(): AppResult<List<Reminder>> = storageCall { dao.getAll().map { it.toDomain() } }

    override suspend fun getById(id: ReminderId): AppResult<Reminder> {
        val result = storageCall { dao.getById(id.value)?.toDomain() }
        return when (result) {
            is AppResult.Failure -> result
            is AppResult.Success -> result.value
                ?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.NotFound("Reminder not found"))
        }
    }

    override suspend fun upsert(reminder: Reminder): AppResult<Unit> = storageCall {
        val entity = reminder.toEntity()
        if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
    }

    override suspend fun delete(id: ReminderId): AppResult<Unit> = storageCall { dao.delete(id.value) }
}
