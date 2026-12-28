package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lifeos.app.reminder.CalendarState
import com.lifeos.core.domain.planner.CalendarEvent
import com.lifeos.core.domain.planner.Frequency
import com.lifeos.core.domain.planner.clockLabel
import com.lifeos.feature.tasks.timeline

internal val CalendarRed: Color @Composable get() = MaterialTheme.colorScheme.error
internal val CalendarRule: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
internal val CalendarBlue: Color @Composable get() = MaterialTheme.colorScheme.secondary
internal val CalendarPurple: Color @Composable get() = MaterialTheme.colorScheme.tertiary
internal val CalendarGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
internal val HourHeight = 72.dp

internal fun Frequency.label() = when (this) {
    Frequency.ONCE -> R.string.event_once
    Frequency.DAILY -> R.string.event_daily
    Frequency.WEEKLY -> R.string.weekly
    Frequency.MONTHLY -> R.string.monthly
    Frequency.YEARLY -> R.string.event_yearly
}

@Composable
internal fun CalendarAlerts(calendar: CalendarState, retry: () -> Unit) {
    if (calendar.failed) {
        Text(stringResource(R.string.event_sync_error), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = retry) { Text(stringResource(R.string.retry)) }
    } else if (!calendar.loaded) LinearProgressIndicator(Modifier.fillMaxWidth())
    else if (!calendar.notifications && calendar.events.any { it.leads.isNotEmpty() }) {
        NotificationAccess(calendar, retry)
    }
}

@Composable
internal fun DayTimeline(
    schedule: List<CalendarEvent>, now: Int?, add: (Int) -> Unit, edit: (CalendarEvent) -> Unit,
) {
    val slots = remember(schedule) { timeline(schedule, minimumDisplayMinutes = 20) }
    val gutter = 54.dp
    BoxWithConstraints(Modifier.fillMaxWidth().height(HourHeight * 24 + 28.dp)) {
        val available = maxWidth - gutter
        repeat(24) { hour ->
            val label = clockLabel(hour * 60)
            Row(Modifier.offset(y = HourHeight * hour).fillMaxWidth().height(HourHeight)
                .clickable(onClickLabel = stringResource(R.string.event_add)) { add(hour) }
                .semantics { contentDescription = label }) {
                Text(label, Modifier.width(gutter), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Column(Modifier.weight(1f).padding(top = 10.dp)) {
                    HorizontalDivider(color = CalendarRule)
                    Spacer(Modifier.height(HourHeight / 2 - 1.dp))
                    HorizontalDivider(color = CalendarRule.copy(alpha = .45f))
                }
            }
        }
        Text(clockLabel(1440), Modifier.offset(y = HourHeight * 24), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        for (slot in slots) {
            val event = slot.event
            val unit = available / slot.widthInColumns
            val top = HourHeight * (event.start / 60f)
            val height = (HourHeight * ((event.end - event.start) / 60f) - 2.dp).coerceAtLeast(22.dp)
            val accent = if (event.frequency == Frequency.ONCE) CalendarBlue else CalendarPurple
            val time = stringResource(R.string.event_period, clockLabel(event.start), clockLabel(event.end))
            Surface(onClick = { edit(event) }, color = accent.copy(alpha = .13f), shape = RoundedCornerShape(6.dp),
                modifier = Modifier.offset(x = gutter + unit * slot.column, y = top + 10.dp)
                    .width((unit - 2.dp).coerceAtLeast(1.dp)).height(height)
                    .semantics { contentDescription = event.title + "، " + time }) {
                Row {
                    Spacer(Modifier.width(3.dp).fillMaxHeight().background(accent))
                    Column(Modifier.weight(1f).padding(horizontal = 5.dp)) {
                        Text(event.title, color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (height >= 44.dp) Text(time, fontSize = 11.sp, color = accent, maxLines = 1)
                        if (height >= 68.dp && event.notes.isNotBlank()) Text(event.notes, maxLines = 2,
                            overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                    }
                }
            }
        }
        if (now != null) Row(Modifier.offset(y = HourHeight * (now / 60f)).fillMaxWidth().height(20.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(clockLabel(now), Modifier.width(gutter - 5.dp).background(MaterialTheme.colorScheme.surface), color = CalendarRed,
                fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.size(9.dp).background(CalendarRed, CircleShape))
            HorizontalDivider(color = CalendarRed, thickness = 1.5.dp)
        }
    }
}

@Composable
internal fun EventCard(event: CalendarEvent, edit: () -> Unit) {
    val accent = if (event.frequency == Frequency.ONCE) CalendarBlue else CalendarPurple
    Row(Modifier.fillMaxWidth().clickable(onClick = edit).height(IntrinsicSize.Min).padding(vertical = 8.dp)) {
        Column(Modifier.width(58.dp)) {
            Text(clockLabel(event.start), fontWeight = FontWeight.SemiBold)
            Text(clockLabel(event.end), style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(4.dp).fillMaxHeight().background(accent, RoundedCornerShape(4.dp)))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(event.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (event.notes.isNotBlank()) Text(event.notes, maxLines = 2,
                overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
            val meta = listOfNotNull(
                if (event.frequency != Frequency.ONCE) stringResource(event.frequency.label()) else null,
                if (event.leads.isNotEmpty()) stringResource(R.string.event_alert_count, event.leads.size.fa()) else null,
            )
            if (meta.isNotEmpty()) Text(meta.joinToString("  •  "), color = accent, style = MaterialTheme.typography.labelMedium)
        }
    }
}
