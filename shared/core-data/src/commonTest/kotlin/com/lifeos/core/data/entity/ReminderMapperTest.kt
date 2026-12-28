package com.lifeos.core.data.entity

import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.HabitId
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderRepeat
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TopicId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ReminderMapperTest {
    private fun reminder(target: ReminderTarget) = Reminder(ReminderId("r1"), target, "یادآور", 1_800_000_000_000L)

    @Test
    fun everyTargetKindRoundTrips() {
        val targets = listOf(
            ReminderTarget.ForTask(TaskId("t")),
            ReminderTarget.ForTopic(TopicId("tp")),
            ReminderTarget.ForDebt(DebtId("d")),
            ReminderTarget.ForHabit(HabitId("h")),
            ReminderTarget.DailyExpenseLog,
        )
        for (t in targets) {
            val r = reminder(t)
            assertEquals(r, r.toEntity().toDomain(), "target $t")
        }
    }

    @Test
    fun dailyExpenseLogHasNoTargetId() {
        val e = reminder(ReminderTarget.DailyExpenseLog).toEntity()
        assertEquals("DAILY_EXPENSE_LOG", e.targetType)
        assertNull(e.targetId)
    }

    @Test
    fun fullReminderRoundTrip() {
        val r = Reminder(
            ReminderId("r2"), ReminderTarget.ForDebt(DebtId("d")), "قسط", 5L, ReminderRepeat.MONTHLY,
            snoozeMinutes = 15, isEnabled = false, snoozedUntilEpochMillis = 99L,
        )
        assertEquals(r, r.toEntity().toDomain())
        val done = r.copy(snoozedUntilEpochMillis = null, completedAtEpochMillis = 123L)
        assertEquals(done, done.toEntity().toDomain())
    }

    @Test
    fun corruptRowsFailLoudly() {
        val e = reminder(ReminderTarget.ForTask(TaskId("t"))).toEntity()
        assertFailsWith<IllegalArgumentException> { e.copy(targetType = "PERSON").toDomain() }
        assertFailsWith<IllegalArgumentException> { e.copy(targetId = null).toDomain() }
        assertFailsWith<IllegalArgumentException> { e.copy(repeat = "HOURLY").toDomain() }
        assertFailsWith<IllegalArgumentException> { e.copy(snoozeMinutes = 0).toDomain() }
        val daily = reminder(ReminderTarget.DailyExpenseLog).toEntity()
        assertFailsWith<IllegalArgumentException> { daily.copy(targetId = "x").toDomain() }
    }
}
