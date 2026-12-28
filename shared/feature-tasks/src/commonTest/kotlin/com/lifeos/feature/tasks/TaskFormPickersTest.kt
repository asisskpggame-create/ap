package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TaskFormPickersTest {
    private val start = LocalDate(2026, 1, 1)
    private fun topic(id: String, title: String, archived: Boolean = false) = Topic(TopicId(id), title, start, isArchived = archived)
    private fun debt(id: String, title: String, settled: Boolean = false) = Debt(
        DebtId(id), title, DebtKind.OWED_BY_ME, "علی", Money(1_000L),
        payments = if (settled) listOf(DebtPayment(DebtPaymentId("p$id"), start, Money(1_000L))) else emptyList(),
    )

    @Test fun archivedTopicIsHiddenUnlessSelected() {
        val topics = listOf(topic("a", "ب"), topic("b", "الف", archived = true))
        assertEquals(listOf("a"), topicOptions(topics, null).map { it.id.value })
        assertEquals(listOf("b", "a"), topicOptions(topics, TopicId("b")).map { it.id.value })
    }

    @Test fun settledDebtIsHiddenUnlessSelected() {
        val debts = listOf(debt("open", "ب"), debt("done", "الف", settled = true))
        assertEquals(listOf("open"), debtOptions(debts, null).map { it.id.value })
        assertEquals(listOf("done", "open"), debtOptions(debts, DebtId("done")).map { it.id.value })
    }

    @Test fun debtLabelNamesTheCounterparty() =
        assertEquals("وام (علی)", debtOptions(listOf(debt("a", "وام")), null).single().label)

    private val zone = CalendarDateEngine.DEFAULT_ZONE
    // 2026-12-18T22:00:00Z = 2026-12-19 (1405/09/28) in Tehran.
    private val now = 1_797_631_200_000L

    @Test fun blankDueDateIsEmptyNotAnError() = assertEquals(DueDateParse.Empty, parseDueDate("  ", zone, now))

    @Test fun jalaliDateWithPersianDigitsParses() =
        assertEquals(DueDateParse.Valid(LocalDate(2026, 12, 19)), parseDueDate("۱۴۰۵/۰۹/۲۸", zone, now))

    @Test fun relativeWordsUseTehranToday() {
        assertEquals(DueDateParse.Valid(LocalDate(2026, 12, 19)), parseDueDate("امروز", zone, now))
        assertEquals(DueDateParse.Valid(LocalDate(2026, 12, 20)), parseDueDate("فردا", zone, now))
    }

    @Test fun nonexistentOrGarbageDateIsInvalid() {
        assertEquals(DueDateParse.Invalid, parseDueDate("1405/12/30", zone, now))
        assertEquals(DueDateParse.Invalid, parseDueDate("abc", zone, now))
    }
}
