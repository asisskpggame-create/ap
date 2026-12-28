package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccountBudgetDebtTest {
    private val d = LocalDate(2026, 12, 19)

    // ---- Account ----
    @Test
    fun accountValidation() {
        val acc = Account(AccountId("a"), "بانک ملی", AccountType.BANK_ACCOUNT, cardLastFour = "1234")
        assertEquals(Money.zero(), acc.openingBalance)
        assertFailsWith<IllegalArgumentException> { Account(AccountId("a"), " ", AccountType.CASH) }
        for (bad in listOf("123", "12345", "12a4", "۱۲۳۴")) {
            assertFailsWith<IllegalArgumentException> { Account(AccountId("a"), "x", AccountType.CASH, cardLastFour = bad) }
        }
    }

    @Test
    fun openingBalanceMayBeNegative() {
        Account(AccountId("a"), "کارت اعتباری", AccountType.BANK_ACCOUNT, openingBalance = Money(-5_000))
    }

    // ---- Budget ----
    @Test
    fun budgetLimitMustBePositiveAndCategoryNotBlank() {
        Budget(BudgetId("b"), "غذا", Money(1_000_000))
        assertFailsWith<IllegalArgumentException> { Budget(BudgetId("b"), "غذا", Money(0)) }
        assertFailsWith<IllegalArgumentException> { Budget(BudgetId("b"), "غذا", Money(-1)) }
        assertFailsWith<IllegalArgumentException> { Budget(BudgetId("b"), "  ", Money(1)) }
    }

    // ---- Debt ----
    private fun debt(total: Long = 1_000, vararg payments: Long) = Debt(
        id = DebtId("d"), title = "وام", kind = DebtKind.OWED_BY_ME, counterparty = "علی",
        total = Money(total),
        payments = payments.mapIndexed { i, p -> DebtPayment(DebtPaymentId("p$i"), d, Money(p)) },
    )

    @Test
    fun remainingPaidAndSettledAreDerivedNeverStored() {
        val fresh = debt(1_000)
        assertEquals(Money(0), fresh.paid)
        assertEquals(Money(1_000), fresh.remaining)
        assertFalse(fresh.isSettled)

        val partial = debt(1_000, 300, 200)
        assertEquals(Money(500), partial.paid)
        assertEquals(Money(500), partial.remaining)
        assertFalse(partial.isSettled)

        val settled = debt(1_000, 400, 600)
        assertEquals(Money(0), settled.remaining)
        assertTrue(settled.isSettled)
    }

    @Test
    fun overpaymentAndNonPositiveValuesAreRejected() {
        assertFailsWith<IllegalArgumentException> { debt(1_000, 600, 401) }
        assertFailsWith<IllegalArgumentException> { debt(0) }
        assertFailsWith<IllegalArgumentException> { debt(-5) }
        assertFailsWith<IllegalArgumentException> { DebtPayment(DebtPaymentId("p"), d, Money(0)) }
        assertFailsWith<IllegalArgumentException> { DebtPayment(DebtPaymentId("p"), d, Money(-1)) }
    }

    @Test
    fun duplicatePaymentIdsAreRejectedSoARetryCannotDoublePay() {
        val p = DebtPayment(DebtPaymentId("same"), d, Money(100))
        assertFailsWith<IllegalArgumentException> {
            Debt(DebtId("d"), "وام", DebtKind.OWED_BY_ME, "علی", Money(1_000), payments = listOf(p, p.copy(amount = Money(50))))
        }
    }

    @Test
    fun blankTitleOrCounterpartyRejected() {
        assertFailsWith<IllegalArgumentException> { Debt(DebtId("d"), " ", DebtKind.OWED_TO_ME, "علی", Money(1)) }
        assertFailsWith<IllegalArgumentException> { Debt(DebtId("d"), "t", DebtKind.OWED_TO_ME, "", Money(1)) }
    }
}
