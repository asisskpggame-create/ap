package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.Habit
import kotlinx.datetime.LocalDate

internal fun Habit.amount(day: LocalDate, state: WorkState): Int =
    if (day in state.history[id].orEmpty()) target
    else (state.amounts[id.value to day.toString()] ?: 0).coerceAtMost(target)

@Composable
internal fun AmountField(value: String, modifier: Modifier, label: String, change: (String) -> Unit) {
    OutlinedTextField(value, { input ->
        if (input.length <= 5 && input.all(Char::isDigit)) change(input)
    }, modifier, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
}

@Composable
internal fun HabitTracker(habit: Habit, today: LocalDate, state: WorkState, model: TasksModel) {
    var expanded by remember(habit.id) { mutableStateOf(false) }
    var selected by remember(habit.id) { mutableStateOf<LocalDate?>(null) }
    val colors = MaterialTheme.colorScheme
    val count = habit.amount(today, state)
    val canLog = habit.canRecord(today, today) && !state.busy
    if (habit.target > 1 && !habit.isArchived) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalButton({ model.recordAmount(habit, today, count + 1) },
                enabled = canLog && count < habit.target) { Text("＋۱") }
            TextButton({ selected = today }, Modifier.weight(1f), enabled = canLog) {
                Text(count.fa() + " از " + habit.target.fa() + " " + habit.unit)
            }
            FilledTonalButton({ model.recordAmount(habit, today, count - 1) },
                enabled = canLog && count > 0) { Text("−۱") }
        }
        ProgressBar(count, habit.target)
    }
    ChoiceRow {
        TextButton({ expanded = !expanded }) { Text(if (expanded) "بستن گزارش" else "۲۸ روز اخیر") }
        if (!habit.isArchived) TextButton({
            model.reminderHabit = habit.id
            model.showReminders.value = true
        }) { Text("＋ یادآور") }
    }
    if (expanded) {
        val days = remember(today) { (27 downTo 0).map { Dates.plusDays(today, -it) } }
        val planned = days.filter { habit.scheduled(it) }
        val done = planned.count { it in state.history[habit.id].orEmpty() }
        Text("انجام کامل در " + done.fa() + " روز از " + planned.size.fa() + " روز برنامه")
        days.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    val amount = habit.amount(day, state)
                    val full = day in state.history[habit.id].orEmpty()
                    Surface(onClick = { selected = day }, enabled = habit.canRecord(day, today) && !state.busy,
                        modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.small,
                        color = when {
                            full -> colors.primary
                            !habit.scheduled(day) -> colors.surface
                            amount == 0 -> colors.surfaceVariant
                            else -> colors.primary.copy(alpha = .15f + .35f * amount / habit.target)
                        }) {
                        Box(Modifier.height(40.dp), contentAlignment = Alignment.Center) {
                            Text(Dates.fromGregorian(day).day.fa(), color = if (full) colors.onPrimary else colors.onSurface)
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
    selected?.let { day ->
        var input by remember(day) { mutableStateOf(habit.amount(day, state).fa()) }
        val amount = input.toIntOrNull()
        AlertDialog(onDismissRequest = { selected = null },
            title = { Text(Dates.fromGregorian(day).persian()) },
            text = { AmountField(input, Modifier.fillMaxWidth(), "از " + habit.target.fa() + " " + habit.unit) { input = it } },
            confirmButton = {
                Button({
                    model.recordAmount(habit, day, amount ?: return@Button)
                    selected = null
                }, enabled = !state.busy && amount != null && amount in 0..habit.target) { Text("ثبت") }
            }, dismissButton = { TextButton({ selected = null }) { Text("لغو") } })
    }
}
