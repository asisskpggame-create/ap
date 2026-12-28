package com.lifeos.app

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.plannerEnd
import com.lifeos.core.domain.habit.progress
import com.lifeos.feature.tasks.topicOptions
import com.lifeos.feature.tasks.ui.label
import com.lifeos.core.domain.habit.weekDays
import java.util.UUID
import kotlinx.datetime.LocalDate

@Composable
internal fun HabitsHome(state: WorkState, today: LocalDate, model: TasksModel) {
    val draft = state.habitDraft
    if (draft != null) {
        HabitEditor(draft, state, model)
        return
    }
    var archived by rememberSaveable { mutableStateOf(false) }
    var offset by rememberSaveable { mutableIntStateOf(0) }
    val week = remember(today, offset) { weekDays(Dates.plusDays(today, offset * 7)) }
    val habits = remember(state.habits, archived, today) {
        state.habits.filter { it.isArchived == archived }.sortedByDescending { it.scheduled(today) }
    }
    val topics = remember(state.topics) { state.topics.associateBy { it.id } }
    val title = stringResource(R.string.new_habit)
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.habits), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { archived = !archived; offset = 0 }) {
                    Text(stringResource(if (archived) R.string.active_items else R.string.archive))
                }
                if (!archived) Button(onClick = {
                    model.editHabit(Habit(HabitId(UUID.randomUUID().toString()), title, today))
                }) { Text(title) }
            }
            if (!archived && habits.isNotEmpty()) {
                val due = habits.filter { it.scheduled(today) }
                val done = due.count { today in state.history[it.id].orEmpty() }
                Text(stringResource(R.string.habit_today, done.fa(), due.size.fa()),
                    style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                ProgressBar(done, due.size)
            }
            if (habits.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { offset-- }, enabled = habits.any { it.startDate < week.first() }) {
                        Text(stringResource(R.string.previous))
                    }
                    TextButton(onClick = { offset = 0 }) { Text(stringResource(R.string.this_week)) }
                    TextButton(onClick = { offset++ }, enabled = offset < 0) { Text(stringResource(R.string.next)) }
                }
                Text(stringResource(R.string.week_range, Dates.fromGregorian(week.first()).persian(),
                    Dates.fromGregorian(minOf(week.last(), plannerEnd)).persian()))
            }
        }
        if (habits.isEmpty()) item {
            Text(stringResource(if (archived) R.string.empty_archive else R.string.empty_habits))
        }
        items(habits, key = { it.id.value }) { habit ->
            val dates = state.history[habit.id].orEmpty()
            val stats = remember(habit, dates, today) { habit.progress(dates, today) }
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(habit.title, fontWeight = FontWeight.Bold)
                            Text(listOfNotNull(stringResource(habit.category.label()), topics[habit.topicId]?.title)
                                .joinToString(" • "), style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(onClick = { model.editHabit(habit) }) { Text(stringResource(R.string.edit_item)) }
                        if (habit.canRecord(today, today)) Checkbox(today in dates,
                            { model.checkHabit(habit.id, today) }, enabled = !state.busy,
                            modifier = Modifier.semantics { contentDescription = habit.title })
                    }
                    HabitTracker(habit, today, state, model)
                    Row(Modifier.fillMaxWidth()) {
                        week.forEachIndexed { index, day ->
                            if (day > plannerEnd) Spacer(Modifier.weight(1f))
                            else Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(Dates.WEEKDAY_SHORT_FA[index], style = MaterialTheme.typography.labelSmall)
                                val checked = day in dates
                                val colors = MaterialTheme.colorScheme
                                val label = stringResource(R.string.habit_check, habit.title, Dates.fromGregorian(day).persian())
                                Surface(onClick = { model.checkHabit(habit.id, day) },
                                    enabled = habit.canRecord(day, today) && !state.busy,
                                    modifier = Modifier.semantics { contentDescription = label },
                                    shape = CircleShape, color = when {
                                        checked -> colors.primary
                                        day == today -> colors.primaryContainer
                                        habit.scheduled(day) -> colors.surfaceVariant
                                        else -> colors.surface
                                    }) {
                                    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                                        Text(when {
                                            checked -> "✓"
                                            !habit.scheduled(day) -> "–"
                                            else -> Dates.fromGregorian(day).day.fa()
                                        }, color = if (checked) colors.onPrimary else colors.onSurface)
                                    }
                                }
                            }
                        }
                    }
                    Text(stringResource(R.string.habit_streaks, stats.streak.fa(), stats.best.fa(), stats.total.fa()),
                        style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.habit_recent, stats.recentDone.fa(), stats.recentPlanned.fa()),
                        style = MaterialTheme.typography.bodySmall)
                    ProgressBar(stats.recentDone, stats.recentPlanned)
                }
            }
        }
    }
}

@Composable
internal fun HabitCheckRow(habit: Habit, state: WorkState, day: LocalDate, today: LocalDate, model: TasksModel) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(day in state.history[habit.id].orEmpty(), { model.checkHabit(habit.id, day) },
            enabled = habit.canRecord(day, today) && !state.busy,
            modifier = Modifier.semantics { contentDescription = habit.title })
        Text(habit.title + if (habit.target > 1) " · ${habit.amount(day, state).fa()} از ${habit.target.fa()} ${habit.unit}" else "", Modifier.weight(1f))
        if (!habit.scheduled(day)) Text(stringResource(R.string.rest_day), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
internal fun ProgressBar(done: Int, total: Int) {
    if (total > 0) LinearProgressIndicator(progress = { done.toFloat() / total },
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
}

@Composable
internal fun ChoiceRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp), content = content)
}

@Composable
private fun HabitEditor(habit: Habit, state: WorkState, model: TasksModel) {
    val existing = state.habits.any { it.id == habit.id }
    var title by rememberSaveable(habit.id.value) { mutableStateOf(if (existing) habit.title else "") }
    var category by rememberSaveable(habit.id.value) { mutableStateOf(habit.category) }
    var topic by rememberSaveable(habit.id.value) { mutableStateOf(habit.topicId?.value) }
    var days by rememberSaveable(habit.id.value) { mutableStateOf(habit.weekdays.toList()) }
    var target by rememberSaveable(habit.id.value) { mutableStateOf(habit.target.fa()) }
    var unit by rememberSaveable(habit.id.value) { mutableStateOf(habit.unit) }
    val goal = target.toIntOrNull()?.takeIf { it in 1..99999 }
    val unchanged = goal == habit.target && unit == habit.unit && title == habit.title && category == habit.category &&
        topic == habit.topicId?.value && days.toSet() == habit.weekdays
    val names = stringArrayResource(R.array.weekdays)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { model.editHabit(null) }) { Text(stringResource(R.string.cancel)) }
            Button(enabled = !state.busy && title.isNotBlank() && days.isNotEmpty() && goal != null && unit.isNotBlank(), onClick = {
                model.saveHabit(habit.copy(title = title.trim(), category = category, weekdays = days.toSet(),
                    target = goal ?: return@Button, unit = unit.trim(), topicId = topic?.let(::TopicId)))
            }) { Text(stringResource(R.string.save)) }
        }
        if (!existing) ChoiceRow {
            listOf(Triple("نوشیدن آب", 8, "لیوان"), Triple("مطالعه", 20, "صفحه"),
                Triple("پیاده‌روی", 30, "دقیقه"), Triple("مدیتیشن", 10, "دقیقه")).forEach { (name, count, measure) ->
                AssistChip(onClick = { title = name; target = count.fa(); unit = measure }, label = { Text(name) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AmountField(target, Modifier.weight(1f), "هدف روزانه") { target = it }
            OutlinedTextField(unit, { unit = it.take(24) }, Modifier.weight(1f), singleLine = true,
                label = { Text("واحد") })
        }
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.habit_title)) })
        ChoiceRow {
            TaskCategory.entries.forEach { item ->
                FilterChip(category == item, { category = item }, { Text(stringResource(item.label())) })
            }
        }
        Text(stringResource(R.string.habit_days), style = MaterialTheme.typography.titleMedium)
        ChoiceRow {
            TextButton(onClick = { days = listOf(5, 6) }) { Text("آخر هفته") }
            TextButton(onClick = { days = (0..6).toList() }) { Text(stringResource(R.string.all_days)) }
            TextButton(onClick = { days = (0..4).toList() }) { Text(stringResource(R.string.work_days)) }
        }
        names.toList().chunked(3).forEachIndexed { group, labels ->
            ChoiceRow {
                labels.forEachIndexed { i, name ->
                    val index = group * 3 + i
                    FilterChip(index in days, { days = if (index in days) days - index else days + index }, { Text(name) })
                }
            }
        }
        if (existing) Text(stringResource(R.string.schedule_change), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.link_goal), style = MaterialTheme.typography.titleMedium)
        ChoiceRow {
            FilterChip(topic == null, { topic = null }, { Text(stringResource(R.string.none_selected)) })
            topicOptions(state.topics, habit.topicId).forEach {
                FilterChip(topic == it.id.value, { topic = it.id.value }, { Text(it.label) })
            }
        }
        if (existing) OutlinedButton(enabled = !state.busy && unchanged, onClick = {
            model.saveHabit(habit.copy(isArchived = !habit.isArchived))
        }) { Text(stringResource(if (habit.isArchived) R.string.restore else R.string.archive_item)) }
    }
}
