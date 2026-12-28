package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.planner.*
import kotlin.test.*

class CalendarTimelineTest {
    private val start = IranPlanner(JalaliDate(1405, 1, 1))
    private fun event(id: String, from: Int, until: Int) = CalendarEvent(id, id, start.date, from, until)

    @Test fun chainsShareWidthAndTouchingEventsReuseLanes() {
        val items = listOf(event("a", 0, 60), event("b", 30, 90), event("c", 60, 100), event("d", 100, 1440))
        val layout = timeline(items.reversed())
        assertEquals(listOf(0, 1, 0, 0), layout.map { it.column })
        assertEquals(listOf(2, 2, 2, 1), layout.map { it.widthInColumns })
    }

    @Test fun tinyCardsCanReserveVisualSpaceWithoutChangingTheirTimes() {
        val short = listOf(event("a", 10, 11), event("b", 11, 12))
        assertTrue(timeline(short).all { it.widthInColumns == 1 })
        val slots = timeline(short, minimumDisplayMinutes = 20)
        assertTrue(slots.all { it.widthInColumns == 2 })
        assertEquals(short, slots.map { it.event })
    }

    @Test fun simultaneousStartHasSeparateColumns() {
        val result = timeline(listOf(event("1", 60, 90), event("2", 60, 80), event("3", 60, 70)))
        assertEquals(setOf(0, 1, 2), result.map { it.column }.toSet())
        assertTrue(result.all { it.widthInColumns == 3 })
    }

    @Test fun allViewsStopAtLastSupportedDay() {
        CalendarView.entries.forEach { view ->
            val last = IranPlanner(IranPlanner.lastDay, view == CalendarView.WEEK || view == CalendarView.DAY)
            assertEquals(last, last.step(view, 1))
        }
        assertEquals(1404, start.step(CalendarView.DAY, -1).selected.year)
        assertEquals(1406, start.step(CalendarView.YEAR, 1).selected.year)
        assertEquals(8, start.step(CalendarView.WEEK, 1).selected.day)
    }

    @Test fun searchFindsNextOccurrenceAndSkipsDeletedDates() {
        val tomorrow = Dates.plusDays(start.date, 1)
        val repeated = event("a", 0, 60).copy(frequency = Frequency.DAILY, excluded = setOf(tomorrow))
        assertEquals(Dates.plusDays(tomorrow, 1), repeated.searchDate(tomorrow))
        assertEquals(start.date, event("b", 0, 60).searchDate(tomorrow))
    }
}
