package com.lifeos.feature.dashboard

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DebtCardTest {
    private fun toman(v: Long) = Money.of(v, MoneyUnit.TOMAN)
    private val today = LocalDate(2026, 12, 20)

    private fun debt(
        id: String,
        due: LocalDate?,
        kind: DebtKind = DebtKind.OWED_BY_ME,
        total: Long = 1_000,
        paid: Long = 0,
    ) = Debt(
        id = DebtId(id), title = "t$id", kind = kind, counterparty = "x", total = toman(total), dueDate = due,
        payments = if (paid > 0) listOf(DebtPayment(DebtPaymentId("$id-p"), LocalDate(2026, 12, 2), toman(paid))) else emptyList(),
    )

    private fun data(card: DebtCard): DebtCardData = checkNotNull(card.state.valueOrNull()) { "card is not Ready" }

    @Test
    fun noCandidateIsNoData() {
        val debts = listOf(
            debt("noDue", due = null),                                        // no due date (D-22)
            debt("settled", due = today, paid = 1_000),                       // settled
            debt("receivable", due = today, kind = DebtKind.OWED_TO_ME),      // someone owes me
        )
        assertEquals(CardState.NoData, buildDebtCard(debts, today).state)
        assertEquals(CardState.NoData, buildDebtCard(emptyList(), today).state)
        assertEquals(DashboardCardId.DEBT, buildDebtCard(emptyList(), today).id)
    }

    @Test
    fun picksTheEarliestDueDateAndShowsRemainingNotTotal() {
        val debts = listOf(
            debt("later", due = LocalDate(2027, 1, 5)),
            debt("soon", due = LocalDate(2026, 12, 25), total = 1_000, paid = 400),
        )
        val d = data(buildDebtCard(debts, today))
        assertEquals(DebtId("soon"), d.debtId)
        assertEquals(toman(600), d.remaining)
        assertEquals(false, d.isOverdue)
    }

    @Test
    fun anOverdueDebtWinsAndIsFlagged() {
        val debts = listOf(debt("soon", due = LocalDate(2026, 12, 25)), debt("late", due = LocalDate(2026, 12, 10)))
        val d = data(buildDebtCard(debts, today))
        assertEquals(DebtId("late"), d.debtId)
        assertEquals(true, d.isOverdue)
    }

    @Test
    fun dueTodayIsNotOverdue() {
        assertEquals(false, data(buildDebtCard(listOf(debt("a", due = today)), today)).isOverdue)
    }

    @Test
    fun sameDateTieIsBrokenByIdDeterministically() {
        val debts = listOf(debt("b", due = today), debt("a", due = today))
        assertEquals(DebtId("a"), data(buildDebtCard(debts, today)).debtId)
    }
}
