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

/**
 * Port of legacy `BankSmsEngineAuditTest` regression 7 (TRANSFER excluded from income/expense, exact remaining debt).
 * Legacy amounts were TOMAN, new ones are RIAL (x10): 20_000_000 toman = 200_000_000 rial.
 * Legacy dates 1405/08/01..03 = 2026-10-23..25.
 */
class FinanceRulesRegressionTest {
    private val range = DateRange(LocalDate(2026, 10, 23), LocalDate(2026, 10, 25))
    private val main = AccountId("main")
    private val savings = AccountId("savings")

    private val transactions: List<Transaction> = listOf(
        Income(TransactionId("1"), LocalDate(2026, 10, 23), Money(200_000_000), main, title = "حقوق"),
        Expense(TransactionId("2"), LocalDate(2026, 10, 24), Money(15_000_000), main, title = "خرید"),
        Transfer(TransactionId("3"), LocalDate(2026, 10, 25), Money(50_000_000), main, savings, title = "انتقال داخلی"),
    )

    @Test
    fun transferIsExcludedFromIncomeAndExpense() {
        assertEquals(Money(200_000_000), totalIncome(transactions, range))
        assertEquals(Money(15_000_000), totalExpense(transactions, range))
    }

    @Test
    fun netBalanceIgnoresTransfer() {
        assertEquals(Money(185_000_000), totalIncome(transactions, range) - totalExpense(transactions, range))
    }

    @Test
    fun debtRemainingIsExact() {
        val loan = Debt(
            id = DebtId("d1"), title = "وام", kind = DebtKind.OWED_BY_ME, counterparty = "بانک",
            total = Money(120_000_000), dueDate = LocalDate(2026, 11, 6),
            payments = listOf(DebtPayment(DebtPaymentId("p1"), LocalDate(2026, 10, 1), Money(30_000_000))),
        )
        assertEquals(Money(90_000_000), totalRemaining(listOf(loan), DebtKind.OWED_BY_ME))
    }
}
