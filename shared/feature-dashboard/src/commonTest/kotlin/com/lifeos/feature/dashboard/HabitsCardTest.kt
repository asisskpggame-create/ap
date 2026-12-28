package com.lifeos.feature.dashboard

import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class HabitsCardTest {
    private val today = LocalDate(2026, 12, 20)
    private val d1 = LocalDate(2026, 12, 19)
    private val d2 = LocalDate(2026, 12, 18)
    private val start = LocalDate(2026, 12, 1)

    private fun habit(id: String, startDate: LocalDate = start, archived: Boolean = false) =
        Habit(HabitId(id), "h$id", startDate, isArchived = archived)

    private fun check(id: String, date: LocalDate) = HabitCheckIn(HabitId(id), date)

    @Test
    fun noHabitIsNoDataNotZero() {
        val card = buildHabitsCard(emptyList(), emptyList(), today)
        assertEquals(CardState.NoData, card.state)
        assertEquals(DashboardCardId.HABITS, card.id)
    }

    @Test
    fun archivedOrNotYetStartedHabitsAreNoData() {
        val habits = listOf(habit("a", archived = true), habit("b", startDate = LocalDate(2026, 12, 21)))
        assertEquals(CardState.NoData, buildHabitsCard(habits, emptyList(), today).state)
    }

    @Test
    fun activeHabitsWithoutCheckInsAreARealZero() {
        val card = buildHabitsCard(listOf(habit("a"), habit("b")), emptyList(), today)
        assertEquals(CardState.Ready(HabitsCardData(activeCount = 2, doneToday = 0, bestStreak = 0)), card.state)
    }

    @Test
    fun countsOnlyScheduledHabitsAndSkipsRestDays() {
        val sunday = habit("sun").copy(weekdays = setOf(1))
        val saturday = habit("sat").copy(weekdays = setOf(0))
        val checks = listOf(check("sun", LocalDate(2026, 12, 13)), check("sun", today))
        val card = buildHabitsCard(listOf(sunday, saturday), checks, today)
        assertEquals(CardState.Ready(HabitsCardData(1, 1, 2)), card.state)
    }

    @Test
    fun countsDoneTodayAndBestStreak() {
        val habits = listOf(habit("a"), habit("b"), habit("gone", archived = true))
        val checkIns = listOf(
            check("a", today), check("a", d1), check("a", d2), // streak 3, done today
            check("b", d1),                                    // streak 1 (today unfinished does not break it), not done today
            check("gone", today),                              // archived: ignored
        )
        val card = buildHabitsCard(habits, checkIns, today)
        assertEquals(CardState.Ready(HabitsCardData(activeCount = 2, doneToday = 1, bestStreak = 3)), card.state)
    }
}
