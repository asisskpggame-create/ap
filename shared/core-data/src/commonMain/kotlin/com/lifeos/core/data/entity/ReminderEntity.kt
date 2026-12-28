package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.HabitId
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderRepeat
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TopicId

/**
 * Room row for [Reminder] (table `reminders`). NO money is stored (notification text must not leak amounts).
 * The typed target is split into [targetType] + [targetId]; [targetId] is null only for `DAILY_EXPENSE_LOG`.
 * Times are UTC epoch millis. No foreign key on the target (a reminder may outlive/precede its target; open decision).
 */
@Entity(tableName = "reminders")
@kotlinx.serialization.Serializable
data class ReminderEntity(
    @PrimaryKey val id: String,
    val targetType: String,
    val targetId: String?,
    val title: String,
    val triggerAtEpochMillis: Long,
    val repeat: String,
    val snoozeMinutes: Int,
    val isEnabled: Boolean,
    val snoozedUntilEpochMillis: Long?,
    val completedAtEpochMillis: Long?,
)

internal const val TARGET_TASK = "TASK"
internal const val TARGET_TOPIC = "TOPIC"
internal const val TARGET_DEBT = "DEBT"
internal const val TARGET_HABIT = "HABIT"
internal const val TARGET_DAILY_EXPENSE_LOG = "DAILY_EXPENSE_LOG"

fun Reminder.toEntity(): ReminderEntity {
    val (type, tid) = when (val t = target) {
        is ReminderTarget.ForTask -> TARGET_TASK to t.id.value
        is ReminderTarget.ForTopic -> TARGET_TOPIC to t.id.value
        is ReminderTarget.ForDebt -> TARGET_DEBT to t.id.value
        is ReminderTarget.ForHabit -> TARGET_HABIT to t.id.value
        ReminderTarget.DailyExpenseLog -> TARGET_DAILY_EXPENSE_LOG to null
    }
    return ReminderEntity(
        id = id.value,
        targetType = type,
        targetId = tid,
        title = title,
        triggerAtEpochMillis = triggerAtEpochMillis,
        repeat = repeat.name,
        snoozeMinutes = snoozeMinutes,
        isEnabled = isEnabled,
        snoozedUntilEpochMillis = snoozedUntilEpochMillis,
        completedAtEpochMillis = completedAtEpochMillis,
    )
}

/** Throws [IllegalArgumentException] for a corrupt row (unknown target type, id missing/extra, invalid values). */
fun ReminderEntity.toDomain(): Reminder {
    fun needId(): String = requireNotNull(targetId) { "$targetType reminder needs targetId" }
    val target: ReminderTarget = when (targetType) {
        TARGET_TASK -> ReminderTarget.ForTask(TaskId(needId()))
        TARGET_TOPIC -> ReminderTarget.ForTopic(TopicId(needId()))
        TARGET_DEBT -> ReminderTarget.ForDebt(DebtId(needId()))
        TARGET_HABIT -> ReminderTarget.ForHabit(HabitId(needId()))
        TARGET_DAILY_EXPENSE_LOG -> {
            require(targetId == null) { "DAILY_EXPENSE_LOG reminder must not have targetId" }
            ReminderTarget.DailyExpenseLog
        }
        else -> throw IllegalArgumentException("Unknown reminder target type: $targetType")
    }
    return Reminder(
        id = ReminderId(id),
        target = target,
        title = title,
        triggerAtEpochMillis = triggerAtEpochMillis,
        repeat = ReminderRepeat.valueOf(repeat),
        snoozeMinutes = snoozeMinutes,
        isEnabled = isEnabled,
        snoozedUntilEpochMillis = snoozedUntilEpochMillis,
        completedAtEpochMillis = completedAtEpochMillis,
    )
}
