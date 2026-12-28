package com.lifeos.feature.tasks

import com.lifeos.core.common.PersianDigits
import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/** One row of a picker. [label] is data (a title), never UI wording. */
data class PickerOption<T>(val id: T, val label: String)

/** P4-4a/D-14. Unarchived topics by title; an archived topic stays in the list only while it is the selected one. */
fun topicOptions(topics: List<Topic>, selected: TopicId?): List<PickerOption<TopicId>> =
    topics.filter { !it.isFolder && (!it.isArchived || it.id == selected) }
        .sortedBy { it.title }
        .map { PickerOption(it.id, it.title) }

/** P4-4a. Only unsettled debts can be newly linked; a settled debt stays listed only while it is the selected one. */
fun debtOptions(debts: List<Debt>, selected: DebtId?): List<PickerOption<DebtId>> =
    debts.filter { !it.isSettled || it.id == selected }
        .sortedBy { it.title }
        .map { PickerOption(it.id, "${it.title} (${it.counterparty})") }

sealed interface DueDateParse {
    data object Empty : DueDateParse
    data class Valid(val date: LocalDate) : DueDateParse
    data object Invalid : DueDateParse
}

/**
 * D-14. Parses the due-date text of the form: Jalali `1405/09/28` (Persian/Arabic digits accepted) or امروز/فردا/
 * پس‌فردا, using the engine already tested in core-common. Blank = no due date (not an error). A date that does not
 * exist (e.g. 1405/12/30) is [DueDateParse.Invalid], never silently corrected.
 */
fun parseDueDate(text: String, zone: TimeZone, nowEpochMillis: Long): DueDateParse {
    if (text.isBlank()) return DueDateParse.Empty
    val raw = PersianDigits.normalize(text.trim())
    if (raw !in setOf("امروز", "فردا", "پس‌فردا", "پس فردا", "دیروز")) {
        return dateField(raw)?.let { DueDateParse.Valid(it) } ?: DueDateParse.Invalid
    }
    val jalali = CalendarDateEngine.parseTaskDate(raw, zone, nowEpochMillis)
        ?: return DueDateParse.Invalid
    val gregorian = CalendarDateEngine.toGregorianOrNull(jalali) ?: return DueDateParse.Invalid
    return if (gregorian <= com.lifeos.core.domain.planner.plannerEnd) DueDateParse.Valid(gregorian) else DueDateParse.Invalid
}
