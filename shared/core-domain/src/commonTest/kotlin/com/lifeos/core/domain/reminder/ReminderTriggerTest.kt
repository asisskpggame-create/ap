package com.lifeos.core.domain.reminder

import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReminderTriggerTest {
    private fun r() = Reminder(ReminderId("r1"), ReminderTarget.DailyExpenseLog, "یادآور", 1_000L)

    @Test fun normalReminderFiresAtItsTime() = assertEquals(1_000L, r().effectiveTriggerAtEpochMillis())
    @Test fun snoozeWinsOverOriginalTime() =
        assertEquals(5_000L, r().copy(snoozedUntilEpochMillis = 5_000L).effectiveTriggerAtEpochMillis())
    @Test fun disabledSchedulesNothing() = assertNull(r().copy(isEnabled = false).effectiveTriggerAtEpochMillis())
    @Test fun completedSchedulesNothing() = assertNull(r().copy(completedAtEpochMillis = 2_000L).effectiveTriggerAtEpochMillis())
}
