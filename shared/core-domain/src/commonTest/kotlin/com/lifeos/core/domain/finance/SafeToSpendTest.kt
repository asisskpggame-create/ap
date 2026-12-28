package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SafeToSpendTest {
    private val range = DateRange(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31))
    private val inRange = LocalDate(2026, 12, 10)
    private val acc = AccountId("a")

    private fun income(amount: Long, date: LocalDate = inRange) = Income(TransactionId("i$amount$date"), date, Money(amount), acc)
    private fun expense(amount: Long, date: LocalDate = inRange) = Expense(TransactionId("e$amount$date"), date, Money(amount), acc)

    private fun debt(id: String, kind: DebtKind, total: Long, due: LocalDate?, paid: Long = 0) = Debt(
        id = DebtId(id), title = "t", kind = kind, counterparty = "x", total = Money(total), dueDate = due,
        payments = if (paid > 0) listOf(DebtPayment(DebtPaymentId("$id-p"), inRange, Money(paid))) else emptyList(),
    )

    private fun ready(txs: List<Transaction>, debts: List<Debt> = emptyList(), cap: Money? = null): SafeToSpendResult.Ready =
        assertIs<SafeToSpendResult.Ready>(calculateSafeToSpend(txs, debts, range, cap))

    @Test
    fun noTransactionsIsInsufficientDataNotZero() {
        assertIs<SafeToSpendResult.InsufficientData>(calculateSafeToSpend(emptyList(), emptyList(), range))
    }

    @Test
    fun onlyTransferOrOutOfRangeIsInsufficientData() {
        val onlyTransfer: List<Transaction> = listOf(Transfer(TransactionId("t"), inRange, Money(100), acc, AccountId("b")))
        assertIs<SafeToSpendResult.InsufficientData>(calculateSafeToSpend(onlyTransfer, emptyList(), range))
        val outside: List<Transaction> = listOf(income(500, LocalDate(2026, 11, 30)))
        assertIs<SafeToSpendResult.InsufficientData>(calculateSafeToSpend(outside, emptyList(), range))
    }

    @Test
    fun incomeMinusExpense() {
        val r = ready(listOf(income(1_000), expense(300)))
        assertEquals(Money(700), r.safeToSpend)
        assertEquals(Money(1_000), r.effectiveCap)
    }

    @Test
    fun budgetCapBelowIncomeLimitsTheBase() {
        val r = ready(listOf(income(1_000), expense(300)), cap = Money(600))
        assertEquals(Money(600), r.effectiveCap)
        assertEquals(Money(300), r.safeToSpend)
    }

    @Test
    fun budgetCapAboveIncomeDoesNotRaiseTheBase() {
        assertEquals(Money(700), ready(listOf(income(1_000), expense(300)), cap = Money(5_000)).safeToSpend)
    }

    @Test
    fun debtsDueInRangeOrWithoutDueDateAreSubtracted() {
        val debts = listOf(
            debt("1", DebtKind.OWED_BY_ME, 200, LocalDate(2026, 12, 31)),
            debt("2", DebtKind.OWED_BY_ME, 100, null),
        )
        val r = ready(listOf(income(1_000), expense(300)), debts)
        assertEquals(Money(300), r.upcomingDebt)
        assertEquals(Money(400), r.safeToSpend)
    }

    @Test
    fun debtDueAfterRangeAndReceivablesAreNotSubtracted() {
        val debts = listOf(
            debt("1", DebtKind.OWED_BY_ME, 200, LocalDate(2027, 1, 1)),
            debt("2", DebtKind.OWED_TO_ME, 900, null),
        )
        val r = ready(listOf(income(1_000), expense(300)), debts)
        assertEquals(Money.zero(), r.upcomingDebt)
        assertEquals(Money(700), r.safeToSpend)
    }

    @Test
    fun partialPaymentSubtractsOnlyTheRemaining() {
        val r = ready(listOf(income(1_000)), listOf(debt("1", DebtKind.OWED_BY_ME, 400, null, paid = 150)))
        assertEquals(Money(250), r.upcomingDebt)
        assertEquals(Money(750), r.safeToSpend)
    }

    @Test
    fun shortfallStaysNegative() {
        assertEquals(Money(-500), ready(listOf(income(1_000), expense(1_500))).safeToSpend)
    }
}
