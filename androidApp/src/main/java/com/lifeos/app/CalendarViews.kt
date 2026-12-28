package com.lifeos.app

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.feature.tasks.CalendarView
import com.lifeos.feature.tasks.IranPlanner
import com.lifeos.feature.tasks.gregorianGrid
import kotlinx.datetime.LocalDate

internal data class DayMarks(val tasks: Int, val events: Int, val goals: Int)

@Composable
internal fun CalendarNavigation(
    view: CalendarView, date: JalaliDate, gregorian: Boolean, up: () -> Unit, jump: () -> Unit,
    search: () -> Unit, add: () -> Unit,
) {
    val civil = requireNotNull(date.toGregorian())
    val year = if (gregorian) civil.year else date.year
    val number = if (gregorian) civil.day else date.day
    val month = if (gregorian) gregorianMonths[civil.month.ordinal] else stringArrayResource(R.array.months)[date.month - 1]
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (view != CalendarView.YEAR) TextButton(onClick = up, contentPadding = PaddingValues(horizontal = 5.dp)) {
            Text("›  " + if (view == CalendarView.MONTH) year.fa() else month, color = CalendarRed, fontSize = 17.sp)
        }
        val heading = when (view) {
            CalendarView.YEAR -> year.fa()
            CalendarView.MONTH -> month
            else -> number.fa() + " " + month + " " + year.fa()
        }
        Text(heading, Modifier.weight(1f).clickable(onClickLabel = stringResource(R.string.select_month), onClick = jump)
            .padding(vertical = 8.dp), fontWeight = FontWeight.Bold,
            fontSize = if (view == CalendarView.MONTH || view == CalendarView.YEAR) 26.sp else 16.sp,
            maxLines = 1, textAlign = TextAlign.Center)
        val searchLabel = stringResource(R.string.calendar_search)
        IconButton(onClick = search, modifier = Modifier.semantics { contentDescription = searchLabel }) {
            val ink = CalendarRed
            Canvas(Modifier.size(22.dp)) {
                drawCircle(ink, size.width * .32f, Offset(size.width * .4f, size.height * .4f),
                    style = Stroke(width = 2.dp.toPx()))
                drawLine(ink, Offset(size.width * .64f, size.height * .64f),
                    Offset(size.width * .93f, size.height * .93f), 2.dp.toPx(), StrokeCap.Round)
            }
        }
        val addLabel = stringResource(R.string.calendar_add)
        IconButton(onClick = add, modifier = Modifier.semantics { contentDescription = addLabel }) {
            Text("＋", color = CalendarRed, fontSize = 25.sp)
        }
    }
}

@Composable
internal fun CalendarFooter(
    view: CalendarView, select: (CalendarView) -> Unit, today: () -> Unit,
    previous: Boolean, next: Boolean, move: (Int) -> Unit,
) {
    HorizontalDivider(color = CalendarRule)
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = today, contentPadding = PaddingValues(2.dp)) {
            Text(stringResource(R.string.today), color = CalendarRed)
        }
        IconButton(onClick = { move(-1) }, enabled = previous) {
            val label = stringResource(R.string.previous)
            Text("›", Modifier.semantics { contentDescription = label }, fontSize = 24.sp)
        }
        Row(Modifier.weight(1f).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp)).padding(3.dp)) {
            val labels = stringArrayResource(R.array.calendar_views)
            CalendarView.entries.forEach { option ->
                val active = view == option
                Surface(onClick = { select(option) }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f),
                    color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent, shadowElevation = if (active) 1.dp else 0.dp) {
                    Text(labels[option.ordinal], Modifier.padding(vertical = 8.dp), maxLines = 1, fontSize = 13.sp,
                        textAlign = TextAlign.Center, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        IconButton(onClick = { move(1) }, enabled = next) {
            val label = stringResource(R.string.next)
            Text("‹", Modifier.semantics { contentDescription = label }, fontSize = 24.sp)
        }
    }
}

@Composable
internal fun CalendarGrid(
    page: IranPlanner, cells: List<Dates.MonthGridCell>, marks: Map<LocalDate, DayMarks>, gregorian: Boolean, pick: (JalaliDate) -> Unit,
) {
    Column {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Dates.WEEKDAY_SHORT_FA.forEachIndexed { i, title ->
                Text(title, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp,
                    color = if (i == 6) CalendarRed else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        cells.chunked(7).forEach { week ->
            HorizontalDivider(color = CalendarRule)
            Row {
                week.forEachIndexed { index, cell ->
                    val day = cell.jalaliDate
                    val slot = Modifier.weight(1f).height(60.dp)
                    if (day == null) Spacer(slot) else {
                        val details = remember(day) { IranCalendar.lookup(day) }
                        val selected = day == page.selected
                        val holiday = index == 6 || details?.holiday == true
                        val mark = marks[cell.gregorianDate]
                        val occasions = details?.occasions?.size ?: 0
                        val label = stringResource(R.string.day_label, day.persian(),
                            ((mark?.tasks ?: 0) + (mark?.events ?: 0) + (mark?.goals ?: 0)).fa()) +
                            (if (index == 6) "، " + stringResource(R.string.friday) else "") +
                            (if (holiday) "، " + stringResource(R.string.holiday) else "") +
                            (if (occasions > 0) "، " + stringResource(R.string.occurrence_count, occasions.fa()) else "") +
                            (if (cell.isToday) "، " + stringResource(R.string.today) else "")
                        Column(slot.clickable { pick(day) }.semantics { contentDescription = label },
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            val bg = when {
                                cell.isToday -> CalendarRed
                                selected -> MaterialTheme.colorScheme.primary
                                else -> Color.Transparent
                            }
                            Box(Modifier.size(32.dp).background(bg, CircleShape), contentAlignment = Alignment.Center) {
                                Text(if (gregorian) cell.gregorianDate!!.day.fa() else day.day.fa(), fontSize = 16.sp,
                                    color = if (cell.isToday) MaterialTheme.colorScheme.onError else if (selected) MaterialTheme.colorScheme.onPrimary else if (holiday) CalendarRed else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (selected || cell.isToday) FontWeight.Bold else FontWeight.Normal)
                            }
                            Text(if (gregorian) day.day.fa() else cell.gregorianDate!!.day.toString(),
                                fontSize = 10.sp, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(Modifier.height(8.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                if (mark != null) {
                                    if (mark.events > 0) Mark(CalendarBlue)
                                    if (mark.tasks > 0) Mark(CalendarGreen)
                                    if (mark.goals > 0) Mark(CalendarPurple)
                                }
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = CalendarRule)
        if (!page.weekly) {
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                Mark(CalendarBlue)
                Text(stringResource(R.string.event_key), Modifier.padding(horizontal = 6.dp), fontSize = 11.sp)
                Mark(CalendarGreen)
                Text(stringResource(R.string.tasks), Modifier.padding(horizontal = 6.dp), fontSize = 11.sp)
                Mark(CalendarPurple)
                Text(stringResource(R.string.goal_key), Modifier.padding(horizontal = 6.dp), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun Mark(color: Color) = Spacer(Modifier.size(5.dp).background(color, CircleShape))

@Composable
internal fun YearOverview(year: Int, today: LocalDate, gregorian: Boolean, pick: (JalaliDate) -> Unit) {
    val months = if (gregorian) gregorianMonths else stringArrayResource(R.array.months)
    val current = remember(today) { Dates.fromGregorian(today) }
    BoxWithConstraints {
        val columns = if (maxWidth < 310.dp) 2 else 3
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(vertical = 12.dp)) {
            items(12 / columns) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(columns) { col ->
                        val month = row * columns + col + 1
                        val cells = remember(year, month, today, gregorian) {
                            if (gregorian) gregorianGrid(year, month, today) else Dates.buildMonthGrid(year, month, current)
                        }
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable {
                            (cells.find { it.isToday } ?: cells.firstOrNull { it.jalaliDate != null })?.jalaliDate?.let(pick)
                        }) {
                            Text(months[month - 1], color = CalendarRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            HorizontalDivider(color = CalendarRule)
                            cells.chunked(7).forEach { week ->
                                Row {
                                    week.forEachIndexed { index, cell ->
                                        val day = cell.jalaliDate
                                        val holiday = index == 6 || day?.let { IranCalendar.lookup(it)?.holiday } == true
                                        Text((if (gregorian) cell.gregorianDate?.day else day?.day)?.fa().orEmpty(), Modifier.weight(1f).background(
                                            if (cell.isToday) CalendarRed else Color.Transparent, CircleShape),
                                            fontSize = 10.sp, lineHeight = 16.sp, textAlign = TextAlign.Center, maxLines = 1,
                                            color = if (cell.isToday) MaterialTheme.colorScheme.onError else if (holiday) CalendarRed else MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
