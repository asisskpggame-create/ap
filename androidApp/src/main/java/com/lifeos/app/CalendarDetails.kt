package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.common.calendar.PublishedDay
import com.lifeos.feature.tasks.gregorianPick
import com.lifeos.feature.tasks.firstPlannerDate

@Composable
internal fun PublishedDayDetails(info: PublishedDay, month: String, onBrowse: () -> Unit) {
    val lunar = info.hijri
    val name = stringArrayResource(R.array.hijri_months)[lunar.month - 1]
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surface) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.hijri_date, lunar.day.fa(), name, lunar.year.fa()),
                    Modifier.weight(1f), fontWeight = FontWeight.Bold, color = colors.primary)
                if (info.holiday) Text(stringResource(R.string.holiday), color = colors.error,
                    style = MaterialTheme.typography.labelLarge)
            }
            info.occasions.forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium) }
            TextButton(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.occasions_month, month))
            }
        }
    }
}

@Composable
internal fun MonthOccasionsDialog(date: JalaliDate, onDismiss: () -> Unit, onPick: (JalaliDate) -> Unit) {
    val month = stringArrayResource(R.array.months)[date.month - 1]
    var holidaysOnly by rememberSaveable { mutableStateOf(false) }
    val entries = remember(date.year, date.month, holidaysOnly) {
        (1..Dates.monthLength(date.year, date.month)).mapNotNull { number ->
            val day = date.copy(day = number)
            val info = IranCalendar.lookup(day) ?: return@mapNotNull null
            if (info.occasions.isEmpty() || (holidaysOnly && !info.holiday)) null else day to info
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.occasions_month, month) + " " + date.year.fa()) },
        text = {
            Column {
                FilterChip(holidaysOnly, { holidaysOnly = !holidaysOnly },
                    label = { Text(stringResource(R.string.holiday_only)) })
                LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (entries.isEmpty()) item { Text(stringResource(R.string.no_holidays)) }
                    items(entries, key = { it.first.day }) { (day, info) ->
                        Surface(onClick = { onPick(day) }, shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface) {
                            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                val status = if (info.holiday) "  •  " + stringResource(R.string.holiday) else ""
                                Text(day.day.fa() + " " + month + status, fontWeight = FontWeight.Bold,
                                    color = if (info.holiday) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                Text(info.occasions.joinToString("، "), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Text(stringResource(R.string.official_calendar_source), Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = { TextButton(onDismiss) { Text(stringResource(R.string.close_calendar)) } },
    )
}

internal val gregorianMonths = arrayOf("ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
    "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر")

@Composable
internal fun MonthPicker(date: JalaliDate, gregorian: Boolean, onDismiss: () -> Unit, onPick: (JalaliDate) -> Unit) {
    val civil = requireNotNull(date.toGregorian())
    val months = if (gregorian) gregorianMonths else stringArrayResource(R.array.months)
    var year by rememberSaveable { mutableIntStateOf(if (gregorian) civil.year else date.year) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_month)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton({ year-- }, enabled = year > (if (gregorian) firstPlannerDate.year else Dates.MIN_YEAR)) { Text(stringResource(R.string.previous_year)) }
                    Text(year.fa(), style = MaterialTheme.typography.titleMedium)
                    TextButton({ year++ }, enabled = year < (if (gregorian) com.lifeos.core.domain.planner.plannerEnd.year else IranCalendar.LAST_PLANNER_YEAR)) { Text(stringResource(R.string.next_year)) }
                }
                months.indices.chunked(3).forEach { group ->
                    Row(Modifier.fillMaxWidth()) {
                        group.forEach { index ->
                            val active = if (gregorian) civil.year == year && civil.month.ordinal == index else date.year == year && date.month == index + 1
                            val target = if (gregorian) gregorianPick(year, index + 1, civil.day)?.let { Dates.fromGregorian(it) }
                                else JalaliDate(year, index + 1, Dates.clampDayToMonth(year, index + 1, date.day))
                            Surface(
                                enabled = target != null, onClick = { target?.let(onPick) },
                                modifier = Modifier.weight(1f).padding(2.dp),
                                shape = MaterialTheme.shapes.small,
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            ) {
                                Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                                    Text(months[index], style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
