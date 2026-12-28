package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeos.app.reminder.CalendarState
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.planner.clockLabel
import com.lifeos.feature.dashboard.Appointment
import com.lifeos.feature.dashboard.DayOverview
import com.lifeos.feature.tasks.ui.label
import androidx.compose.ui.res.stringResource
import kotlinx.datetime.LocalDate

internal fun readPanels(value: String?): List<Panel> =
    value?.split(",")?.mapNotNull { name -> Panel.entries.find { it.name == name } }?.distinct() ?: Panel.entries

@Composable
internal fun PanelDialog(panels: List<Panel>, dismiss: () -> Unit, save: (List<Panel>) -> Unit) {
    var selection by remember { mutableStateOf(panels) }
    AlertDialog(onDismissRequest = dismiss, title = { Text("چیدمان خانه") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text("ظاهر برنامه", style = MaterialTheme.typography.titleSmall)
            AppearanceSwitch(Modifier.fillMaxWidth().padding(vertical = 10.dp))
            Text("کارت‌ها را انتخاب کن و با فلش، ترتیب نمایش را تغییر بده.")
            (selection + Panel.entries.filterNot { it in selection }).forEach { panel ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(panel in selection, { selection = if (it) selection + panel else selection - panel })
                    Text(panel.title, Modifier.weight(1f))
                    val index = selection.indexOf(panel)
                    if (index > 0) IconButton(onClick = {
                        selection = selection.toMutableList().apply { add(index - 1, removeAt(index)) }
                    }, modifier = Modifier.semantics { contentDescription = "انتقال به بالا" }) { Text("↑") }
                }
            }
            TextButton(onClick = { selection = Panel.entries }) { Text("چیدمان اولیه") }
        }
    }, confirmButton = { Button(onClick = { save(selection) }) { Text("ذخیره") } },
        dismissButton = { TextButton(onClick = dismiss) { Text("انصراف") } })
}

@Composable
internal fun DashboardLink(icon: Glyph, title: String, detail: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = click).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Mark(icon, MaterialTheme.colorScheme.primary)
        Summary(title, detail)
        Text("←", color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun RowScope.Summary(title: String, detail: String, urgent: Boolean = false) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge)
        if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodySmall,
            color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun DashboardPanel(
    panel: Panel, day: DayOverview, today: LocalDate, minute: Int, state: WorkState,
    model: TasksModel, calendar: CalendarState, navigate: (Page) -> Unit,
    appointment: (Appointment) -> Unit, topic: (Topic) -> Unit, newEvent: () -> Unit, newNote: () -> Unit,
) {
    val destination = when (panel) {
        Panel.WORK -> Page.TASKS
        Panel.HABITS -> Page.HABITS
        Panel.SCHEDULE -> Page.CALENDAR
        Panel.NOTES -> Page.TOPICS
    }
    GlassCard() {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(panel.title, Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { navigate(destination) }) { Text("مشاهده همه  ←") }
            }
            when (panel) {
                Panel.SCHEDULE -> {
                    val next = day.agenda.filter { it.day > today || it.event.end > minute }.take(3)
                    when {
                        calendar.failed -> TextButton(onClick = { model.calendar.refresh() }) { Text("خطای تقویم • تلاش دوباره") }
                        !calendar.loaded -> LinearProgressIndicator(Modifier.fillMaxWidth())
                        next.isEmpty() -> DashboardLink(Glyph.DATE, "هفت روز پیش رو خالی است", "افزودن رویداد", newEvent)
                        else -> next.forEach { item ->
                            val event = item.event
                            val ongoing = item.day == today && event.start <= minute
                            Row(Modifier.fillMaxWidth().clickable { appointment(item) }.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(clockLabel(event.start), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Box(Modifier.size(3.dp, 36.dp).background(if (ongoing) Color(0xFFF07D4F)
                                    else Color(0xFF65B9A2), RoundedCornerShape(2.dp)))
                                val whenText = when {
                                    ongoing -> "در حال برگزاری"
                                    item.day == today -> "امروز"
                                    else -> Dates.fromGregorian(item.day).persian()
                                }
                                Summary(event.title, whenText + " تا " + clockLabel(event.end) +
                                    if (event.leads.isEmpty()) "" else "  •  " + event.leads.size.fa() + " یادآور")
                            }
                        }
                    }
                    if (calendar.events.any { it.leads.isNotEmpty() } && (!calendar.notifications || !calendar.exact)) {
                        NotificationAccess(calendar) { model.calendar.refresh() }
                    }
                }
                Panel.WORK -> {
                    val late = day.tasks?.overdue ?: 0
                    if (late > 0) Text(late.fa() + " کار از موعد گذشته", color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium)
                    if (day.work.isEmpty()) DashboardLink(Glyph.TASK, "کار بازی نداری", "برنامه‌ریزی برای امروز") {
                        model.edit(null, Dates.fromGregorian(today))
                    }
                    day.work.take(4).forEach { task ->
                        Row(Modifier.fillMaxWidth().clickable { model.edit(task) }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(false, { model.toggle(task) }, enabled = !state.busy,
                                modifier = Modifier.semantics { contentDescription = "انجام " + task.title })
                            val due = task.dueDate
                            val label = when (due) {
                                null -> "بدون موعد"
                                today -> "امروز"
                                else -> Dates.fromGregorian(due).persian()
                            }
                            Summary(task.title, label + "  •  " + stringResource(task.priority.label()), due != null && due < today)
                            if (task.subtasks.isNotEmpty()) Text(task.completedSubtaskCount.fa() + "/" + task.subtasks.size.fa())
                        }
                    }
                    day.tasks?.completedToday?.takeIf { it > 0 }?.let {
                        Text(it.fa() + " کار امروز انجام شد", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium)
                    }
                }
                Panel.HABITS -> {
                    day.habits?.let {
                        Text(it.doneToday.fa() + " از " + it.activeCount.fa() + "  •  طولانی‌ترین زنجیرهٔ جاری " +
                            it.bestStreak.fa() + " روز", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium)
                        ProgressBar(it.doneToday, it.activeCount)
                    }
                    if (day.routines.isEmpty()) DashboardLink(Glyph.HABIT, "برای امروز عادتی ثبت نشده", "تنظیم روزهای تکرار") {
                        navigate(Page.HABITS)
                    }
                    day.routines.take(4).forEach { habit ->
                        val checked = today in state.history[habit.id].orEmpty()
                        Row(Modifier.fillMaxWidth().clickable(enabled = !state.busy) { model.checkHabit(habit.id, today) },
                            verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked, { model.checkHabit(habit.id, today) }, enabled = !state.busy,
                                modifier = Modifier.semantics { contentDescription = habit.title })
                            Summary(habit.title, "")
                        }
                    }
                }
                Panel.NOTES -> {
                    if (day.topics.isEmpty()) DashboardLink(Glyph.NOTE, "اولین یادداشت را بنویس", "صفحهٔ خالی یا قالب آماده", newNote)
                    day.topics.take(3).forEach { goal ->
                        val item = goal.topic
                        val due = item.endDate ?: goal.stats.nearestDeadline
                        val detail = listOfNotNull(item.tag, due?.let { "موعد " + Dates.fromGregorian(it).persian() },
                            goal.stats.percent?.let { it.fa() + "٪ انجام شده" }).joinToString("  •  ")
                        DashboardLink(Glyph.NOTE, item.title, detail.ifBlank { "باز کردن نوشته" }) { topic(item) }
                    }
                }
            }
        }
    }
}
