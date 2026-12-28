@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.lifeos.app.reminder.CalendarState
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.planner.Frequency
import com.lifeos.feature.tasks.EventError
import com.lifeos.feature.tasks.EventForm

@Composable
internal fun EventDialogs(editor: EventEditor, state: CalendarState, refresh: () -> Unit) {
    val series = editor.series
    if (series != null) {
        AlertDialog(onDismissRequest = { editor.change(null) },
            title = { Text(series.first.title, maxLines = 2) },
            text = { Text(stringResource(R.string.event_scope, Dates.fromGregorian(series.second).persian())) },
            confirmButton = { TextButton(onClick = { editor.choose(true) }) { Text(stringResource(R.string.event_single)) } },
            dismissButton = { TextButton(onClick = { editor.choose(false) }) { Text(stringResource(R.string.event_series)) } })
    }
    val form = editor.draft ?: return
    var deleting by remember { mutableStateOf(false) }
    val heading = when {
        form.original == null -> R.string.event_new
        form.occurrence != null -> R.string.event_single
        form.original?.frequency != Frequency.ONCE -> R.string.event_series
        else -> R.string.event_edit
    }
    Dialog(onDismissRequest = { editor.change(null) }, properties = DialogProperties(
        usePlatformDefaultWidth = false, dismissOnClickOutside = false, securePolicy = SecureFlagPolicy.SecureOn)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(heading), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { editor.change(null) }, enabled = !editor.busy) { Text(stringResource(R.string.cancel)) }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(form.title, R.string.event_title) { editor.change(form.copy(title = it)) }
                    Field(form.day, R.string.event_day, numericText = true) { editor.change(form.copy(day = it)) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Field(form.start, R.string.event_start, Modifier.weight(1f), numericText = true) {
                            editor.change(form.copy(start = it))
                        }
                        Field(form.end, R.string.event_end, Modifier.weight(1f), numericText = true) {
                            editor.change(form.copy(end = it))
                        }
                    }
                    Text(stringResource(R.string.event_zone), style = MaterialTheme.typography.bodySmall)
                    Field(form.notes, R.string.event_notes, multiline = true) { editor.change(form.copy(notes = it)) }
                    HorizontalDivider()
                    if (form.occurrence == null) RepeatFields(form, editor::change)
                    else Text(stringResource(R.string.event_detach))
                    HorizontalDivider()
                    AlertFields(form, editor::change)
                    if (form.leads.isNotEmpty() || form.customLead.isNotBlank()) NotificationAccess(state, refresh)
                    Spacer(Modifier.height(12.dp))
                }
                editor.error?.let { Text(stringResource(it.message()), color = MaterialTheme.colorScheme.error) }
                if (editor.failed) Text(stringResource(R.string.db_error), color = MaterialTheme.colorScheme.error)
                if (editor.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (form.original != null) TextButton(onClick = { deleting = true }, enabled = !editor.busy) {
                        Text(stringResource(R.string.event_delete), color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { editor.submit() }, enabled = !editor.busy) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
    val clash = editor.conflict
    if (deleting || clash != null) {
        fun dismiss() { deleting = false; editor.change(form) }
        val message = when {
            clash != null -> stringResource(R.string.event_conflict, Dates.fromGregorian(clash).persian())
            form.occurrence != null -> stringResource(R.string.event_delete_single)
            form.original?.frequency != Frequency.ONCE -> stringResource(R.string.event_delete_series)
            else -> stringResource(R.string.event_delete_confirm)
        }
        AlertDialog(onDismissRequest = ::dismiss, text = { Text(message) },
            confirmButton = {
                TextButton(onClick = {
                    editor.submit(delete = deleting, acceptConflict = clash != null)
                    deleting = false
                }) { Text(stringResource(if (deleting) R.string.event_delete else R.string.save)) }
            },
            dismissButton = { TextButton(onClick = ::dismiss) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
private fun Field(
    value: String, label: Int, modifier: Modifier = Modifier, numericText: Boolean = false,
    number: Boolean = false, multiline: Boolean = false, update: (String) -> Unit,
) {
    OutlinedTextField(value, update, modifier.fillMaxWidth(), label = { Text(stringResource(label)) },
        singleLine = !multiline, minLines = if (multiline) 2 else 1, maxLines = if (multiline) 5 else 1,
        textStyle = LocalTextStyle.current.copy(textDirection = if (numericText || number) TextDirection.Ltr else TextDirection.Content),
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text))
}

@Composable
private fun RepeatFields(form: EventForm, update: (EventForm) -> Unit) {
    Text(stringResource(R.string.event_repeat), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Frequency.entries.forEach { choice ->
            FilterChip(form.frequency == choice, { update(form.copy(frequency = choice)) },
                label = { Text(stringResource(choice.label())) })
        }
    }
    val unit = when (form.frequency) {
        Frequency.ONCE -> return
        Frequency.DAILY -> R.string.event_days
        Frequency.WEEKLY -> R.string.event_weeks
        Frequency.MONTHLY -> R.string.event_months
        Frequency.YEARLY -> R.string.event_years
    }
    Field(form.interval, unit, number = true) { update(form.copy(interval = it)) }
    if (form.frequency == Frequency.WEEKLY) {
        val names = stringArrayResource(R.array.weekdays)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            names.forEachIndexed { index, name ->
                FilterChip(index in form.weekdays, { update(form.copy(weekdays = form.weekdays.toggle(index))) },
                    label = { Text(name) })
            }
        }
    }
    Field(form.until, R.string.event_until, numericText = true) { update(form.copy(until = it)) }
    Text(stringResource(R.string.event_limit), style = MaterialTheme.typography.bodySmall)
}

private fun Set<Int>.toggle(value: Int) = if (value in this) this - value else this + value

@Composable
private fun AlertFields(form: EventForm, update: (EventForm) -> Unit) {
    Text(stringResource(R.string.event_alerts), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (setOf(0, 5, 10, 15, 30, 60, 1440) + form.leads).sorted().forEach { minutes ->
            val label = when (minutes) {
                0 -> stringResource(R.string.event_at_start)
                1440 -> stringResource(R.string.event_day_before)
                else -> stringResource(R.string.event_before, minutes.fa())
            }
            FilterChip(minutes in form.leads, { update(form.copy(leads = form.leads.toggle(minutes))) },
                label = { Text(label) })
        }
    }
    Field(form.customLead, R.string.event_custom, number = true) { update(form.copy(customLead = it)) }
    if (form.leads.isNotEmpty() || form.customLead.isNotBlank()) {
        Field(form.snooze, R.string.event_snooze, number = true) { update(form.copy(snooze = it)) }
    }
}

private fun EventError.message() = when (this) {
    EventError.TITLE -> R.string.event_bad_title
    EventError.NOTES -> R.string.event_bad_notes
    EventError.DATE -> R.string.event_bad_date
    EventError.TIME -> R.string.event_bad_time
    EventError.REPEAT -> R.string.event_bad_repeat
    EventError.UNTIL -> R.string.event_bad_until
    EventError.ALERT -> R.string.event_bad_alert
    EventError.SNOOZE -> R.string.event_bad_snooze
}
