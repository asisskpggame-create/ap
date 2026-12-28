package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId

interface ReminderRepository {
    suspend fun getAll(): AppResult<List<Reminder>>
    suspend fun getById(id: ReminderId): AppResult<Reminder>
    suspend fun upsert(reminder: Reminder): AppResult<Unit>
    suspend fun delete(id: ReminderId): AppResult<Unit>
}
