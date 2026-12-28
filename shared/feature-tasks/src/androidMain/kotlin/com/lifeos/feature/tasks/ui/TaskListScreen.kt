package com.lifeos.feature.tasks.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.lifeos.core.common.PersianDigits
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.feature.tasks.R
import com.lifeos.feature.tasks.TaskListItem

/** P4-1d. Stateless: the caller builds [items] with `buildTaskList` and owns [query]. Shows the list only. */
@Composable
fun TaskListScreen(
    items: List<TaskListItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpen: (TaskListItem) -> Unit,
    modifier: Modifier = Modifier,
    onToggle: ((TaskListItem) -> Unit)? = null,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text(stringResource(R.string.tasks_search)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            if (items.isEmpty()) {
                Text(stringResource(R.string.tasks_empty), style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(items, key = { it.task.id.value }) { TaskRow(it, onOpen, onToggle) }
                }
            }
        }
    }
}

@Composable
fun TaskRow(item: TaskListItem, onOpen: (TaskListItem) -> Unit, onToggle: ((TaskListItem) -> Unit)? = null) {
    val task = item.task
    val status = when (task.status) {
        TaskStatus.TODO -> R.string.tasks_status_todo
        TaskStatus.IN_PROGRESS -> R.string.tasks_status_in_progress
        TaskStatus.COMPLETED -> R.string.tasks_status_completed
        TaskStatus.CANCELLED -> R.string.tasks_status_cancelled
    }
    Card(modifier = Modifier.fillMaxWidth(), onClick = { onOpen(item) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .76f),
            contentColor = MaterialTheme.colorScheme.onSurface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceBright),
        shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onToggle != null && task.status != TaskStatus.CANCELLED) {
                val label = stringResource(R.string.tasks_toggle, task.title)
                Checkbox(task.isCompleted, { onToggle(item) }, Modifier.semantics { contentDescription = label })
            }
            Column(Modifier.weight(1f).padding(4.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null)
                val parts = listOfNotNull(
                    task.customCategory ?: stringResource(task.category.label()),
                    if (task.status != TaskStatus.TODO) stringResource(status) else null,
                    if (task.status == TaskStatus.TODO || task.status == TaskStatus.IN_PROGRESS)
                        stringResource(task.priority.label()) else null,
                    task.dueDate?.let { JalaliDate.fromGregorian(it).persian() },
                    if (item.isOverdue) stringResource(R.string.tasks_overdue) else null,
                    if (task.subtasks.isNotEmpty()) PersianDigits.toPersian("${task.completedSubtaskCount}/${task.subtasks.size}") else null,
                )
                Text(parts.joinToString("  ·  "), style = MaterialTheme.typography.bodySmall,
                    color = if (item.isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
