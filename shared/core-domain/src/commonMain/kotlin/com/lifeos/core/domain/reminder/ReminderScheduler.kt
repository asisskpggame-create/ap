package com.lifeos.core.domain.reminder

import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId

/**
 * Port to the platform alarm system (P4-3a). The domain only says WHAT must be scheduled; Android implements it with
 * `AlarmManager` (P4-3b), and tests use a fake (P4-3e).
 *
 * Contract every implementation must keep:
 * - [schedule] is idempotent per [Reminder.id]: scheduling the same id again REPLACES the earlier alarm, so a reminder
 *   can never fire twice because it was saved twice.
 * - [schedule] of a reminder that is disabled or completed schedules nothing (and cancels an existing alarm of that id).
 *   A snoozed reminder fires at `snoozedUntilEpochMillis`, otherwise at `triggerAtEpochMillis`.
 * - [cancel] of an unknown id is a no-op, never an error.
 * - Nothing here carries amounts; the notification text comes from [Reminder.title] only (ROADMAP §6).
 */
interface ReminderScheduler {
    fun schedule(reminder: Reminder)
    fun cancel(id: ReminderId)
}
