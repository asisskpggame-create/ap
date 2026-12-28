package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskStatus
import kotlinx.datetime.LocalDate

data class IranPlanner(
    val selected: JalaliDate,
    val weekly: Boolean = false,
) {
    init { require(selected.year <= IranCalendar.LAST_PLANNER_YEAR) }
    val date: LocalDate = requireNotNull(selected.toGregorian())

    companion object {
        val lastDay = JalaliDate(IranCalendar.LAST_PLANNER_YEAR, 12, Dates.monthLength(IranCalendar.LAST_PLANNER_YEAR, 12))
    }

    fun move(direction: Int): IranPlanner {
        require(direction == -1 || direction == 1)
        val next = if (weekly) Dates.fromGregorian(Dates.plusDays(date, direction * 7))
            else Dates.shiftMonth(selected.year, selected.month, selected.day, direction)
        if (next.year > IranCalendar.LAST_PLANNER_YEAR) {
            // The last week may be partial. Never skip the final days or show next year's cells.
            return if (weekly && Dates.iranianWeekRange(selected).days.none { it.first == lastDay }) {
                copy(selected = lastDay)
            } else this
        }
        return if (Dates.parseStrict(next.ascii()) == null) this else copy(selected = next)
    }

    fun cells(today: LocalDate): List<Dates.MonthGridCell> =
        if (weekly) Dates.iranianWeekRange(selected).days.map { (j, g) ->
            if (j.year > IranCalendar.LAST_PLANNER_YEAR) Dates.MonthGridCell(null, null)
            else Dates.MonthGridCell(j, g, g == today)
        }
        else Dates.buildMonthGrid(selected.year, selected.month, Dates.fromGregorian(today))

    fun agenda(tasks: List<Task>, today: LocalDate): List<TaskListItem> =
        buildTaskList(tasks.filter { it.dueDate == date && it.status != TaskStatus.CANCELLED }, TaskFilter(), today)
}

fun taskCountsByDay(tasks: List<Task>): Map<LocalDate, Int> =
    tasks.asSequence().filter { it.status != TaskStatus.CANCELLED }.mapNotNull { it.dueDate }.groupingBy { it }.eachCount()
