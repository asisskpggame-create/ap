package com.lifeos.core.domain.habit

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.Habit
import kotlinx.datetime.LocalDate

data class HabitProgress(
    val streak: Int,
    val best: Int,
    val recentDone: Int,
    val recentPlanned: Int,
    val total: Int,
)

/** The current schedule is used for statistics. Rest days don't break a run. */
fun Habit.progress(history: Set<LocalDate>, today: LocalDate): HabitProgress {
    val days = history.filter { it <= today && scheduled(it) }.sorted()
    fun previous(day: LocalDate): LocalDate? {
        for (offset in 1..7) {
            val before = Dates.plusDays(day, -offset)
            if (before < startDate) break
            if (scheduled(before)) return before
        }
        return null
    }
    var run = 0
    var best = 0
    var last: LocalDate? = null
    for (day in days) {
        run = if (last == previous(day)) run + 1 else 1
        best = maxOf(run, best)
        last = day
    }
    val current = if (last == today || last == previous(today)) run else 0
    val recent = Dates.plusDays(today, -29)
    val planned = (0..29).count { scheduled(Dates.plusDays(today, -it)) }
    return HabitProgress(current, best, days.count { it >= recent }, planned, days.size)
}

fun weekDays(day: LocalDate): List<LocalDate> {
    val index = Dates.iranianWeekdayIndex(day.dayOfWeek)
    return List(7) { Dates.plusDays(day, it - index) }
}
