package com.lifeos.core.domain.reminder

import com.lifeos.core.domain.model.Reminder

/**
 * The single time at which the platform alarm must fire for [this], or `null` when nothing may be scheduled
 * (disabled or completed). A snooze wins over the original time (the [ReminderScheduler] contract, P4-3a).
 * Android's `AlarmManager` scheduler (P4-3b) asks this instead of re-deriving the rule.
 */
fun Reminder.effectiveTriggerAtEpochMillis(): Long? = when {
    !isEnabled || isCompleted -> null
    else -> snoozedUntilEpochMillis ?: triggerAtEpochMillis
}
