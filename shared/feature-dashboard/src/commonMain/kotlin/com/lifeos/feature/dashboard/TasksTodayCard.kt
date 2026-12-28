package com.lifeos.feature.dashboard

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskStatus
import kotlinx.datetime.LocalDate

/** Counts of real tasks relative to "today" (supplied by the caller; the Tehran day boundary is P4-2c). */
data class TasksTodayData(val dueToday: Int, val overdue: Int, val completedToday: Int)

data class TasksTodayCard(val state: CardState<TasksTodayData>) : DashboardCard {
    override val id: DashboardCardId get() = DashboardCardId.TASKS_TODAY
}

/**
 * P5-1c. CANCELLED tasks are ignored. No remaining task ⇒ [CardState.NoData]; tasks that exist but none is due
 * gives a REAL zero. [TasksTodayData.dueToday] and [TasksTodayData.overdue] count OPEN tasks only
 * (due == today / due < today); [TasksTodayData.completedToday] counts `completedOn == today`.
 */
fun buildTasksTodayCard(tasks: List<Task>, today: LocalDate): TasksTodayCard {
    val counted = tasks.filter { it.status != TaskStatus.CANCELLED }
    if (counted.isEmpty()) return TasksTodayCard(CardState.NoData)

    val open = counted.filter { !it.isCompleted }
    return TasksTodayCard(
        CardState.Ready(
            TasksTodayData(
                dueToday = open.count { it.dueDate == today },
                overdue = open.count { task -> task.dueDate?.let { it < today } == true },
                completedToday = counted.count { it.completedOn == today },
            ),
        ),
    )
}
