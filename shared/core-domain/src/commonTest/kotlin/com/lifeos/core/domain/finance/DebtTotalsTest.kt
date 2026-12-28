package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DebtTotalsTest {
    private val day = LocalDate(2026, 12, 19)

    private fun debt(id: String, kind: DebtKind, total: Long, vararg paid: Long) = Debt(
        id = DebtId(id), title = "t", kind = kind, counterparty = "x", total = Money(total),
        payments = paid.mapIndexed { i, p -> DebtPayment(DebtPaymentId("$id-$i"), day, Money(p)) },
    )

    @Test
    fun emptyListGivesZero() {
        assertEquals(Money.zero(), totalRemaining(emptyList(), DebtKind.OWED_BY_ME))
    }

    @Test
    fun sumsOnlyRequestedKind() {
        val debts = listOf(
            debt("1", DebtKind.OWED_BY_ME, 1_000),
            debt("2", DebtKind.OWED_BY_ME, 500),
            debt("3", DebtKind.OWED_TO_ME, 7_000),
        )
        assertEquals(Money(1_500), totalRemaining(debts, DebtKind.OWED_BY_ME))
        assertEquals(Money(7_000), totalRemaining(debts, DebtKind.OWED_TO_ME))
    }

    @Test
    fun partialPaymentReducesRemaining() {
        assertEquals(Money(600), totalRemaining(listOf(debt("1", DebtKind.OWED_BY_ME, 1_000, 300, 100)), DebtKind.OWED_BY_ME))
    }

    @Test
    fun settledDebtAddsNothing() {
        assertEquals(Money.zero(), totalRemaining(listOf(debt("1", DebtKind.OWED_BY_ME, 1_000, 1_000)), DebtKind.OWED_BY_ME))
    }
}
