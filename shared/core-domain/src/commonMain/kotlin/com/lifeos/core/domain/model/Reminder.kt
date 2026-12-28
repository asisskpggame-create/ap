package com.lifeos.core.domain.model

enum class ReminderRepeat { ONCE, DAILY, WEEKLY, MONTHLY }

/** What a reminder is about: a typed reference instead of the old (entityType string, entityId string) pair. */
sealed interface ReminderTarget {
    data class ForTask(val id: TaskId) : ReminderTarget
    data class ForTopic(val id: TopicId) : ReminderTarget
    data class ForDebt(val id: DebtId) : ReminderTarget
    data class ForHabit(val id: HabitId) : ReminderTarget
    data object DailyExpenseLog : ReminderTarget
}

/**
 * A scheduled reminder. Times are UTC epoch millis; zone-aware repeat rules and scheduling are P4-3.
 * No amount is stored here (old `sensitiveAmountToman`): notification text must not leak money (ROADMAP §6).
 */
data class Reminder(
    val id: ReminderId,
    val target: ReminderTarget,
    val title: String,
    val triggerAtEpochMillis: Long,
    val repeat: ReminderRepeat = ReminderRepeat.ONCE,
    val snoozeMinutes: Int = 60,
    val isEnabled: Boolean = true,
    val snoozedUntilEpochMillis: Long? = null,
    val completedAtEpochMillis: Long? = null,
) {
    val isSnoozed: Boolean get() = snoozedUntilEpochMillis != null
    val isCompleted: Boolean get() = completedAtEpochMillis != null

    init {
        requireNotBlank(title, "Reminder title")
        require(triggerAtEpochMillis >= 0L) { "triggerAtEpochMillis must be >= 0" }
        require(snoozeMinutes in 1..MAX_SNOOZE_MINUTES) { "snoozeMinutes must be in 1..$MAX_SNOOZE_MINUTES" }
        require(!(isCompleted && isSnoozed)) { "A completed reminder cannot be snoozed" }
    }

    private companion object {
        const val MAX_SNOOZE_MINUTES = 1440
    }
}
