package com.lifeos.feature.dashboard

import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.reminder.ReminderScheduler
import com.lifeos.core.domain.reminder.effectiveTriggerAtEpochMillis

/** Personal reminders share the calendar's single Android wake-up. */
class PersonalQueue : ReminderScheduler {
    private val rows = mutableMapOf<ReminderId, Reminder>()

    override fun schedule(reminder: Reminder) {
        when (reminder.target) {
            is ReminderTarget.ForTask, is ReminderTarget.ForHabit, is ReminderTarget.ForTopic ->
                if (reminder.effectiveTriggerAtEpochMillis() == null) cancel(reminder.id)
                else rows[reminder.id] = reminder
            else -> cancel(reminder.id)
        }
    }

    override fun cancel(id: ReminderId) { rows.remove(id) }

    fun ordered() = rows.values.sortedBy { it.effectiveTriggerAtEpochMillis() }
}
