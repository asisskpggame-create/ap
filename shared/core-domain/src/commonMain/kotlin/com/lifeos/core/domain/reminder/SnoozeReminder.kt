package com.lifeos.core.domain.reminder

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.repository.ReminderRepository

/**
 * Snoozes a stored reminder (P4-3d): load, apply [snooze], SAVE, and only then re-register the alarm, so a failed
 * save never leaves an alarm that the database does not know about. A completed reminder is left alone (success,
 * nothing scheduled). The notification's Snooze button that calls this is not wired yet (D-15).
 */
class SnoozeReminder(
    private val reminders: ReminderRepository,
    private val scheduler: ReminderScheduler,
) {
    suspend fun snooze(id: ReminderId, nowEpochMillis: Long): AppResult<Unit> {
        val current = when (val r = reminders.getById(id)) {
            is AppResult.Failure -> return r
            is AppResult.Success -> r.value
        }
        if (current.isCompleted) return AppResult.Success(Unit)
        val snoozed = current.snooze(nowEpochMillis)
        val saved = reminders.upsert(snoozed)
        if (saved is AppResult.Failure) return saved
        scheduler.schedule(snoozed)
        return AppResult.Success(Unit)
    }
}
