package com.lifeos.core.common.calendar

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

/** P4-2c: the civil day flips exactly at Tehran midnight (+03:30), not at UTC midnight. */
class TodayBoundaryTest {
    // 2026-12-19T20:30:00Z == 2026-12-20 00:00:00 in Asia/Tehran.
    private val tehranMidnight = 1_797_712_200_000L

    @Test fun oneSecondBeforeTehranMidnightIsStillThePreviousDay() =
        assertEquals(LocalDate(2026, 12, 19), CalendarDateEngine.today(tehranMidnight - 1_000L))

    @Test fun exactlyAtTehranMidnightIsTheNextDay() =
        assertEquals(LocalDate(2026, 12, 20), CalendarDateEngine.today(tehranMidnight))

    @Test fun oneMinuteAfterTehranMidnightIsTheNextDay() =
        assertEquals(LocalDate(2026, 12, 20), CalendarDateEngine.today(tehranMidnight + 60_000L))

    @Test fun utcWouldStillBeThePreviousDayAtThatInstant() =
        assertEquals(LocalDate(2026, 12, 19), CalendarDateEngine.today(tehranMidnight, TimeZone.UTC))
}
