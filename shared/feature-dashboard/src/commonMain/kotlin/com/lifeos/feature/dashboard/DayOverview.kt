package com.lifeos.feature.dashboard

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.habit.weekDays
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.*
import com.lifeos.core.domain.topic.TopicDashboardStats
import com.lifeos.core.domain.topic.topicDashboardStats
import kotlinx.datetime.LocalDate

data class DayMark(val date: LocalDate, val count: Int)
data class Goal(val topic: Topic, val stats: TopicDashboardStats)
data class Appointment(val day: LocalDate, val event: CalendarEvent)

sealed interface Focus {
    data class Meeting(val appointment: Appointment) : Focus
    data class Work(val task: Task) : Focus
    data class Routine(val habit: Habit) : Focus
    data class Deadline(val goal: Goal) : Focus
}

data class DayOverview(
    val tasks: TasksTodayData?,
    val habits: HabitsCardData?,
    val work: List<Task>,
    val routines: List<Habit>,
    val topics: List<Goal>,
    val agenda: List<Appointment>,
    val week: List<DayMark>,
    val completed: Int,
    val total: Int,
) {
    /** A meeting in the next 30 minutes takes precedence over the daily queue. */
    fun focus(today: LocalDate, minute: Int, history: Map<HabitId, Set<LocalDate>>): Focus? {
        val next = agenda.firstOrNull { it.day == today && it.event.end > minute }
        if (next != null && next.event.start <= minute + 30) return Focus.Meeting(next)
        work.firstOrNull { task -> task.dueDate?.let { it <= today } == true }?.let { return Focus.Work(it) }
        topics.firstOrNull { it.stats.percent != 100 && (it.topic.endDate ?: return@firstOrNull false) <= today }
            ?.let { return Focus.Deadline(it) }
        if (next != null) return Focus.Meeting(next)
        routines.firstOrNull { today !in history[it.id].orEmpty() }?.let { return Focus.Routine(it) }
        return work.firstOrNull { it.dueDate == null }?.let { Focus.Work(it) }
    }
}

fun dayOverview(
    today: LocalDate,
    tasks: List<Task>,
    habits: List<Habit>,
    history: Map<HabitId, Set<LocalDate>>,
    topics: List<Topic>,
    events: List<CalendarEvent>,
): DayOverview {
    val taskStats = buildTasksTodayCard(tasks, today).state.valueOrNull()
    val habitStats = buildHabitsCard(habits, history, today).state.valueOrNull()
    val routines = habits.filter { !it.isArchived && it.scheduled(today) }
        .sortedWith(compareBy<Habit> { today in history[it.id].orEmpty() }.thenBy { it.title })
    val open = tasks.filter { it.status != TaskStatus.CANCELLED && !it.isCompleted }
    val work = open.sortedWith(compareBy<Task> {
        val due = it.dueDate
        when {
            due == null -> 2
            due < today -> 0
            due == today -> 1
            else -> 3
        }
    }.thenBy { it.dueDate }.thenByDescending { it.priority.weight }
        .thenByDescending { it.isMajorMission }.thenBy { it.title }.thenBy { it.id.value })
    val grouped = tasks.groupBy { it.topicId }
    val goals = topics.filter { !it.isFolder && !it.isArchived }.map {
        Goal(it, topicDashboardStats(it.id, grouped[it.id].orEmpty(), today))
    }.sortedWith(compareBy<Goal> { it.stats.percent == 100 }
        .thenBy { it.topic.endDate ?: it.stats.nearestDeadline ?: LocalDate(9999, 12, 31) }
        .thenByDescending { it.topic.priority.weight }.thenByDescending { it.topic.startDate }.thenBy { it.topic.title })
    val agenda = (0..6).flatMap { offset ->
        val day = Dates.plusDays(today, offset)
        events.onDay(day).map { Appointment(day, it) }
    }
    val dueCounts = open.groupingBy { it.dueDate }.eachCount()
    val week = weekDays(today).filter { it <= plannerEnd }.map { day ->
        DayMark(day, (dueCounts[day] ?: 0) + events.count { it.occursOn(day) } +
            habits.count { !it.isArchived && it.scheduled(day) && day !in history[it.id].orEmpty() })
    }
    val done = (taskStats?.completedToday ?: 0) + (habitStats?.doneToday ?: 0)
    val planned = (taskStats?.completedToday ?: 0) + (taskStats?.dueToday ?: 0) + routines.size
    return DayOverview(taskStats, habitStats, work, routines, goals, agenda, week, done, planned)
}
