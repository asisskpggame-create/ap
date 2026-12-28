package com.lifeos.core.domain.task

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.reminder.ReminderScheduler
import com.lifeos.core.domain.repository.ReminderRepository
import com.lifeos.core.domain.repository.TaskRepository
import kotlinx.datetime.LocalDate

/**
 * Completes a task and silences every reminder that points at it (P4-3e).
 *
 * Order matters: reminders are loaded FIRST, so a storage failure there changes nothing. Then the task is saved;
 * only if that succeeds are alarms cancelled. A completed task must never keep ringing, so [ReminderScheduler.cancel]
 * is called for every reminder of the task (it is a no-op for unknown ids), and each still-open reminder is saved as
 * completed with its snooze cleared, so a later reschedule-after-reboot (P4-3f) cannot revive it.
 * Completing an already completed task keeps its original `completedOn`.
 */
class TaskCompletion(
    private val tasks: TaskRepository,
    private val reminders: ReminderRepository,
    private val scheduler: ReminderScheduler,
) {
    suspend fun complete(id: TaskId, today: LocalDate, nowEpochMillis: Long): AppResult<Unit> {
        val task = when (val r = tasks.getById(id)) {
            is AppResult.Failure -> return r
            is AppResult.Success -> r.value
        }
        val ofTask: List<Reminder> = when (val r = reminders.getAll()) {
            is AppResult.Failure -> return r
            is AppResult.Success -> r.value.filter { (it.target as? ReminderTarget.ForTask)?.id == id }
        }
        if (!task.isCompleted) {
            val saved = tasks.upsert(task.copy(status = TaskStatus.COMPLETED, completedOn = today))
            if (saved is AppResult.Failure) return saved
        }
        var firstFailure: AppResult.Failure? = null
        for (reminder in ofTask) {
            scheduler.cancel(reminder.id)
            if (reminder.isCompleted) continue
            val done = reminder.copy(snoozedUntilEpochMillis = null, completedAtEpochMillis = nowEpochMillis)
            val result = reminders.upsert(done)
            if (result is AppResult.Failure && firstFailure == null) firstFailure = result
        }
        return firstFailure ?: AppResult.Success(Unit)
    }
}
