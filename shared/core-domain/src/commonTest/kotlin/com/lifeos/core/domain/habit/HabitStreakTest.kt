package com.lifeos.core.domain.habit

import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class HabitStreakTest {
    private val habit = HabitId("h")
    private val today = LocalDate(2026, 12, 19)

    private fun checks(vararg days: Int, id: HabitId = habit) = days.map { HabitCheckIn(id, LocalDate(2026, 12, it)) }

    @Test
    fun noCheckInsIsZero() {
        assertEquals(0, currentStreak(emptyList(), habit, today))
    }

    @Test
    fun consecutiveDaysEndingToday() {
        assertEquals(3, currentStreak(checks(17, 18, 19), habit, today))
    }

    @Test
    fun missingTodayDoesNotBreakTheStreak() {
        assertEquals(2, currentStreak(checks(17, 18), habit, today))
    }

    @Test
    fun missingYesterdayAndTodayBreaksTheStreak() {
        assertEquals(0, currentStreak(checks(16, 17), habit, today))
    }

    @Test
    fun gapInTheMiddleStopsTheCount() {
        assertEquals(2, currentStreak(checks(14, 15, 17, 18, 19).dropLast(1), habit, today))
    }

    @Test
    fun duplicatesOnOneDayCountOnce() {
        assertEquals(2, currentStreak(checks(18, 19, 19, 19), habit, today))
    }

    @Test
    fun futureAndOtherHabitCheckInsAreIgnored() {
        val all = checks(19, 20, 21) + checks(18, id = HabitId("other"))
        assertEquals(1, currentStreak(all, habit, today))
    }

    @Test
    fun streakCrossesMonthBoundary() {
        val all = listOf(
            HabitCheckIn(habit, LocalDate(2026, 11, 30)),
            HabitCheckIn(habit, LocalDate(2026, 12, 1)),
            HabitCheckIn(habit, LocalDate(2026, 12, 2)),
        )
        assertEquals(3, currentStreak(all, habit, LocalDate(2026, 12, 2)))
    }
}
