package com.lifeos.core.domain.reminder

import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderTarget
import kotlin.test.Test
import kotlin.test.assertEquals

class ReminderSnoozeTest {
    private fun r() = Reminder(ReminderId("r1"), ReminderTarget.DailyExpenseLog, "یادآور", 1_000L, snoozeMinutes = 15)

    @Test fun snoozeCountsFromNowNotFromOldTrigger() {
        val snoozed = r().snooze(nowEpochMillis = 10_000_000L)
        assertEquals(10_000_000L + 15 * 60_000L, snoozed.snoozedUntilEpochMillis)
        assertEquals(snoozed.snoozedUntilEpochMillis, snoozed.effectiveTriggerAtEpochMillis())
    }

    @Test fun snoozingAgainMovesAlarmForward() {
        val twice = r().snooze(10_000_000L).snooze(20_000_000L)
        assertEquals(20_000_000L + 15 * 60_000L, twice.snoozedUntilEpochMillis)
    }

    @Test fun completedReminderIsNeverRevived() {
        val done = r().copy(completedAtEpochMillis = 2_000L)
        assertEquals(done, done.snooze(10_000_000L))
    }

    @Test fun originalTriggerTimeIsKept() = assertEquals(1_000L, r().snooze(10_000_000L).triggerAtEpochMillis)
}
