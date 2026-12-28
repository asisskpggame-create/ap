package com.lifeos.core.domain.finance

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JalaliMonthRangeTest {
    private fun days(range: DateRange) = range.start.daysUntil(range.end) + 1

    private fun range(year: Int, month: Int): DateRange = assertNotNull(jalaliMonthRange(year, month))

    @Test
    fun monthLengthsFollowTheJalaliCalendar() {
        for (m in 1..6) assertEquals(31, days(range(1405, m)), "month $m")
        for (m in 7..11) assertEquals(30, days(range(1405, m)), "month $m")
    }

    @Test
    fun esfandIs29InCommonYearAnd30InLeapYear() {
        assertEquals(29, days(range(1404, 12)))
        assertEquals(30, days(range(1403, 12))) // 1403 is a leap year (docs/PROGRESS P0-4)
    }

    @Test
    fun monthsAreContiguousWithNoGapOrOverlap() {
        for (m in 1..11) {
            assertEquals(range(1405, m).end.plus(1, DateTimeUnit.DAY), range(1405, m + 1).start, "month $m -> ${m + 1}")
        }
        assertEquals(range(1405, 12).end.plus(1, DateTimeUnit.DAY), range(1406, 1).start)
    }

    @Test
    fun knownDateFallsInItsMonth() {
        // docs/PROGRESS P0-4: 1405/09/27 = 2026-12-18
        assertTrue(LocalDate(2026, 12, 18) in range(1405, 9))
        assertTrue(LocalDate(2026, 12, 18) !in range(1405, 8))
    }

    @Test
    fun invalidMonthGivesNull() {
        assertNull(jalaliMonthRange(1405, 0))
        assertNull(jalaliMonthRange(1405, 13))
    }
}
