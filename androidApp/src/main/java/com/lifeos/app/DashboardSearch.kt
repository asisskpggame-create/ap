package com.lifeos.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.CalendarEvent
import com.lifeos.core.domain.planner.clockLabel
import com.lifeos.feature.dashboard.Appointment
import com.lifeos.feature.tasks.searchKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

private data class DashboardMatch(val icon: Glyph, val name: String, val detail: String, val open: () -> Unit)

@Composable
internal fun DashboardSearch(state: WorkState, events: List<CalendarEvent>, today: LocalDate,
    model: TasksModel, topic: (Topic) -> Unit, appointment: (Appointment) -> Unit, close: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val key = query.searchKey()
    BackHandler(onBack = close)
    LaunchedEffect(Unit) { focus.requestFocus() }
    val results by produceState<List<DashboardMatch>?>(null, key, state, events, today) {
        value = null
        if (key.isBlank()) return@produceState
        delay(180)
        value = withContext(Dispatchers.Default) {
            fun String.matchesKey() = searchKey().contains(key)
            buildList {
                state.tasks.orEmpty().filter { it.title.matchesKey() || it.description.matchesKey() ||
                    it.subtasks.any { sub -> sub.title.matchesKey() } }.forEach { task ->
                    add(DashboardMatch(Glyph.TASK, task.title, if (task.isCompleted) "کار انجام‌شده" else "کار") { model.edit(task) })
                }
                state.topics.filter { !it.isFolder && (it.title.matchesKey() || it.description.matchesKey() ||
                    it.tag.orEmpty().matchesKey() || it.blocks.any { line -> line.text.matchesKey() }) }.forEach { note ->
                    add(DashboardMatch(Glyph.NOTE, note.title, "تاپیک و یادداشت") { topic(note) })
                }
                state.habits.filter { it.title.matchesKey() }.forEach { habit ->
                    add(DashboardMatch(Glyph.HABIT, habit.title, "عادت") { model.editHabit(habit) })
                }
                events.filter { it.title.matchesKey() || it.notes.matchesKey() }.forEach { event ->
                    val date = event.nextDate(today) ?: event.nextDate(event.date) ?: return@forEach
                    val detail = "رویداد  •  " + Dates.fromGregorian(date).persian() + "  •  " + clockLabel(event.start)
                    add(DashboardMatch(Glyph.DATE, event.title, detail) { appointment(Appointment(date, event)) })
                }
            }
        }
    }
    OutlinedTextField(query, { query = it.take(150) }, Modifier.fillMaxWidth().padding(vertical = 10.dp)
        .focusRequester(focus), singleLine = true, label = { Text("جست‌وجو در برنامه") },
        leadingIcon = { Mark(Glyph.SEARCH) }, trailingIcon = { TextButton(onClick = close) { Text("بستن") } })
    val rows = results
    when {
        key.isBlank() -> Text("در کارها، رویدادها، عادت‌ها و متن نوشته‌ها جست‌وجو کن.")
        rows == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
        rows.isEmpty() -> Text("چیزی پیدا نشد.")
        else -> LazyColumn(Modifier.fillMaxSize()) {
            items(rows) { row ->
                DashboardLink(row.icon, row.name, row.detail) { close(); row.open() }
                HorizontalDivider()
            }
        }
    }
}
