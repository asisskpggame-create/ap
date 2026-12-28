package com.lifeos.core.domain.habit

import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/**
 * Current streak of [habitId] = number of consecutive days ending today, or ending yesterday when today is not
 * checked in yet (an unfinished today does not break the streak). Derived, never stored (ADR-003).
 * [today] is supplied by the caller (the domain has no clock); check-ins dated after [today] are ignored and
 * several check-ins on one day count once. Time-zone day boundaries are the caller's job (P4-2c).
 */
fun currentStreak(checkIns: List<HabitCheckIn>, habitId: HabitId, today: LocalDate): Int {
    val days = checkIns.asSequence().filter { it.habitId == habitId && it.date <= today }.map { it.date }.toSet()
    var cursor = if (today in days) today else today.minus(1, DateTimeUnit.DAY)
    var streak = 0
    while (cursor in days) {
        streak++
        cursor = cursor.minus(1, DateTimeUnit.DAY)
    }
    return streak
}
