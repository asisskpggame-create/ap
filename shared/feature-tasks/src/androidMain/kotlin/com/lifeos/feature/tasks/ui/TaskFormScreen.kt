package com.lifeos.feature.tasks.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TopicId
import com.lifeos.feature.tasks.PickerOption
import com.lifeos.feature.tasks.R
import com.lifeos.feature.tasks.SubtaskDraft
import com.lifeos.feature.tasks.TaskField
import com.lifeos.feature.tasks.TaskFieldError
import com.lifeos.feature.tasks.TaskFormInput

@StringRes fun TaskCategory.label() = when (this) {
    TaskCategory.WORK -> R.string.tasks_cat_work
    TaskCategory.PERSONAL -> R.string.tasks_cat_personal
    TaskCategory.FINANCE -> R.string.tasks_cat_finance
    TaskCategory.HEALTH -> R.string.tasks_cat_health
    TaskCategory.STUDY -> R.string.tasks_cat_study
    TaskCategory.GROWTH -> R.string.tasks_cat_growth
}

@StringRes fun TaskPriority.label() = when (this) {
    TaskPriority.LOW -> R.string.tasks_pri_low
    TaskPriority.MEDIUM -> R.string.tasks_pri_medium
    TaskPriority.HIGH -> R.string.tasks_pri_high
    TaskPriority.URGENT -> R.string.tasks_pri_urgent
}

@StringRes private fun TaskFieldError.label() = when (this) {
    TaskFieldError.REQUIRED -> R.string.tasks_err_required
    TaskFieldError.BLANK_SUBTASK -> R.string.tasks_err_blank_subtask
    TaskFieldError.DUPLICATE_SUBTASK_ID -> R.string.tasks_err_duplicate_subtask
}

/**
 * P4-1e. Stateless: the caller keeps [input], runs `validateTaskForm` on save and passes the [errors] back.
 * [newSubtaskId] supplies ids (the domain makes none). The due date is typed as Jalali text: the caller parses
 * [dueDateText] with `parseDueDate`, stores the result in `input.dueDate` and reports [dueDateInvalid]. Pickers get
 * their rows from `topicOptions` / `debtOptions` (D-14, P4-4a).
 */
@Composable
fun TaskFormScreen(
    input: TaskFormInput,
    errors: Map<TaskField, TaskFieldError>,
    dueDateText: String,
    dueDateInvalid: Boolean,
    onDueDateTextChange: (String) -> Unit,
    topicOptions: List<PickerOption<TopicId>>,
    debtOptions: List<PickerOption<DebtId>>,
    onInputChange: (TaskFormInput) -> Unit,
    newSubtaskId: () -> SubtaskId,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    statusPicker: @Composable () -> Unit = {},
    categories: List<String> = emptyList(),
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = input.title,
                onValueChange = { onInputChange(input.copy(title = it)) },
                label = { Text(stringResource(R.string.tasks_field_title)) },
                isError = TaskField.TITLE in errors,
                supportingText = errors[TaskField.TITLE]?.let { { Text(stringResource(it.label())) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = input.description,
                onValueChange = { onInputChange(input.copy(description = it)) },
                label = { Text(stringResource(R.string.tasks_field_description)) },
                modifier = Modifier.fillMaxWidth(),
            )
            statusPicker()
            Text(stringResource(R.string.tasks_category))
            var adding by remember { mutableStateOf(false) }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(adding, { adding = !adding }, { Text("＋ دستهٔ جدید") })
                categories.forEach { name ->
                    FilterChip(input.customCategory == name, {
                        adding = false
                        onInputChange(input.copy(customCategory = name))
                    }, { Text(name) })
                }
                TaskCategory.entries.forEach { category ->
                    FilterChip(input.customCategory.isNullOrBlank() && input.category == category, {
                        adding = false
                        onInputChange(input.copy(category = category, customCategory = null))
                    }, { Text(stringResource(category.label())) })
                }
            }
            if (adding || (!input.customCategory.isNullOrBlank() && input.customCategory !in categories)) {
                OutlinedTextField(input.customCategory.orEmpty(), { onInputChange(input.copy(customCategory = it.take(48))) },
                    Modifier.fillMaxWidth(), singleLine = true, label = { Text("نام دستهٔ دلخواه") },
                    supportingText = { Text("با ذخیرهٔ کار، دسته به فهرست اضافه می‌شود.") })
            }
            Text(stringResource(R.string.tasks_priority))
            ChipRow(TaskPriority.entries, input.priority, { stringResource(it.label()) }) { onInputChange(input.copy(priority = it)) }
            OutlinedTextField(
                value = dueDateText,
                onValueChange = onDueDateTextChange,
                label = { Text(stringResource(R.string.tasks_field_due_date)) },
                isError = dueDateInvalid,
                supportingText = { Text(stringResource(if (dueDateInvalid) R.string.tasks_err_due_date else R.string.tasks_due_date_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (topicOptions.isNotEmpty()) OptionPicker(R.string.tasks_field_topic, topicOptions, input.topicId) { onInputChange(input.copy(topicId = it)) }
            if (debtOptions.isNotEmpty()) OptionPicker(R.string.tasks_field_debt, debtOptions, input.linkedDebtId) { onInputChange(input.copy(linkedDebtId = it)) }
            Text(stringResource(R.string.tasks_subtasks))
            errors[TaskField.SUBTASKS]?.let { Text(stringResource(it.label())) }
            input.subtasks.forEachIndexed { index, sub ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Checkbox(sub.isCompleted, { c -> onInputChange(input.withSubtask(index, sub.copy(isCompleted = c))) })
                    OutlinedTextField(
                        value = sub.title,
                        onValueChange = { t -> onInputChange(input.withSubtask(index, sub.copy(title = t))) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton({ onInputChange(input.copy(subtasks = input.subtasks - sub)) }) { Text(stringResource(R.string.tasks_remove)) }
                }
            }
            TextButton({ onInputChange(input.copy(subtasks = input.subtasks + SubtaskDraft(newSubtaskId(), ""))) }) {
                Text(stringResource(R.string.tasks_add_subtask))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onSave) { Text(stringResource(R.string.tasks_save)) }
                TextButton(onCancel) { Text(stringResource(R.string.tasks_cancel)) }
            }
        }
    }
}

private fun TaskFormInput.withSubtask(index: Int, draft: SubtaskDraft) =
    copy(subtasks = subtasks.mapIndexed { i, s -> if (i == index) draft else s })

@Composable
private fun <T> ChipRow(options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { FilterChip(selected = it == selected, onClick = { onSelect(it) }, label = { Text(label(it)) }) }
    }
}

/** Dropdown with a "none" row; the chosen option's label (or the "none" text) is shown on the button. */
@Composable
private fun <T> OptionPicker(@StringRes title: Int, options: List<PickerOption<T>>, selected: T?, onSelect: (T?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.id == selected }?.label ?: stringResource(R.string.tasks_picker_none)
    Box {
        TextButton({ open = true }) { Text("${stringResource(title)}: $current") }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.tasks_picker_none)) }, onClick = { onSelect(null); open = false })
            options.forEach { o -> DropdownMenuItem(text = { Text(o.label) }, onClick = { onSelect(o.id); open = false }) }
        }
    }
}
