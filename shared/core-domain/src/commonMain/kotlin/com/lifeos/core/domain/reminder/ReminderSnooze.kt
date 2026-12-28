package com.lifeos.core.domain.reminder

import com.lifeos.core.domain.model.Reminder

private const val MILLIS_PER_MINUTE = 60_000L

/**
 * Snoozes [this] for its own `snoozeMinutes`, counted from [nowEpochMillis] (not from the old trigger time, so a late
 * tap never produces an alarm in the past). Snoozing again moves the alarm forward again. A completed reminder is
 * returned unchanged: snoozing must never revive it. The caller saves the result and passes it to
 * [ReminderScheduler.schedule].
 */
fun Reminder.snooze(nowEpochMillis: Long): Reminder =
    if (isCompleted) this else copy(snoozedUntilEpochMillis = nowEpochMillis + snoozeMinutes * MILLIS_PER_MINUTE)
