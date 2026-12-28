package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class HabitListTest {
    private val today = LocalDate(2026, 12, 20)
    private fun h(id: String, title: String = "عادت $id", archived: Boolean = false) =
        Habit(HabitId(id), title, LocalDate(2026, 1, 1), isArchived = archived)
    private fun c(id: String, day: Int) = HabitCheckIn(HabitId(id), LocalDate(2026, 12, day))

    @Test
    fun streakAndDoneTodayAreDerivedPerHabit() {
        val items = buildHabitList(listOf(h("a"), h("b")), listOf(c("a", 20), c("a", 19), c("b", 18)), today)
        val a = items.first { it.habit.id.value == "a" }
        val b = items.first { it.habit.id.value == "b" }
        assertEquals(2, a.streak); assertEquals(true, a.doneToday)
        assertEquals(0, b.streak); assertEquals(false, b.doneToday)
    }

    @Test
    fun notDoneTodayComesFirstThenTitle() {
        val items = buildHabitList(listOf(h("a", "الف"), h("b", "ب"), h("c", "ج")), listOf(c("a", 20)), today)
        assertEquals(listOf("b", "c", "a"), items.map { it.habit.id.value })
    }

    @Test
    fun archivedHabitsAreHidden() =
        assertEquals(listOf("a"), buildHabitList(listOf(h("a"), h("z", archived = true)), emptyList(), today).map { it.habit.id.value })

    @Test
    fun unfinishedTodayDoesNotBreakStreak() {
        val item = buildHabitList(listOf(h("a")), listOf(c("a", 19), c("a", 18)), today).single()
        assertEquals(2, item.streak)
        assertEquals(false, item.doneToday)
    }

    @Test
    fun toggleAddsWhenNotDoneAndRemovesWhenDone() {
        val open = HabitListItem(h("a"), 0, doneToday = false)
        val done = open.copy(doneToday = true)
        assertIs<CheckInAction.Add>(toggleTodayAction(open, today))
        assertIs<CheckInAction.Remove>(toggleTodayAction(done, today))
        assertEquals(HabitCheckIn(HabitId("a"), today), toggleTodayAction(open, today).checkIn)
    }
}
