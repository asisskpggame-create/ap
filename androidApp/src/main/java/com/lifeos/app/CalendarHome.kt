package com.lifeos.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.PersianDigits
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.planner.onDay
import com.lifeos.feature.tasks.*
import com.lifeos.feature.tasks.ui.TaskRow
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlin.math.abs

internal fun Int.fa() = PersianDigits.toPersian(toString())

@Composable
internal fun CalendarHome(today: LocalDate, tasks: List<Task>, state: WorkState, model: TasksModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("home_layout", android.content.Context.MODE_PRIVATE) }
    var gregorian by remember { mutableStateOf(prefs.getBoolean("gregorian", false)) }
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    var view by rememberSaveable { mutableStateOf(CalendarView.MONTH) }
    var chooseMonth by rememberSaveable { mutableStateOf(false) }
    var browse by rememberSaveable { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf(false) }
    var focusToday by remember { mutableIntStateOf(0) }
    val requested by model.requestedDay.collectAsState()
    val calendar by model.calendar.ui.collectAsState()
    val editor = model.eventEditor
    val minute by produceState(tehranMinute()) {
        while (true) { delay(15000); value = tehranMinute() }
    }
    val page = remember(picked, view, today) {
        val anchor = picked?.let(Dates::parseStrict) ?: Dates.fromGregorian(today)
        IranPlanner(if (anchor.year > IranCalendar.LAST_PLANNER_YEAR) IranPlanner.lastDay else anchor,
            view == CalendarView.DAY || view == CalendarView.WEEK)
    }
    val selected = page.selected
    val previous = remember(page, view, gregorian) { page.navigate(view, -1, gregorian) }
    val next = remember(page, view, gregorian) { page.navigate(view, 1, gregorian) }
    val months = stringArrayResource(R.array.months)
    val weekday = stringArrayResource(R.array.weekdays)[Dates.iranianWeekdayIndex(page.date.dayOfWeek)]
    val rows = remember(page, tasks, today) { page.agenda(tasks, today) }
    val cells = remember(page, today, gregorian) {
        if (gregorian && !page.weekly) gregorianGrid(page.date.year, page.date.month.ordinal + 1, today)
        else page.cells(today)
    }
    val goals = remember(state.topics) { state.topics.filter { !it.isArchived && it.endDate != null }.groupBy { it.endDate } }
    val dueGoals = goals[page.date].orEmpty()
    val planned = remember(state.habits, page.date) { state.habits.filter { !it.isArchived && it.scheduled(page.date) } }
    val counts = remember(tasks) { taskCountsByDay(tasks) }
    val marks = remember(counts, cells, calendar.events, goals) {
        cells.mapNotNull { it.gregorianDate }.associateWith { day ->
            DayMarks(counts[day] ?: 0, calendar.events.count { it.occursOn(day) }, goals[day].orEmpty().size)
        }
    }
    val schedule = remember(calendar.events, page.date) { calendar.events.onDay(page.date) }
    val official = remember(selected) { IranCalendar.lookup(selected) }
    val list = rememberLazyListState()
    val hourPx = with(LocalDensity.current) { HourHeight.roundToPx() }

    fun go(day: JalaliDate, mode: CalendarView) {
        picked = day.ascii()
        view = mode
    }
    fun move(direction: Int) = go(if (direction > 0) next.selected else previous.selected, view)
    fun up() { view = if (view == CalendarView.MONTH) CalendarView.YEAR else CalendarView.MONTH }
    BackHandler(view != CalendarView.MONTH && editor.draft == null) { up() }
    LaunchedEffect(requested, editor.draft == null) {
        if (requested != null && editor.draft == null) {
            picked = requested
            chooseMonth = false
            browse = false
            search = false
            adding = false
            view = CalendarView.WEEK
            model.requestedDay.value = null
        }
    }
    LaunchedEffect(page.date, view, focusToday) {
        if (view == CalendarView.DAY) {
            val anchor = if (today == page.date) minute else schedule.firstOrNull()?.start ?: 540
            list.scrollToItem(0, ((anchor / 60 - 1).coerceAtLeast(0)) * hourPx)
        } else if (view != CalendarView.YEAR) list.scrollToItem(0)
    }
    EventDialogs(editor, calendar) { model.calendar.refresh() }
    if (chooseMonth) MonthPicker(selected, gregorian, { chooseMonth = false }) {
        chooseMonth = false
        go(it, CalendarView.MONTH)
    }
    if (browse && official != null) MonthOccasionsDialog(selected, { browse = false }) {
        browse = false
        go(it, CalendarView.WEEK)
    }
    if (search) CalendarSearch(today, tasks, calendar.events, state.topics, { search = false }) {
        search = false
        go(Dates.fromGregorian(it), CalendarView.WEEK)
    }
    if (adding) AlertDialog(onDismissRequest = { adding = false },
        title = { Text(selected.persian()) },
        text = {
            Column {
                TextButton(onClick = {
                    adding = false
                    editor.create(page.date, if (page.date == today) minOf(23, minute / 60 + 1) else 9)
                }, enabled = calendar.loaded) { Text(stringResource(R.string.event_add)) }
                TextButton(onClick = { adding = false; model.edit(null, date = selected) }) {
                    Text(stringResource(R.string.add_task))
                }
            }
        },
        confirmButton = { TextButton(onClick = { adding = false }) { Text(stringResource(R.string.cancel)) } })

    Column(Modifier.fillMaxSize().padding(vertical = 4.dp).glass(24).padding(horizontal = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            listOf("شمسی", "میلادی").forEachIndexed { index, label ->
                FilterChip(gregorian == (index == 1), {
                    gregorian = index == 1
                    prefs.edit().putBoolean("gregorian", gregorian).apply()
                }, { Text(label) })
            }
            DayNoticeToggle(model)
            Text(if (gregorian) selected.persian() else Dates.formatGregorianShort(page.date),
                Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
        }
        CalendarNavigation(view, selected, gregorian, ::up, { chooseMonth = true }, { search = true }, { adding = true })
        Column(Modifier.weight(1f).pointerInput(page, view, gregorian) {
            var distance = 0f
            detectHorizontalDragGestures(onDragStart = { distance = 0f }, onDragEnd = {
                if (abs(distance) > 58.dp.toPx()) move(if (distance > 0f) 1 else -1)
            }) { change, delta -> change.consume(); distance += delta }
        }) {
            if (view == CalendarView.YEAR) {
                YearOverview(if (gregorian) page.date.year else selected.year, today, gregorian) { go(it, CalendarView.MONTH) }
            } else {
                if (page.weekly) CalendarGrid(page, cells, marks, gregorian) { go(it, view) }
                if (view == CalendarView.DAY) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(weekday + "  •  " + Dates.formatGregorianShort(page.date), Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { view = CalendarView.WEEK }) { Text(stringResource(R.string.agenda_day)) }
                    }
                }
                LazyColumn(Modifier.fillMaxSize(), state = list, verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)) {
                    if (view == CalendarView.MONTH) item {
                        CalendarGrid(page, cells, marks, gregorian) {
                            go(it, if (it == selected) CalendarView.DAY else CalendarView.MONTH)
                        }
                    }
                    if (view == CalendarView.DAY) item {
                        DayTimeline(schedule, minute.takeIf { page.date == today },
                            { hour -> if (calendar.loaded) editor.create(page.date, hour) },
                            { editor.open(it, page.date) })
                    } else {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.date_label, weekday, selected.day.fa(), months[selected.month - 1]),
                                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(Dates.formatGregorianShort(page.date), style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick = { view = CalendarView.DAY }) {
                                    Text(stringResource(R.string.event_hours), color = CalendarRed)
                                }
                            }
                        }
                        items(schedule, key = { "event-" + it.id }) { event ->
                            EventCard(event) { editor.open(event, page.date) }
                        }
                    }
                    item { CalendarAlerts(calendar) { model.calendar.refresh() } }
                    items(dueGoals, key = { "goal-" + it.id.value }) { goal ->
                        OutlinedButton(onClick = { model.requestedTopic.value = goal.id.value }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.goal_due, goal.title), color = CalendarPurple)
                        }
                    }
                    items(rows, key = { it.task.id.value }) {
                        TaskRow(it, { row -> model.edit(row.task) }, { row -> model.toggle(row.task) })
                    }
                    if (planned.isNotEmpty()) item {
                        Text(stringResource(R.string.habits), style = MaterialTheme.typography.titleMedium)
                    }
                    items(planned, key = { "habit-" + it.id.value }) { habit ->
                        HabitCheckRow(habit, state, page.date, today, model)
                    }
                    if (official != null) item {
                        PublishedDayDetails(official, months[selected.month - 1]) { browse = true }
                    }
                    if (rows.isEmpty() && schedule.isEmpty() && planned.isEmpty() && dueGoals.isEmpty() && calendar.loaded) item {
                        Text(stringResource(R.string.empty_day), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        CalendarFooter(view, { view = it }, {
            picked = null
            if (view == CalendarView.YEAR) view = CalendarView.MONTH
            focusToday++
        },
            previous.selected != selected, next.selected != selected, ::move)
    }
}

internal fun tehranMinute(): Int = LocalTime.now(ZoneId.of("Asia/Tehran")).toSecondOfDay() / 60
