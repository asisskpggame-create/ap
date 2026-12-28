package com.lifeos.app

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.feature.tasks.R as TaskResources
import com.lifeos.feature.tasks.boardColumns
import com.lifeos.feature.tasks.ui.label

private fun TaskStatus.titleId() = when (this) {
    TaskStatus.TODO -> TaskResources.string.tasks_status_todo
    TaskStatus.IN_PROGRESS -> TaskResources.string.tasks_status_in_progress
    TaskStatus.COMPLETED -> TaskResources.string.tasks_status_completed
    TaskStatus.CANCELLED -> TaskResources.string.tasks_status_cancelled
}

@Composable
internal fun Kanban(tasks: List<Task>, topic: Topic?, busy: Boolean, model: TasksModel) {
    val columns = remember(tasks) { tasks.boardColumns() }
    val drag = remember { WorkspaceDrag() }
    val horizontal = rememberScrollState()
    val lists = TaskStatus.entries.map { rememberLazyListState() }
    val enabled = !busy && topic?.isArchived != true
    fun destination() = TaskStatus.entries.find { it.name == drag.lane() }
    fun before(status: TaskStatus): TaskId? {
        val cards = columns[status].orEmpty()
        val visible = lists[status.ordinal].layoutInfo.visibleItemsInfo
        val first = drag.insertBefore(visible.mapNotNull { it.key as? String })
        if (first != null) return TaskId(first)
        val last = visible.lastOrNull()?.index ?: return null
        return cards.drop(last + 1).firstOrNull { it.id.value != drag.moving }?.id
    }

    Text(stringResource(R.string.board_help), style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
    DragHost(drag, Modifier.fillMaxSize(),
        label = { id -> tasks.find { it.id.value == id }?.title.orEmpty() },
        scroll = { dx, dy ->
            if (dx != 0f) horizontal.scrollBy(-dx)
            destination()?.let { if (dy != 0f) lists[it.ordinal].scrollBy(dy) }
        },
        drop = { id ->
            val status = destination()
            if (enabled && status != null) model.moveCard(TaskId(id), status, before(status))
        }) {
        Row(Modifier.fillMaxSize().horizontalScroll(horizontal), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TaskStatus.entries.forEach { status ->
                val cards = columns[status].orEmpty()
                val hover = destination() == status
                val marker = if (hover) before(status) else null
                Surface(drag.column(status.name).width(224.dp).fillMaxHeight(), shape = MaterialTheme.shapes.large,
                    color = if (hover) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .5f)) {
                    Column(Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(status.titleId()) + "  " + cards.size.fa(),
                                Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            TextButton(enabled = enabled, onClick = { model.edit(null, topic = topic, status = status) }) {
                                Text(stringResource(R.string.add_short))
                            }
                        }
                        if (cards.isEmpty()) Text(stringResource(R.string.drop_here), Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall)
                        LazyColumn(state = lists[status.ordinal], verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)) {
                            itemsIndexed(cards, key = { _, card -> card.id.value }) { index, card ->
                                if (marker == card.id) DropLine()
                                BoardCard(cards, index, drag, enabled, model)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DropLine() = HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.primary)

@Composable
private fun BoardCard(cards: List<Task>, index: Int, drag: WorkspaceDrag, enabled: Boolean, model: TasksModel) {
    val card = cards[index]
    var menu by remember { mutableStateOf(false) }
    Card(onClick = { model.edit(card) }, enabled = enabled,
        modifier = drag.row(card.id.value).fillMaxWidth().alpha(if (drag.moving == card.id.value) .4f else 1f).glass(20),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (enabled) drag.Handle(card.id.value)
            Text(stringResource(card.priority.label()), Modifier.weight(1f),
                color = if (card.priority.weight >= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium)
            Box {
                TextButton(onClick = { menu = true }, enabled = enabled) { Text(stringResource(R.string.move_item)) }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.move_up)) }, enabled = index > 0, onClick = {
                        menu = false
                        model.moveCard(card.id, card.status, cards[index - 1].id)
                    })
                    DropdownMenuItem(text = { Text(stringResource(R.string.move_down)) }, enabled = index < cards.lastIndex, onClick = {
                        menu = false
                        model.moveCard(card.id, card.status, cards.getOrNull(index + 2)?.id)
                    })
                    HorizontalDivider()
                    TaskStatus.entries.filter { it != card.status }.forEach { status ->
                        DropdownMenuItem(text = { Text(stringResource(status.titleId())) }, onClick = {
                            menu = false
                            model.moveCard(card.id, status, null)
                        })
                    }
                }
            }
        }
        Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
            Text(card.title, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
            card.dueDate?.let { Text(Dates.fromGregorian(it).persian(), style = MaterialTheme.typography.bodySmall) }
            ProgressBar(card.completedSubtaskCount, card.subtasks.size)
        }
    }
}
