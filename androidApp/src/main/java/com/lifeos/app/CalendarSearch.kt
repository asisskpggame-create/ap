package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.CalendarEvent
import com.lifeos.core.domain.planner.clockLabel
import com.lifeos.core.domain.planner.plannerEnd
import com.lifeos.feature.tasks.matches
import com.lifeos.feature.tasks.searchDate
import com.lifeos.feature.tasks.searchKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

private data class Match(val title: String, val day: LocalDate, val hour: Int? = null)

@Composable
internal fun CalendarSearch(
    today: LocalDate, tasks: List<Task>, events: List<CalendarEvent>, topics: List<Topic>,
    close: () -> Unit, pick: (LocalDate) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val key = query.searchKey()
    val matches by produceState<List<Match>?>(null, key, today, events, tasks, topics) {
        value = null
        if (key.isEmpty()) return@produceState
        delay(180)
        value = withContext(Dispatchers.Default) {
            buildList {
                events.forEach { event ->
                    if (key in event.title.searchKey() || key in event.notes.searchKey())
                        event.searchDate(today)?.let { add(Match(event.title, it, event.start)) }
                }
                tasks.forEach { task ->
                    val date = task.dueDate
                    if (date != null && date <= plannerEnd && task.status != TaskStatus.CANCELLED &&
                        (key in task.title.searchKey() || key in task.description.searchKey() ||
                            task.subtasks.any { key in it.title.searchKey() })) add(Match(task.title, date))
                }
                topics.forEach { topic ->
                    val date = topic.endDate
                    if (date != null && date <= plannerEnd && !topic.isArchived && topic.matches(key))
                        add(Match(topic.title, date))
                }
            }.sortedWith(compareBy<Match> { it.day < today }
                .thenBy { if (it.day < today) -it.day.toEpochDays() else it.day.toEpochDays() }.thenBy { it.hour })
        }
    }
    AlertDialog(onDismissRequest = close, title = { Text(stringResource(R.string.calendar_search)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(stringResource(R.string.calendar_search_hint)) })
                if (key.isNotEmpty() && matches == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (matches?.isEmpty() == true) Text(stringResource(R.string.no_matches))
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    items(matches.orEmpty()) { match ->
                        Surface(onClick = { pick(match.day) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(match.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(Dates.fromGregorian(match.day).persian() +
                                    (match.hour?.let { "  •  " + clockLabel(it) } ?: ""), color = CalendarRed)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.close_calendar)) } })
}
