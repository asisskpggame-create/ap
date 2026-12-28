package com.lifeos.core.common.calendar

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Ported from old ap-main `CalendarDateEngineTest` (java.time/JUnit -> kotlinx-datetime/kotlin.test), plus P0-4 additions. */
class CalendarDateEngineTest {

    // 2026-12-18T22:00:00Z (verified independently): 01:30 on 2026-12-19 in Asia/Tehran (+03:30).
    private val instantNearTehranMidnight = 1_797_631_200_000L

    @Test
    fun leapYearsAndEsfandLengthsAreAccurate() {
        assertTrue(CalendarDateEngine.isLeapJalaliYear(1403))
        assertEquals(30, CalendarDateEngine.monthLength(1403, 12))

        assertFalse(CalendarDateEngine.isLeapJalaliYear(1404))
        assertEquals(29, CalendarDateEngine.monthLength(1404, 12))

        assertEquals(31, CalendarDateEngine.monthLength(1405, 1))
        assertEquals(30, CalendarDateEngine.monthLength(1405, 7))
    }

    @Test
    fun parseStrictRejectsInvalidLeapDayAndAcceptsPersianDigits() {
        assertNotNull(CalendarDateEngine.parseStrict("۱۴۰۳/۱۲/۳۰"))
        assertNull(CalendarDateEngine.parseStrict("1404/12/30"))
        assertNull(CalendarDateEngine.parseStrict("1405/00/10"))
        assertNull(CalendarDateEngine.parseStrict("1405/07/31"))
        assertEquals(JalaliDate(1405, 9, 27), CalendarDateEngine.parseStrict("۱۴۰۵-۰۹-۲۷"))
    }

    @Test
    fun shiftMonthAndYearClampDayAcrossLeapBoundary() {
        assertEquals(JalaliDate(1404, 12, 29), CalendarDateEngine.shiftYear(1403, 12, 30, 1))
        assertEquals(JalaliDate(1404, 1, 30), CalendarDateEngine.shiftMonth(1403, 12, 30, 1))
        assertEquals(JalaliDate(1404, 12, 29), CalendarDateEngine.shiftMonth(1405, 1, 31, -1))
    }

    @Test
    fun shiftMonthHandlesYearBoundaryBothDirections() {
        assertEquals(JalaliDate(1405, 1, 1), CalendarDateEngine.shiftMonth(1404, 12, 1, 1))
        assertEquals(JalaliDate(1403, 12, 1), CalendarDateEngine.shiftMonth(1404, 1, 1, -1))
        assertEquals(JalaliDate(1403, 12, 1), CalendarDateEngine.shiftMonth(1405, 1, 1, -13))
    }

    @Test
    fun iranianWeekStartsSaturdayAndEndsFriday() {
        // 2026-12-18 is Friday (1405/09/27) -> week is Sat 1405/09/21 .. Fri 1405/09/27
        val anchor = CalendarDateEngine.fromGregorian(LocalDate(2026, 12, 18))
        val week = CalendarDateEngine.iranianWeekRange(anchor)
        assertEquals(7, week.days.size)
        assertEquals(LocalDate(2026, 12, 12), week.startGregorian)
        assertEquals(LocalDate(2026, 12, 18), week.endGregorian)
        assertEquals(JalaliDate(1405, 9, 21), week.startJalali)
        assertEquals(JalaliDate(1405, 9, 27), week.endJalali)
    }

    @Test
    fun saturdayAnchorStartsItsOwnWeek() {
        val saturday = CalendarDateEngine.fromGregorian(LocalDate(2026, 12, 12))
        val week = CalendarDateEngine.iranianWeekRange(saturday)
        assertEquals(LocalDate(2026, 12, 12), week.startGregorian)
        assertEquals(LocalDate(2026, 12, 18), week.endGregorian)
    }

    @Test
    fun timezoneBoundaryProducesDistinctLocalDates() {
        val utcToday = CalendarDateEngine.todayJalali(TimeZone.UTC, instantNearTehranMidnight)
        val tehranToday = CalendarDateEngine.todayJalali(TimeZone.of("Asia/Tehran"), instantNearTehranMidnight)
        assertEquals(JalaliDate(1405, 9, 27), utcToday)
        assertEquals(JalaliDate(1405, 9, 28), tehranToday)
    }

    @Test
    fun monthGridIsAlwaysMultipleOfSevenWithExpectedDays() {
        val today = JalaliDate(1405, 9, 27)
        val grid = CalendarDateEngine.buildMonthGrid(1405, 9, today)
        assertEquals(0, grid.size % 7)
        val nonEmpty = grid.filter { it.jalaliDate != null }
        assertEquals(30, nonEmpty.size)
        assertEquals(1, nonEmpty.count { it.isToday })
    }

    @Test
    fun monthGridFirstDayLandsOnCorrectWeekdayColumn() {
        // 1405/09/01 = 2026-11-22 = Sunday -> index 1 in a Saturday-first week (1 leading empty cell).
        val grid = CalendarDateEngine.buildMonthGrid(1405, 9, JalaliDate(1405, 9, 27))
        assertEquals(35, grid.size)
        assertNull(grid[0].jalaliDate)
        assertEquals(JalaliDate(1405, 9, 1), grid[1].jalaliDate)
        assertEquals(LocalDate(2026, 11, 22), grid[1].gregorianDate)
    }

    @Test
    fun knownNowruzAnchorsAndEsfandBoundary() {
        assertEquals(LocalDate(2024, 3, 20), JalaliDate(1403, 1, 1).toGregorian())
        assertEquals(LocalDate(2025, 3, 21), JalaliDate(1404, 1, 1).toGregorian())
        assertEquals(LocalDate(2026, 3, 21), JalaliDate(1405, 1, 1).toGregorian())
        // Last day of leap year 1403 and last day of common year 1404.
        assertEquals(LocalDate(2025, 3, 20), JalaliDate(1403, 12, 30).toGregorian())
        assertEquals(JalaliDate(1403, 12, 30), JalaliDate.fromGregorian(LocalDate(2025, 3, 20)))
        assertEquals(JalaliDate(1404, 1, 1), JalaliDate.fromGregorian(LocalDate(2025, 3, 21)))
        assertNull(JalaliDate(1404, 12, 30).toGregorian())
    }

    @Test
    fun gregorianJalaliRoundTripHoldsForTwentyOneYears() {
        var date = LocalDate(2016, 3, 1)
        val end = LocalDate(2037, 3, 1)
        while (date < end) {
            assertEquals(date, JalaliDate.fromGregorian(date).toGregorian(), "round-trip failed for $date")
            date = CalendarDateEngine.plusDays(date, 1)
        }
    }

    @Test
    fun parseTaskDateHandlesRelativeWordsInGivenZone() {
        val zone = TimeZone.of("Asia/Tehran")
        val today = JalaliDate(1405, 9, 28)
        assertEquals(today, CalendarDateEngine.parseTaskDate("امروز", zone, instantNearTehranMidnight))
        assertEquals(JalaliDate(1405, 9, 29), CalendarDateEngine.parseTaskDate("فردا", zone, instantNearTehranMidnight))
        assertEquals(JalaliDate(1405, 9, 30), CalendarDateEngine.parseTaskDate("پس‌فردا", zone, instantNearTehranMidnight))
        assertEquals(JalaliDate(1405, 9, 27), CalendarDateEngine.parseTaskDate("دیروز", zone, instantNearTehranMidnight))
        assertNull(CalendarDateEngine.parseTaskDate("", zone, instantNearTehranMidnight))
        assertNull(CalendarDateEngine.parseTaskDate("به‌زودی", zone, instantNearTehranMidnight))
    }

    @Test
    fun digitFormattingIsLossless() {
        val d = JalaliDate(1405, 9, 7)
        assertEquals("1405/09/07", d.ascii())
        assertEquals("۱۴۰۵/۰۹/۰۷", d.persian())
        assertEquals("1405/09/07", CalendarDateEngine.normalizeDigits(d.persian()))
        assertEquals("1405", CalendarDateEngine.normalizeDigits("١٤٠٥")) // Arabic-Indic digits
        assertEquals("۱۴۰۵", CalendarDateEngine.toPersianDigits("1405"))
    }

    @Test
    fun gregorianSpanLabelCrossesMonthsAndYears() {
        assertEquals("Nov–Dec 2026", CalendarDateEngine.gregorianSpanLabel(1405, 9))
        assertEquals("Dec 2026–Jan 2027", CalendarDateEngine.gregorianSpanLabel(1405, 10))
    }
}
