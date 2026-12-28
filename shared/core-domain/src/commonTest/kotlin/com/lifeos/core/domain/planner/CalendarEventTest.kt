package com.lifeos.core.domain.planner

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.JalaliDate
import kotlin.test.*

class CalendarEventTest {
    private fun date(month: Int, day: Int, year: Int = 1405) =
        requireNotNull(JalaliDate(year, month, day).toGregorian())

    private val day = date(1, 1)
    private val base = CalendarEvent("a", "کلاس", day, 540, 600)
    private val at = day.atTehran(540)

    @Test fun clockBoundaries() {
        assertEquals(545, parseClock("۹:۰۵"))
        assertEquals(545, parseClock("٠٩:٠٥"))
        assertEquals(1440, parseClock("24:00"))
        assertEquals("۰۹:۰۵", clockLabel(545))
        listOf("9:5", "24:01", "18:60", "12:00x", "-1:00", "99").forEach { assertNull(parseClock(it)) }
        assertEquals(date(1, 2).atTehran(0), day.atTehran(1440))
        assertFailsWith<IllegalArgumentException> { base.copy(end = 540) }
        assertFailsWith<IllegalArgumentException> { base.copy(interval = 0) }
        assertFailsWith<IllegalArgumentException> { base.copy(leads = setOf(-1)) }
    }

    @Test fun recurringClampsWithoutDrift() {
        val monthly = base.copy(date = date(6, 31), frequency = Frequency.MONTHLY)
        assertTrue(monthly.occursOn(date(7, 30)))
        assertTrue(monthly.occursOn(date(12, 29)))
        assertFalse(monthly.occursOn(date(1, 30, 1406)))
        assertTrue(monthly.occursOn(date(1, 31, 1406)))
        val yearly = base.copy(date = date(12, 30, 1403), frequency = Frequency.YEARLY)
        assertTrue(yearly.occursOn(date(12, 29, 1404)))
        assertEquals(plannerEnd, yearly.nextDate(date(1, 1, 1408)))
        assertNull(yearly.nextDate(Dates.plusDays(plannerEnd, 1)))
    }

    @Test fun monthlyDatesMatchIndependentMonthShiftsThroughTheLastDay() {
        for (anchorDay in 28..31) {
            val event = base.copy(date = date(1, anchorDay), frequency = Frequency.MONTHLY)
            val expected = (0 until 48).map {
                requireNotNull(Dates.shiftMonth(1405, 1, anchorDay, it).toGregorian())
            }
            val actual = generateSequence(day) { Dates.plusDays(it, 1) }
                .takeWhile { it <= plannerEnd }.filter(event::occursOn).toList()
            assertEquals(expected, actual)
        }
    }

    @Test fun aWeekAheadReminderCanFallInThePreviousYear() {
        val event = base.copy(start = 0, end = 15, leads = setOf(0, 10080))
        val before = Dates.plusDays(day, -7).atTehran(0)
        val state = EventAlarms(event, "r", before - 1)
        assertEquals(before, state.nextTrigger())
        val batch = state.poll(before)
        assertEquals(setOf(day), batch.due)
        assertEquals(day.atTehran(0), batch.next)
        assertTrue(batch.state.poll(before).due.isEmpty())
    }

    @Test fun weeklyUsesSaturdayAndInclusiveCutoff() {
        assertEquals(0, day.weekIndex())
        val event = base.copy(date = date(1, 3), frequency = Frequency.WEEKLY, interval = 2,
            weekdays = setOf(0, 3), until = date(1, 15))
        assertEquals(listOf(4, 15), (1..31).filter { event.occursOn(date(1, it)) })
        assertEquals(date(1, 15), event.copy(excluded = setOf(date(1, 4))).nextDate(day))
        assertFailsWith<IllegalArgumentException> { event.copy(weekdays = emptySet()) }
    }

    @Test fun dayScheduleIsSortedAndIntervalsAreHalfOpen() {
        val early = base.copy(start = 480, end = 540)
        assertFalse(base.overlaps(early))
        assertTrue(base.overlaps(early.copy(end = 541)))
        val daily = base.copy(frequency = Frequency.DAILY, interval = 3)
        assertEquals(listOf(early, daily), listOf(daily, early).onDay(day))
        assertTrue(daily.occursOn(date(1, 4)))
        assertFalse(daily.occursOn(date(1, 2)))
        assertFalse(base.occursOn(date(1, 2)))
    }

    @Test fun multipleLeadsAndSimultaneousOccurrences() {
        val event = base.copy(leads = setOf(0, 30, 1440), frequency = Frequency.DAILY)
        val initial = EventAlarms(event, "r", at - 2 * 86400000L)
        assertEquals(at - 86400000L, initial.nextTrigger())
        val first = initial.poll(at - 86400000L)
        assertEquals(setOf(day), first.due)
        assertEquals(at - 1800000L, first.next)
        val delayed = first.state.poll(at)
        assertEquals(setOf(day, date(1, 2)), delayed.due)
        assertTrue(delayed.state.poll(at).due.isEmpty())
        assertEquals(date(1, 2).atTehran(510), delayed.next)
    }

    @Test fun snoozeOnlyReplacesEarlierLeadsForOneOccurrence() {
        val event = base.copy(leads = setOf(0, 5, 10), snoozeMinutes = 7)
        val state = EventAlarms(event, "r", at - 700000).poll(at - 600000).state
        val snoozed = state.snooze(day, at - 600000)
        assertEquals(at - 180000, snoozed.nextTrigger())
        assertTrue(snoozed.poll(at - 300000).due.isEmpty())
        val again = snoozed.poll(at - 180000)
        assertEquals(setOf(day), again.due)
        assertEquals(at, again.next)
        assertTrue(again.state.snoozes.isEmpty())
    }

    @Test fun rebootSkipsExpiredAndExcludedEvents() {
        val event = base.copy(leads = setOf(0), frequency = Frequency.DAILY,
            excluded = setOf(date(1, 2)), until = date(1, 3))
        val batch = EventAlarms(event, "r", at - 1).poll(date(1, 2).atTehran(600))
        assertTrue(batch.due.isEmpty())
        assertEquals(date(1, 3).atTehran(540), batch.next)
        assertNull(batch.state.poll(date(1, 3).atTehran(540)).next)
        assertNull(EventAlarms(base, "r", 0).nextTrigger())
    }
}
