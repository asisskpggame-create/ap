package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.*
import com.lifeos.feature.dashboard.*
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

internal enum class Panel(val title: String) {
    SCHEDULE("برنامهٔ پیش رو"), WORK("اولویت‌ها"), HABITS("عادت‌های امروز"), NOTES("هدف‌ها و نوشته‌ها")
}

@Composable
internal fun DashboardHome(today: LocalDate, state: WorkState, model: TasksModel, navigate: (Page) -> Unit) {
    val calendar by model.calendar.ui.collectAsState()
    val minute by produceState(tehranMinute()) {
        while (true) { delay(15_000); value = tehranMinute() }
    }
    val tasks = state.tasks.orEmpty()
    val overview by produceState<DayOverview?>(null, today, tasks, state.habits, state.history, state.topics, calendar.events) {
        value = withContext(Dispatchers.Default) {
            dayOverview(today, tasks, state.habits, state.history, state.topics, calendar.events)
        }
    }
    val prefs = rememberPreferences()
    var panels by remember { mutableStateOf(readPanels(prefs.getString("panels", null))) }
    var customize by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf(false) }
    val day = overview
    if (day == null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }
    fun openDay(date: LocalDate) {
        model.requestedDay.value = Dates.fromGregorian(minOf(date, plannerEnd)).ascii()
        navigate(Page.CALENDAR)
    }
    fun appointment(item: Appointment) {
        openDay(item.day)
        model.eventEditor.open(item.event, item.day)
    }
    fun openTopic(topic: Topic) {
        model.requestedTopic.value = topic.id.value
        navigate(Page.TOPICS)
    }
    fun newNote() = model.changeTopic(Topic(TopicId(UUID.randomUUID().toString()), "…", today))
    fun newEvent() {
        openDay(today)
        if (calendar.loaded && today <= plannerEnd) model.eventEditor.create(today, minOf(23, minute / 60 + 1))
    }
    val look = LocalLook.current
    if (customize) PanelDialog(panels, { customize = false }) {
        panels = it
        prefs.edit().putString("panels", it.joinToString(",") { panel -> panel.name }).apply()
        customize = false
    }
    if (search) {
        DashboardSearch(state, calendar.events, today, model, ::openTopic, ::appointment) { search = false }
        return
    }
    val focus = day.focus(today, minute, state.history)
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 26.dp)) {
        item("header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("امروز", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = { look.select(if (look.dark) Appearance.LIGHT else Appearance.DARK) },
                    modifier = Modifier.semantics { contentDescription = if (look.dark) "تم روشن" else "تم تاریک" }) {
                    Mark(if (look.dark) Glyph.SUN else Glyph.MOON)
                }
                IconButton(onClick = { search = true }, modifier = Modifier.semantics { contentDescription = "جست‌وجو" }) {
                    Mark(Glyph.SEARCH)
                }
                IconButton(onClick = { customize = true }, modifier = Modifier.semantics { contentDescription = "چیدمان خانه" }) {
                    Mark(Glyph.OPTIONS)
                }
                IconButton(onClick = { navigate(Page.SECURITY) }, modifier = Modifier.semantics { contentDescription = "امنیت و پشتیبان" }) {
                    Mark(Glyph.LOCK)
                }
            }
        }
        item("finance") { FinanceEntry(today) }
        item("today") {
            DayHeader(today, day, focus, minute, ::openDay) {
                when (focus) {
                    is Focus.Meeting -> appointment(focus.appointment)
                    is Focus.Work -> model.edit(focus.task)
                    is Focus.Routine -> navigate(Page.HABITS)
                    is Focus.Deadline -> openTopic(focus.goal.topic)
                    null -> if (day.total == 0) model.edit(null, Dates.fromGregorian(today)) else openDay(today)
                }
            }
        }
        item("quick") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Quick(Glyph.TASK, "کار جدید", MaterialTheme.colorScheme.primary) { model.edit(null, Dates.fromGregorian(today)) }
                Quick(Glyph.DATE, "رویداد", MaterialTheme.colorScheme.error, ::newEvent)
                Quick(Glyph.NOTE, "یادداشت", MaterialTheme.colorScheme.tertiary, ::newNote)
                Quick(Glyph.HABIT, "عادت", MaterialTheme.colorScheme.secondary) {
                    model.editHabit(Habit(HabitId(UUID.randomUUID().toString()), "عادت جدید", today))
                }
            }
        }
        item("reminders") {
            val first = calendar.personal.firstOrNull()
            val detail = when {
                calendar.reminderError -> "یادآورها خوانده نشدند"
                first == null -> "یادآور برای کار، عادت یا تاپیک"
                else -> first.title + " • " + tehranTime(first.snoozedUntilEpochMillis ?: first.triggerAtEpochMillis)
            }
            GlassCard() {
                DashboardLink(Glyph.DATE, "یادآورهای شخصی", detail) { model.showReminders.value = true }
            }
        }
        panels.forEach { panel ->
            item(panel.name) {
                DashboardPanel(panel, day, today, minute, state, model, calendar, navigate,
                    ::appointment, ::openTopic, ::newEvent, ::newNote)
            }
        }
        item("tools") {
            Text("دسترسی سریع", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            GlassCard() {
                Column {
                    DashboardLink(Glyph.BOARD, "برد کانبان", "جابه‌جایی و مرتب‌سازی کارها") { navigate(Page.BOARD) }
                    DashboardLink(Glyph.NOTE, "پیش‌نویس‌ها و سطل زباله", "بازبینی و بازیابی") { navigate(Page.JOURNAL) }
                    DashboardLink(Glyph.LOCK, "گاوصندوق", "یادداشت‌های خصوصی با رمز یا اثر انگشت") { navigate(Page.VAULT) }
                    DashboardLink(Glyph.OPTIONS, "امنیت و پشتیبان", "رمز ورود، اثر انگشت و فایل پشتیبان") { navigate(Page.SECURITY) }
                }
            }
        }
    }
}

@Composable
private fun rememberPreferences(): android.content.SharedPreferences {
    val app = LocalContext.current.applicationContext
    return remember(app) { app.getSharedPreferences("home_layout", android.content.Context.MODE_PRIVATE) }
}

@Composable
private fun RowScope.Quick(icon: Glyph, label: String, tint: Color, action: () -> Unit) {
    Surface(onClick = action, modifier = Modifier.weight(1f).glass(20), color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(36.dp).background(tint.copy(alpha = .09f), CircleShape), contentAlignment = Alignment.Center) {
                Mark(icon, tint, 20)
            }
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DayHeader(today: LocalDate, day: DayOverview, focus: Focus?, minute: Int,
    openDay: (LocalDate) -> Unit, openFocus: () -> Unit) {
    val date = Dates.fromGregorian(today)
    val official = IranCalendar.lookup(date)
    val names = stringArrayResource(R.array.weekdays)
    val month = stringArrayResource(R.array.months)[date.month - 1]
    val mint = Color(0xFFACF6CE)
    val percent = if (day.total == 0) null else day.completed * 100 / day.total
    val animated = animateFloatAsState((percent ?: 0) / 100f, tween(550), label = "daily progress")
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).tide()
        .glass(30, tinted = true).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth().clickable { openDay(today) }, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(names[today.weekIndex()] + "، " + date.day.fa() + " " + month + " " + date.year.fa(),
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(if (percent == null) "امروز را برنامه‌ریزی کن" else
                    day.completed.fa() + " از " + day.total.fa() + " کار و عادت انجام شد", color = mint, fontSize = 13.sp)
                official?.occasions?.firstOrNull()?.let {
                    Text(it, color = Color.White.copy(alpha = .8f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
            LiquidOrb(80) {
                CircularProgressIndicator(progress = { animated.value }, modifier = Modifier.fillMaxSize().padding(6.dp),
                    color = mint, trackColor = Color.White.copy(alpha = .15f), strokeWidth = 5.dp, strokeCap = StrokeCap.Round)
                Box(Modifier.size(53.dp).background(Color(0xB00B3346), CircleShape), contentAlignment = Alignment.Center) {
                    if (percent == null) Mark(Glyph.DATE, Color.White)
                    else Text(percent.fa() + "٪", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            day.week.forEach { mark ->
                val active = mark.date == today
                val holiday = mark.date.weekIndex() == 6 || IranCalendar.lookup(Dates.fromGregorian(mark.date))?.holiday == true
                val ink = if (active) Color(0xFF093F3F) else if (holiday) Color(0xFFFFC4AA) else Color.White
                Column(Modifier.weight(1f).background(if (active) mint else Color.Transparent, RoundedCornerShape(14.dp))
                    .clickable { openDay(mark.date) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(names[mark.date.weekIndex()].take(1), color = ink.copy(alpha = .8f), fontSize = 11.sp)
                    Text(Dates.fromGregorian(mark.date).day.fa(), color = ink, fontWeight = FontWeight.Bold)
                    Box(Modifier.size(4.dp).background(if (mark.count > 0) ink else Color.Transparent, CircleShape))
                }
            }
        }
        val (hint, title) = when (focus) {
            is Focus.Meeting -> with(focus.appointment.event) {
                (if (start <= minute) "در حال برگزاری" else "رویداد بعدی  •  " + clockLabel(start)) to title
            }
            is Focus.Work -> (if ((focus.task.dueDate ?: today) < today) "کار عقب‌افتاده" else "پیشنهاد برای تمرکز") to focus.task.title
            is Focus.Routine -> "عادت باقی‌مانده" to focus.habit.title
            is Focus.Deadline -> "موعد هدف" to focus.goal.topic.title
            null -> if (day.total == 0) "شروع روز" to "اولین کار امروز را اضافه کن"
                else "برنامهٔ امروز" to "مرور روز در تقویم"
        }
        Row(Modifier.fillMaxWidth().glass(19, tinted = true)
            .clickable(onClick = openFocus).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(hint, color = mint, style = MaterialTheme.typography.labelMedium)
                Text(title, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            }
            Text("←", color = Color.White, fontSize = 20.sp)
        }
    }
}
