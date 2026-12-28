package com.lifeos.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.PersianDigits
import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.feature.tasks.TaskFilter
import com.lifeos.feature.tasks.TaskView
import com.lifeos.feature.tasks.R as TaskResources
import com.lifeos.feature.tasks.buildTaskList
import com.lifeos.feature.tasks.topicOptions
import com.lifeos.feature.tasks.ui.TaskFormScreen
import com.lifeos.feature.tasks.ui.TaskListScreen
import java.util.UUID
import kotlinx.coroutines.delay

@Composable
internal fun TasksHome(model: TasksModel, returnToSecurity: Boolean, vault: VaultSession, security: @Composable () -> Unit) {
    val state by model.ui.collectAsState()
    DayNoticeAccess(model, state)
    val pages = rememberSaveableStateHolder()
    var tab by rememberSaveable { mutableStateOf(if (returnToSecurity) Page.SECURITY else Page.HOME) }
    var showSms by rememberSaveable { mutableStateOf(false) }
    var trash by remember { mutableStateOf(false) }
    if (trash) JournalDialog(state, model) { trash = false }
    var board by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    fun addTask() {
        filter = 0
        query = ""
        model.edit(null)
    }
    val draft = state.editor
    val tasks = state.tasks
    val editing = draft != null || state.topicDraft != null || state.habitDraft != null
    val requestedDay by model.requestedDay.collectAsState()
    val requestedTopic by model.requestedTopic.collectAsState()
    val reminders by model.showReminders.collectAsState()
    if (reminders && tab != Page.VAULT && !editing && !showSms) {
        PersonalReminders(state, model) { model.showReminders.value = false }
    }
    LaunchedEffect(state.topicDraft) {
        if (state.topicDraft != null) tab = Page.TOPICS
    }
    LaunchedEffect(state.habitDraft) {
        if (state.habitDraft != null) tab = Page.HABITS
    }
    LaunchedEffect(requestedTopic) {
        if (requestedTopic != null) tab = Page.TOPICS
    }
    LaunchedEffect(requestedDay, editing, showSms) {
        if (requestedDay != null && !editing && !showSms && tab != Page.VAULT) tab = Page.CALENDAR
    }
    fun navigate(page: Page) {
        if (tab == Page.VAULT) vault.close()
        if (page == Page.TASKS || page == Page.BOARD) {
            board = page == Page.BOARD
            query = ""
            filter = 0
        }
        if (page == Page.JOURNAL) trash = true
        else tab = if (page == Page.BOARD) Page.TASKS else page
    }
    BackHandler(showSms || editing || tab != Page.HOME) {
        when {
            showSms -> showSms = false
            draft != null -> model.change(null)
            state.habitDraft != null -> model.editHabit(null)
            state.topicDraft != null -> model.flushTopic(close = true)
            else -> navigate(Page.HOME)
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (!editing && !showSms && tasks != null && tab != Page.VAULT) {
                WorkspaceNavigation(tab, ::navigate)
            }
        },
        floatingActionButton = {
            if (!showSms && !board && tab == Page.TASKS && !editing && !tasks.isNullOrEmpty()) {
                ExtendedFloatingActionButton(onClick = ::addTask,
                    containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                    Text("＋  " + stringResource(R.string.add_task), fontWeight = FontWeight.Bold)
                }
            }
        },
    ) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (showSms) {
                SmsPreview { showSms = false }
                return@Column
            }
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.failed) {
                Text(stringResource(R.string.db_error), color = MaterialTheme.colorScheme.error)
                if (tasks == null) TextButton(onClick = model::reload) { Text(stringResource(R.string.retry)) }
            }
            if (draft != null) {
                EditTask(draft, state, model)
            } else if (tasks != null) {
                val today by produceState(CalendarDateEngine.today(System.currentTimeMillis())) {
                    while (true) {
                        delay(30_000)
                        value = CalendarDateEngine.today(System.currentTimeMillis())
                    }
                }
                if (tab == Page.HOME) {
                    pages.SaveableStateProvider("home") {
                        DashboardHome(today, state, model, ::navigate)
                    }
                    return@Column
                }
                if (tab == Page.VAULT) {
                    VaultHome(vault) { navigate(Page.HOME) }
                    return@Column
                }
                if (tab == Page.SECURITY && !editing) {
                    TextButton(onClick = { navigate(Page.HOME) }) { Text("بازگشت به خانه") }
                    security()
                    return@Column
                }
                if (tab == Page.CALENDAR) {
                    pages.SaveableStateProvider("calendar") { CalendarHome(today, tasks, state, model) }
                    return@Column
                }
                if (tab == Page.TOPICS) {
                    pages.SaveableStateProvider("topics") { TopicsHome(state, today, model) { navigate(Page.VAULT) } }
                    return@Column
                }
                if (tab == Page.HABITS) {
                    pages.SaveableStateProvider("habits") { HabitsHome(state, today, model) }
                    return@Column
                }
                ChoiceRow {
                    TextButton(onClick = { board = !board }) {
                        Text(stringResource(if (board) R.string.list_view else R.string.kanban))
                    }
                    TextButton(onClick = { showSms = true }) { Text(stringResource(R.string.sms_title)) }
                    TextButton(onClick = { trash = true }) { Text(stringResource(R.string.trash)) }
                }
                if (board) {
                    pages.SaveableStateProvider("board") { Kanban(tasks, null, state.busy, model) }
                    return@Column
                }
                val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500 ||
                    WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
                if (!compact && tasks.isNotEmpty()) {
                    val counted = remember(tasks) { tasks.filterNot { it.status == TaskStatus.CANCELLED } }
                    ProgressSummary(counted, JalaliDate.fromGregorian(today).persian())
                }
                if (tasks.isEmpty()) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)) {
                        Text(stringResource(R.string.first_task), style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.first_task_tip), textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = ::addTask) { Text("＋  " + stringResource(R.string.add_task)) }
                    }
                } else {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TaskView.entries.forEach { view ->
                            FilterChip(selected = view.ordinal == filter, onClick = { filter = view.ordinal },
                                label = { Text(stringResource(view.labelId())) }, shape = RoundedCornerShape(24.dp))
                        }
                    }
                    val rows = remember(tasks, filter, query, today) {
                        buildTaskList(tasks, TaskFilter(query = query, view = TaskView.entries[filter]), today)
                    }
                    TaskListScreen(rows, query, { query = it }, { model.edit(it.task) },
                        modifier = Modifier.weight(1f), onToggle = { model.toggle(it.task) })
                }
            }
        }
    }
}

@Composable
private fun ProgressSummary(tasks: List<Task>, date: String) {
    val done = tasks.count { it.isCompleted }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).tide().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.today_date, date), color = Color(0xFFB8F2D8))
        Text(stringResource(R.string.progress_count, PersianDigits.toPersian(done.toString()),
            PersianDigits.toPersian(tasks.size.toString())), color = Color.White,
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { done.toFloat() / tasks.size.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth(), color = Color(0xFFAEF3DC), trackColor = Color.White.copy(alpha = .2f))
    }
}

@Composable
private fun EditTask(draft: Editor, state: WorkState, model: TasksModel) {
    var confirm by rememberSaveable(draft.id.value) { mutableStateOf(false) }
    val original = draft.original
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(if (original == null) R.string.add_task else R.string.edit_task),
            Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (original != null) TextButton(onClick = { confirm = true }) {
            Text(stringResource(R.string.remove_task), color = MaterialTheme.colorScheme.error)
        }
        TextButton(onClick = { model.change(null) }) { Text(stringResource(R.string.cancel)) }
    }
    if (original != null && confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        text = { Text(stringResource(R.string.delete_confirm, original.title)) },
        confirmButton = { TextButton(onClick = { confirm = false; model.remove(original) }) {
            Text(stringResource(R.string.remove_task), color = MaterialTheme.colorScheme.error)
        } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } },
    )
    TaskFormScreen(
        categories = state.tasks.orEmpty().mapNotNull { it.customCategory }.distinct().sorted(),
        input = draft.input, errors = draft.errors, dueDateText = draft.dateText, dueDateInvalid = draft.dateInvalid,
        onDueDateTextChange = { model.change(draft.copy(dateText = it, dateInvalid = false)) },
        topicOptions = topicOptions(state.topics, draft.input.topicId), debtOptions = emptyList(),
        onInputChange = { model.change(draft.copy(input = it, errors = emptyMap())) },
        newSubtaskId = { SubtaskId(UUID.randomUUID().toString()) },
        onSave = model::save, onCancel = { model.change(null) },
        statusPicker = {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TaskStatus.entries.forEach { status ->
                    val label = when (status) {
                        TaskStatus.TODO -> TaskResources.string.tasks_status_todo
                        TaskStatus.IN_PROGRESS -> TaskResources.string.tasks_status_in_progress
                        TaskStatus.COMPLETED -> TaskResources.string.tasks_status_completed
                        TaskStatus.CANCELLED -> TaskResources.string.tasks_status_cancelled
                    }
                    FilterChip(draft.status == status, { model.change(draft.copy(status = status)) },
                        { Text(stringResource(label)) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(draft.input.isMajorMission, {
                    model.change(draft.copy(input = draft.input.copy(isMajorMission = it)))
                })
                Text(stringResource(R.string.major_task))
            }
        },
    )
}

private fun TaskView.labelId() = when (this) {
    TaskView.ALL -> R.string.all_tasks
    TaskView.OPEN -> R.string.open_tasks
    TaskView.TODAY -> R.string.today
    TaskView.LATE -> R.string.late_tasks
    TaskView.WEEK -> R.string.next_week
    TaskView.MAJOR -> R.string.major_task
    TaskView.ACTIVE -> TaskResources.string.tasks_status_in_progress
    TaskView.DONE -> R.string.done_tasks
    TaskView.CANCELLED -> TaskResources.string.tasks_status_cancelled
    TaskView.UNDATED -> R.string.undated
}
