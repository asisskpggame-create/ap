package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.domain.planner.CalendarEvent
import kotlinx.datetime.LocalDate

enum class CalendarView { YEAR, MONTH, WEEK, DAY }

fun IranPlanner.step(view: CalendarView, direction: Int): IranPlanner {
    require(direction == -1 || direction == 1)
    val j = selected
    val next = when (view) {
        CalendarView.MONTH -> return copy(weekly = false).move(direction)
        CalendarView.WEEK -> return copy(weekly = true).move(direction)
        CalendarView.YEAR -> Dates.shiftYear(j.year, j.month, j.day, direction)
        CalendarView.DAY -> Dates.fromGregorian(Dates.plusDays(date, direction))
    }
    return if (next.year in Dates.MIN_YEAR..IranCalendar.LAST_PLANNER_YEAR) {
        IranPlanner(next, weekly = view == CalendarView.DAY)
    } else this
}

data class DayPlacement(val event: CalendarEvent, val column: Int, val widthInColumns: Int)

/** Allocate a lane for each overlapping event. A new cluster uses the entire available width. */
fun timeline(events: List<CalendarEvent>, minimumDisplayMinutes: Int = 1): List<DayPlacement> {
    require(minimumDisplayMinutes in 1..1440)
    val output = mutableListOf<DayPlacement>()
    val cluster = mutableListOf<Pair<CalendarEvent, Int>>()
    val ends = mutableListOf<Int>()
    fun flush() {
        cluster.forEach { (event, lane) -> output.add(DayPlacement(event, lane, ends.size)) }
        cluster.clear()
        ends.clear()
    }
    for (event in events.sortedWith(compareBy(CalendarEvent::start, CalendarEvent::end, CalendarEvent::id))) {
        if (ends.all { it <= event.start }) flush()
        val available = ends.indexOfFirst { it <= event.start }
        val lane = if (available == -1) ends.size else available
        val bottom = maxOf(event.end, event.start + minimumDisplayMinutes)
        if (lane == ends.size) ends.add(bottom) else ends[lane] = bottom
        cluster.add(event to lane)
    }
    flush()
    return output
}

fun CalendarEvent.searchDate(today: LocalDate): LocalDate? = nextDate(today) ?: nextDate(date)
