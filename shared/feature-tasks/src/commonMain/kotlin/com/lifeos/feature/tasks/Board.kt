package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.*
import kotlinx.datetime.LocalDate

fun List<Task>.boardColumns() = groupBy { it.status }.mapValues { (_, cards) ->
    cards.sortedWith(compareBy<Task> { it.boardIndex ?: Int.MAX_VALUE }
        .thenByDescending { it.priority.weight }.thenBy { it.title }.thenBy { it.id.value })
}

/** before == null appends to this column. Only changed cards are written. */
fun boardMove(tasks: List<Task>, id: TaskId, to: TaskStatus, before: TaskId?, today: LocalDate): List<Task> {
    val card = tasks.find { it.id == id } ?: return emptyList()
    if (before == id) return emptyList()
    val columns = tasks.boardColumns()
    val target = columns[to].orEmpty().filterNot { it.id == id }.toMutableList()
    val index = if (before == null) target.size else target.indexOfFirst { it.id == before }
    if (index < 0) return emptyList()
    val done = if (to == TaskStatus.COMPLETED) card.completedOn ?: today else null
    target.add(index, card.copy(status = to, completedOn = done))
    if (target == columns[to]) return emptyList()
    val originals = tasks.associateBy { it.id }
    return target.mapIndexedNotNull { position, item ->
        item.copy(boardIndex = position).takeIf { it != originals[it.id] }
    }
}
