package com.lifeos.feature.dashboard

import com.lifeos.core.domain.habit.progress
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import kotlinx.datetime.LocalDate

/** [bestStreak] is the longest CURRENT streak among the active habits (derived, never stored; ADR-003). */
data class HabitsCardData(val activeCount: Int, val doneToday: Int, val bestStreak: Int)

data class HabitsCard(val state: CardState<HabitsCardData>) : DashboardCard {
    override val id: DashboardCardId get() = DashboardCardId.HABITS
}

/**
 * Count only habits scheduled today. Rest days must not lower today's completion rate.
 */
fun buildHabitsCard(habits: List<Habit>, checkIns: List<HabitCheckIn>, today: LocalDate): HabitsCard {
    return buildHabitsCard(habits, checkIns.groupBy({ it.habitId }, { it.date }).mapValues { it.value.toSet() }, today)
}

internal fun buildHabitsCard(habits: List<Habit>, history: Map<HabitId, Set<LocalDate>>, today: LocalDate): HabitsCard {
    val active = habits.filter { !it.isArchived && it.scheduled(today) }
    if (active.isEmpty()) return HabitsCard(CardState.NoData)

    val doneToday = active.count { today in history[it.id].orEmpty() }
    val bestStreak = active.maxOf { it.progress(history[it.id].orEmpty(), today).streak }
    return HabitsCard(CardState.Ready(HabitsCardData(active.size, doneToday, bestStreak)))
}
