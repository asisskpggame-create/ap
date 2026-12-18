package com.example.personallifeos.calendar

import com.example.personallifeos.util.JalaliDate
import com.example.personallifeos.util.calendar.CalendarDateEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class CalendarDateEngineTest {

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
        val nextYear = CalendarDateEngine.shiftYear(1403, 12, 30, 1)
        assertEquals(JalaliDate(1404, 12, 29), nextYear)

        val nextMonth = CalendarDateEngine.shiftMonth(1403, 12, 30, 1)
        assertEquals(JalaliDate(1404, 1, 30), nextMonth)

        val prevMonthFromFarvardin = CalendarDateEngine.shiftMonth(1405, 1, 31, -1)
        assertEquals(JalaliDate(1404, 12, 29), prevMonthFromFarvardin)
    }

    @Test
    fun iranianWeekStartsSaturdayAndEndsFriday() {
        // 2026-12-18 is Friday (1405/09/27) -> week should be Sat 1405/09/21 .. Fri 1405/09/27
        val anchor = CalendarDateEngine.fromGregorian(LocalDate.of(2026, 12, 18))
        val week = CalendarDateEngine.iranianWeekRange(anchor)
        assertEquals(7, week.days.size)
        assertEquals(LocalDate.of(2026, 12, 12), week.startGregorian)
        assertEquals(LocalDate.of(2026, 12, 18), week.endGregorian)
        assertEquals(JalaliDate(1405, 9, 21), week.startJalali)
        assertEquals(JalaliDate(1405, 9, 27), week.endJalali)
    }

    @Test
    fun timezoneBoundaryProducesDistinctLocalDates() {
        // 2026-12-18T22:00:00Z is 2026-12-19 01:30 in Asia/Tehran (+03:30)
        val instant = Instant.parse("2026-12-18T22:00:00Z")
        val utcToday = CalendarDateEngine.todayJalali(ZoneId.of("UTC"), instant)
        val tehranToday = CalendarDateEngine.todayJalali(ZoneId.of("Asia/Tehran"), instant)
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
}
