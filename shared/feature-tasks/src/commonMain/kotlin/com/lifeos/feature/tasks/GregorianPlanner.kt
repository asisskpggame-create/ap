package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.planner.plannerEnd
import kotlinx.datetime.LocalDate

val firstPlannerDate = requireNotNull(JalaliDate(Dates.MIN_YEAR, 1, 1).toGregorian())

private fun monthStart(year: Int, month: Int) =
    LocalDate(year + (month - 1) / 12, (month - 1) % 12 + 1, 1)

fun gregorianPick(year: Int, month: Int, day: Int): LocalDate? {
    val first = monthStart(year, month)
    val last = Dates.plusDays(monthStart(year, month + 1), -1)
    if (first > plannerEnd || last < firstPlannerDate) return null
    return LocalDate(year, month, minOf(day, last.day)).coerceIn(firstPlannerDate, plannerEnd)
}

fun gregorianGrid(year: Int, month: Int, today: LocalDate): List<Dates.MonthGridCell> {
    val first = monthStart(year, month)
    val offset = Dates.iranianWeekdayIndex(first.dayOfWeek)
    val count = Dates.plusDays(monthStart(year, month + 1), -1).day
    return List((offset + count + 6) / 7 * 7) { index ->
        val date = Dates.plusDays(first, index - offset)
        if (index !in offset until offset + count || date !in firstPlannerDate..plannerEnd)
            Dates.MonthGridCell(null, null)
        else Dates.MonthGridCell(Dates.fromGregorian(date), date, date == today)
    }
}

fun IranPlanner.navigate(view: CalendarView, step: Int, gregorian: Boolean): IranPlanner {
    if (!gregorian || weekly) return this.step(view, step)
    val index = date.year * 12 + date.month.ordinal + step * if (view == CalendarView.YEAR) 12 else 1
    val next = gregorianPick(index / 12, index % 12 + 1, date.day) ?: when {
        view != CalendarView.YEAR -> return this
        step > 0 && date.year < plannerEnd.year -> plannerEnd
        step < 0 && date.year > firstPlannerDate.year -> firstPlannerDate
        else -> return this
    }
    return IranPlanner(Dates.fromGregorian(next))
}
