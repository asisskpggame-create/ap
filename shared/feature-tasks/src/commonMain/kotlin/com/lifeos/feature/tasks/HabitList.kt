package com.lifeos.feature.tasks

import com.lifeos.core.domain.habit.progress
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import kotlinx.datetime.LocalDate

/** One habit row. [streak] and [doneToday] are derived from check-ins, never stored (ADR-003). */
data class HabitListItem(val habit: Habit, val streak: Int, val doneToday: Boolean)

/**
 * P4-2d. Archived habits are hidden. Habits not done today come first (they are what the user must act on), then by
 * title. [today] is the caller's civil date; the time-zone day boundary is P4-2c. A habit whose `startDate` is still in
 * the future is shown like any other (D-18).
 */
fun buildHabitList(habits: List<Habit>, checkIns: List<HabitCheckIn>, today: LocalDate): List<HabitListItem> {
    val history = checkIns.groupBy({ it.habitId }, { it.date })
    return habits.filter { !it.isArchived }
        .map { h ->
            val dates = history[h.id].orEmpty().toSet()
            HabitListItem(
                habit = h,
                streak = h.progress(dates, today).streak,
                doneToday = h.scheduled(today) && today in dates,
            )
        }
        .sortedWith(compareBy<HabitListItem> { it.doneToday }.thenBy { it.habit.title })
}

sealed interface CheckInAction {
    val checkIn: HabitCheckIn
    data class Add(override val checkIn: HabitCheckIn) : CheckInAction
    data class Remove(override val checkIn: HabitCheckIn) : CheckInAction
}

/** Tapping the box flips today's check-in: not done ⇒ [CheckInAction.Add], done ⇒ [CheckInAction.Remove]. */
fun toggleTodayAction(item: HabitListItem, today: LocalDate): CheckInAction {
    val checkIn = HabitCheckIn(item.habit.id, today)
    return if (item.doneToday) CheckInAction.Remove(checkIn) else CheckInAction.Add(checkIn)
}
