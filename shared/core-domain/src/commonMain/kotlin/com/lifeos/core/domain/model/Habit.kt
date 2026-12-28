package com.lifeos.core.domain.model

import com.lifeos.core.common.calendar.CalendarDateEngine
import kotlinx.datetime.LocalDate

/**
 * A recurring habit. There is deliberately NO stored streak/completedToday (old project had both): they are
 * derived from [HabitCheckIn] records by the habit logic (P4-2), so they cannot drift out of sync.
 */
data class Habit(
    val id: HabitId,
    val title: String,
    val startDate: LocalDate,
    val category: TaskCategory = TaskCategory.HEALTH,
    val isArchived: Boolean = false,
    val weekdays: Set<Int> = (0..6).toSet(),
    val topicId: TopicId? = null,
    val target: Int = 1,
    val unit: String = "بار",
) {
    init {
        requireNotBlank(title, "Habit title")
        require(target in 1..99999 && unit.isNotBlank() && unit.length <= 24)
        require(weekdays.isNotEmpty() && weekdays.all { it in 0..6 })
    }

    fun scheduled(day: LocalDate) = day >= startDate &&
        CalendarDateEngine.iranianWeekdayIndex(day.dayOfWeek) in weekdays

    fun canRecord(day: LocalDate, today: LocalDate) = !isArchived && day <= today && scheduled(day)
}

/** One day on which the habit was done (civil date). At most one per habit per day is enforced by persistence (P1-3). */
data class HabitCheckIn(
    val habitId: HabitId,
    val date: LocalDate,
)
