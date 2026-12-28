package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class FinanceFormsTest {
    private fun t(v: Long) = Money.of(v, MoneyUnit.TOMAN)
    private val d = LocalDate(2026, 12, 1)
    private val a = AccountId("a")
    private val b = AccountId("b")

    // ---- budget form
    private val food = Budget(BudgetId("b1"), "غذا", t(1_000))

    @Test fun budgetValid() {
        val r = assertIs<BudgetFormResult.Valid>(validateBudgetForm(" حمل‌ونقل ", "2,000", BudgetId("b2"), listOf(food)))
        assertEquals("حمل‌ونقل", r.budget.category)
        assertEquals(t(2_000), r.budget.monthlyLimit)
    }

    @Test fun budgetErrors() {
        fun errs(c: String, l: String, existing: List<Budget> = listOf(food)) =
            assertIs<BudgetFormResult.Invalid>(validateBudgetForm(c, l, BudgetId("new"), existing)).errors
        assertEquals(mapOf(BudgetField.CATEGORY to BudgetFieldError.REQUIRED, BudgetField.LIMIT to BudgetFieldError.REQUIRED), errs(" ", ""))
        assertEquals(mapOf(BudgetField.LIMIT to BudgetFieldError.INVALID_AMOUNT), errs("x", "0"))
        assertEquals(mapOf(BudgetField.LIMIT to BudgetFieldError.INVALID_AMOUNT), errs("x", "abc"))
        assertEquals(mapOf(BudgetField.CATEGORY to BudgetFieldError.DUPLICATE_CATEGORY), errs("غذا", "5"))
    }

    @Test fun editingKeepsOwnCategory() {
        assertIs<BudgetFormResult.Valid>(validateBudgetForm("غذا", "5", BudgetId("b1"), listOf(food)))
    }

    // ---- monthly report
    private fun exp(id: String, amt: Long, cat: String?, date: LocalDate = d) =
        Expense(TransactionId(id), date, t(amt), a, category = cat)

    @Test fun reportCountsOnlyRangeAndExcludesTransfers() {
        val range = DateRange(LocalDate(2026, 12, 1), LocalDate(2026, 12, 30))
        val txs = listOf(
            exp("1", 300, "غذا"), exp("2", 200, "غذا"), exp("3", 50, null), exp("4", 900, "سفر"),
            exp("5", 999, "غذا", LocalDate(2027, 1, 1)), // outside range
            Income(TransactionId("6"), d, t(5_000), a),
            Transfer(TransactionId("7"), d, t(7_777), a, b, category = "غذا"),
        )
        val report = buildMonthlyReport(listOf(food, Budget(BudgetId("b3"), "تفریح", t(100))), txs, range)
        assertEquals(t(5_000), report.income)
        assertEquals(t(1_450), report.expense)
        assertEquals(listOf("سفر", "غذا", null, "تفریح"), report.rows.map { it.category })
        assertEquals(t(500), report.rows[1].spent)
        assertEquals(50, report.rows[1].usage!!.percentUsed)
        assertEquals(null, report.rows[0].usage) // سفر has no budget
        assertEquals(Money.zero(), report.rows[3].spent) // budgeted but unused stays visible
    }

    @Test fun emptyMonthHasNoRowsAndZeroTotals() {
        val r = buildMonthlyReport(emptyList(), emptyList(), DateRange(d, d))
        assertEquals(Money.zero(), r.income); assertEquals(Money.zero(), r.expense); assertEquals(emptyList(), r.rows)
    }

    // ---- debts
    private fun debt(id: String, title: String, total: Long, paid: Long = 0, due: LocalDate? = null) = Debt(
        DebtId(id), title, DebtKind.OWED_BY_ME, "علی", t(total), due,
        if (paid > 0) listOf(DebtPayment(DebtPaymentId("p$id"), d, t(paid))) else emptyList(),
    )

    @Test fun debtListOrdersUnsettledByDueDateThenSettled() {
        val list = buildDebtList(listOf(
            debt("1", "تسویه", 100, 100),
            debt("2", "بی‌سررسید", 100),
            debt("3", "دیر", 100, due = LocalDate(2027, 2, 1)),
            debt("4", "زود", 100, 30, LocalDate(2027, 1, 1)),
        ))
        assertEquals(listOf("زود", "دیر", "بی‌سررسید", "تسویه"), list.map { it.debt.title })
        assertEquals(t(70), list[0].remaining)
        assertEquals(true, list[3].isSettled)
    }

    @Test fun addDebtValidAndInvalid() {
        val ok = assertIs<DebtFormResult.Valid>(validateAddDebt(DebtId("n"), DebtKind.OWED_TO_ME, " وام ", " رضا ", "۵۰۰", null))
        assertEquals(t(500), ok.debt.total); assertEquals("وام", ok.debt.title); assertEquals(emptyList(), ok.debt.payments)
        val bad = assertIs<DebtFormResult.Invalid>(validateAddDebt(DebtId("n"), DebtKind.OWED_BY_ME, "", " ", "-3", null))
        assertEquals(
            mapOf(DebtField.TITLE to DebtFieldError.REQUIRED, DebtField.COUNTERPARTY to DebtFieldError.REQUIRED, DebtField.TOTAL to DebtFieldError.INVALID_AMOUNT),
            bad.errors,
        )
        assertIs<DebtFormResult.Invalid>(validateAddDebt(DebtId("n"), DebtKind.OWED_BY_ME, "x", "y", "", null))
    }
}
