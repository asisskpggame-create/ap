package com.lifeos.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.atTehran
import com.lifeos.core.domain.planner.clockLabel
import com.lifeos.core.domain.planner.parseClock
import com.lifeos.core.domain.reminder.effectiveTriggerAtEpochMillis
import com.lifeos.feature.tasks.DueDateParse
import com.lifeos.feature.tasks.parseDueDate
import com.lifeos.feature.tasks.searchKey
import java.util.UUID
import kotlinx.coroutines.launch

private data class TargetChoice(val target: ReminderTarget, val label: String, val type: String)

@Composable
internal fun PersonalReminders(state: WorkState, model: TasksModel, close: () -> Unit) {
    val calendar by model.calendar.ui.collectAsState()
    val scope = rememberCoroutineScope()
    var choosing by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf<TargetChoice?>(null) }
    var filter by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(if (tehranMinute() >= 1410) "فردا" else "امروز") }
    var time by remember { mutableStateOf(clockLabel((tehranMinute() + 30) % 1440)) }
    var error by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val choices = remember(state.tasks, state.habits, state.topics) {
        buildList {
            state.tasks.orEmpty().filter { !it.isCompleted && it.status != TaskStatus.CANCELLED }.forEach {
                add(TargetChoice(ReminderTarget.ForTask(it.id), it.title, "کار"))
            }
            state.habits.filterNot { it.isArchived }.forEach {
                add(TargetChoice(ReminderTarget.ForHabit(it.id), it.title, "عادت"))
            }
            state.topics.filterNot { it.isArchived || it.isFolder }.forEach {
                add(TargetChoice(ReminderTarget.ForTopic(it.id), it.title, "تاپیک"))
            }
        }
    }
    LaunchedEffect(Unit) {
        model.reminderHabit?.let { id ->
            target = choices.find { it.target == ReminderTarget.ForHabit(id) }
            choosing = target != null
            model.reminderHabit = null
        }
    }
    fun save(item: Reminder, snooze: Boolean = false) {
        if (saving) return
        saving = true
        scope.launch {
            if (model.calendar.updateReminder(item, snooze)) {
                target = null
                choosing = false
                error = ""
            } else error = "ذخیره انجام نشد."
            saving = false
        }
    }
    val selected = target
    AlertDialog(onDismissRequest = { if (!saving) close() }, title = { Text("یادآورهای شخصی") }, text = {
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!calendar.notifications || !calendar.exact) item { NotificationAccess(calendar) { model.calendar.refresh() } }
            if (saving) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (error.isNotEmpty()) item { Text(error, color = MaterialTheme.colorScheme.error) }
            when {
                selected != null -> item {
                    Text(selected.label)
                    OutlinedTextField(date, { date = it.take(16) }, label = { Text("تاریخ شمسی، امروز یا فردا") }, singleLine = true)
                    OutlinedTextField(time, { time = it.take(5) }, label = { Text("ساعت تهران، مانند ۱۴:۳۰") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text), singleLine = true)
                }
                choosing -> {
                    item { OutlinedTextField(filter, { filter = it }, label = { Text("انتخاب کار، عادت یا تاپیک") }, singleLine = true) }
                    items(choices.filter { filter.searchKey() in it.label.searchKey() }) { row ->
                        Text(row.type + "  •  " + row.label, Modifier.fillMaxWidth().clickable { target = row }.padding(vertical = 10.dp))
                    }
                }
                else -> {
                    if (calendar.reminderError) item { TextButton(onClick = { model.calendar.refresh() }) { Text("بارگذاری مجدد") } }
                    else if (calendar.personal.isEmpty()) item {
                        Text(if (choices.isEmpty()) "ابتدا یک کار، عادت یا تاپیک بساز." else "برای یکی از کارها، عادت‌ها یا تاپیک‌ها یادآور بساز.")
                    }
                    items(calendar.personal, key = { it.id.value }) { row ->
                        val at = requireNotNull(row.effectiveTriggerAtEpochMillis())
                        Text(row.title, style = MaterialTheme.typography.titleMedium)
                        Text(tehranTime(at), color = if (at <= System.currentTimeMillis()) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary)
                        Row {
                            TextButton(onClick = { save(row, true) }, enabled = !saving) { Text(row.snoozeMinutes.fa() + " دقیقه بعد") }
                            TextButton(onClick = { save(row.copy(completedAtEpochMillis = System.currentTimeMillis(),
                                snoozedUntilEpochMillis = null)) }, enabled = !saving) { Text("پایان") }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }, confirmButton = {
        if (!choosing) Button(onClick = { choosing = true }, enabled = choices.isNotEmpty() && !saving) { Text("افزودن") }
        else if (selected != null) Button(enabled = !saving, onClick = {
            val now = System.currentTimeMillis()
            val day = (parseDueDate(date, Dates.DEFAULT_ZONE, now) as? DueDateParse.Valid)?.date
            val minute = parseClock(time)
            if (day == null || minute == null || minute >= 1440 || day.atTehran(minute) <= now) {
                error = "تاریخ و ساعت آینده را وارد کن."
            } else save(Reminder(ReminderId(UUID.randomUUID().toString()), selected.target, selected.label,
                day.atTehran(minute), snoozeMinutes = 10))
        }) { Text("ذخیره") }
    }, dismissButton = {
        TextButton(enabled = !saving, onClick = {
            if (choosing) { target = null; choosing = false; error = "" } else close()
        }) { Text(if (choosing) "بازگشت" else "بستن") }
    })
}
