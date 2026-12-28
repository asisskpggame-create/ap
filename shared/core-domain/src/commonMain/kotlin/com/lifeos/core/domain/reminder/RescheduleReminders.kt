package com.lifeos.core.domain.reminder

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.repository.ReminderRepository

/**
 * Re-registers every stored reminder with the platform scheduler (P4-3f). Android forgets all alarms on reboot, so
 * the boot receiver calls this. Safe to call any number of times: [ReminderScheduler.schedule] replaces per id, and
 * disabled/completed reminders register nothing (they also cancel a stale alarm). A reminder whose time already
 * passed while the phone was off is handed to the scheduler as is; the platform then fires it right away.
 * Returns how many reminders were handed over, or the storage failure (nothing is scheduled then).
 */
suspend fun rescheduleAllReminders(reminders: ReminderRepository, scheduler: ReminderScheduler): AppResult<Int> =
    when (val all = reminders.getAll()) {
        is AppResult.Failure -> all
        is AppResult.Success -> {
            all.value.forEach(scheduler::schedule)
            AppResult.Success(all.value.size)
        }
    }
