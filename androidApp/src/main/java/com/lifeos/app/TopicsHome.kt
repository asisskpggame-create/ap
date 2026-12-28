package com.lifeos.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.topic.TopicDashboardStats
import com.lifeos.feature.tasks.*
import com.lifeos.feature.tasks.ui.TaskRow
import com.lifeos.feature.tasks.ui.label
import kotlinx.datetime.LocalDate

@Composable
internal fun ColumnScope.TopicsHome(state: WorkState, today: LocalDate, model: TasksModel, privateNotes: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var folder by rememberSaveable { mutableStateOf<String?>(null) }
    val requested by model.requestedTopic.collectAsState()
    LaunchedEffect(requested) {
        if (requested != null) {
            selected = requested
            model.requestedTopic.value = null
        }
    }
    val draft = state.topicDraft
    if (draft != null) {
        TopicEditor(draft, state, model)
        return
    }
    val topic = state.topics.firstOrNull { it.id.value == selected }
    BackHandler(topic != null) { selected = null }
    if (topic != null) {
        var details by rememberSaveable(topic.id.value) { mutableStateOf(false) }
        if (details) {
            BackHandler { details = false }
            TopicDetail(topic, state, today, model) { details = false }
        } else key(topic.id.value) {
            TopicThread(topic, model, { selected = null }, { details = true })
        }
        return
    }
    TopicBrowser(state, today, model, query, { query = it }, filter, { filter = it }, folder, { folder = it }, privateNotes) { selected = it }
}

@Composable
internal fun TopicSummary(topic: Topic, stats: TopicDashboardStats, today: LocalDate) {
    Text(topic.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(listOfNotNull(topic.tag, stringResource(topic.priority.label())).joinToString("   •   "),
        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    topic.endDate?.let { end ->
        val days = (end.toEpochDays() - today.toEpochDays()).toInt()
        val status = when {
            stats.percent == 100 -> stringResource(R.string.goal_done)
            days == 0 -> stringResource(R.string.today)
            days < 0 -> stringResource(R.string.goal_late, (-days).fa())
            else -> stringResource(R.string.goal_left, days.fa())
        }
        Text(stringResource(R.string.goal_deadline, Dates.fromGregorian(end).persian(), status),
            color = if (days < 0 && stats.percent != 100) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
    }
    if (stats.totalCount > 0) {
        Text(stringResource(R.string.topic_progress, stats.completedCount.fa(), stats.totalCount.fa()) +
            "   •   " + stats.percent?.fa() + "٪")
        ProgressBar(stats.completedCount, stats.totalCount)
        if (stats.overdueCount > 0) Text(stringResource(R.string.overdue_count, stats.overdueCount.fa()),
            color = MaterialTheme.colorScheme.error)
        stats.nearestDeadline?.let {
            Text(stringResource(R.string.next_due, Dates.fromGregorian(it).persian()), style = MaterialTheme.typography.bodySmall)
        }
    } else if (topic.endDate != null) Text(stringResource(R.string.goal_tasks))
}

@Composable
private fun TopicDetail(topic: Topic, state: WorkState, today: LocalDate, model: TasksModel, back: () -> Unit) {
    val page = remember(topic, state.tasks, today) { buildTopicPage(topic, state.tasks.orEmpty(), today) }
    val notes = remember(topic) { topic.noteLines() }
    val habits = remember(state.habits, topic.id) { state.habits.filter { it.topicId == topic.id && !it.isArchived } }
    var section by rememberSaveable(topic.id.value) { mutableIntStateOf(0) }
    var versions by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    if (versions) JournalDialog(state, model, topic) { versions = false }
    if (removing) TrashTopicDialog(topic, { removing = false }) {
        removing = false
        model.trashTopic(topic)
        back()
    }
    if (section == 4) {
        BackHandler { section = 0 }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { section = 0 }) { Text(stringResource(R.string.back)) }
            Text(topic.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Kanban(remember(page) { page.tasks.map { it.task } }, topic, state.busy, model)
        return
    }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = back) { Text(stringResource(R.string.back)) }
                TextButton(onClick = { model.changeTopic(topic) }) { Text(stringResource(R.string.edit_topic)) }
                TextButton(onClick = { model.saveTopic(topic.copy(isArchived = !topic.isArchived)) }, enabled = !state.busy) {
                    Text(stringResource(if (topic.isArchived) R.string.restore else R.string.archive_item))
                }
            }
            ChoiceRow {
                TextButton(onClick = { versions = true }) { Text(stringResource(R.string.versions)) }
                TextButton(onClick = { removing = true }, enabled = !state.busy) {
                    Text(stringResource(R.string.to_trash), color = MaterialTheme.colorScheme.error)
                }
            }
            TopicSummary(topic, page.stats, today)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!topic.isArchived) Button(onClick = { model.edit(null, topic = topic) }) {
                    Text(stringResource(R.string.add_task))
                }
                OutlinedButton(onClick = { section = 4 }) { Text(stringResource(R.string.kanban)) }
            }
            ChoiceRow {
                listOf(R.string.all_tasks, R.string.notes, R.string.tasks, R.string.habits).forEachIndexed { index, label ->
                    FilterChip(index == section, { section = index }, { Text(stringResource(label)) })
                }
            }
        }
        if (section == 0 || section == 1) {
            if (section == 1 && notes.isEmpty()) item { Text(stringResource(R.string.empty_notes)) }
            items(notes, key = { "line-" + it.id }) { line ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (line.kind == NoteKind.CHECK || line.kind == NoteKind.DONE) {
                        Checkbox(line.kind == NoteKind.DONE, { model.saveTopic(topic.toggleLine(line)) },
                            enabled = !state.busy && !topic.isArchived)
                    }
                    NoteContent(line, Modifier.weight(1f))
                    if (!topic.isArchived && line.kind != NoteKind.HEADING && line.text.isNotBlank()) {
                        TextButton(onClick = { model.edit(null, topic = topic, title = line.text.trim()) }) {
                            Text(stringResource(R.string.create_from_line))
                        }
                    }
                }
            }
        }
        if (section == 0 || section == 3) {
            if (section == 3) item {
                OutlinedButton(onClick = {
                    model.editHabit(Habit(HabitId(java.util.UUID.randomUUID().toString()), "عادت جدید", today, topicId = topic.id))
                }) { Text("＋ عادت برای این تاپیک") }
            }
            items(habits, key = { "habit-" + it.id.value }) { habit ->
                HabitCheckRow(habit, state, today, today, model)
                HabitTracker(habit, today, state, model)
            }
        }
        if (section == 0 || section == 2) {
            if (section == 2 && page.tasks.isEmpty()) item { Text(stringResource(R.string.goal_tasks)) }
            items(page.tasks, key = { "task-" + it.task.id.value }) {
                TaskRow(it, { row -> model.edit(row.task) }, { row -> model.toggle(row.task) })
            }
        }
    }
}
