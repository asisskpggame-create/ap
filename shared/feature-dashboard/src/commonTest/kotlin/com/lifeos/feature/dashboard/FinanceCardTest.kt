package com.lifeos.feature.dashboard

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.TransactionId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Anchor (as in FinanceHomeViewModelTest): Jalali month 1405/09 = 2026-11-22 .. 2026-12-21. */
class FinanceCardTest {
    private fun toman(v: Long) = Money.of(v, MoneyUnit.TOMAN)
    private val today = LocalDate(2026, 12, 20)
    private val cash = Account(AccountId("cash"), "نقد", AccountType.CASH, toman(1_000))
    private val old = Account(AccountId("old"), "قدیمی", AccountType.OTHER, toman(777), isArchived = true)

    private fun data(card: FinanceCard): FinanceCardData = checkNotNull(card.state.valueOrNull()) { "card is not Ready" }

    @Test
    fun noAccountIsNoDataNotZero() {
        val card = buildFinanceCard(emptyList(), emptyList(), emptyList(), emptyList(), today)
        assertEquals(CardState.NoData, card.state)
        assertEquals(DashboardCardId.FINANCE, card.id)
    }

    @Test
    fun onlyArchivedAccountIsNoData() {
        val card = buildFinanceCard(listOf(old), emptyList(), emptyList(), emptyList(), today)
        assertEquals(CardState.NoData, card.state)
    }

    @Test
    fun accountWithoutMonthDataKeepsBalanceButNoSafeToSpend() {
        val card = buildFinanceCard(listOf(cash, old), emptyList(), emptyList(), emptyList(), today)
        val d = data(card)
        assertEquals(toman(1_000), d.totalBalance) // archived account is not summed
        assertNull(d.safeToSpend)
    }

    @Test
    fun balanceAndSafeToSpendComeFromRealTransactions() {
        val txs = listOf(
            Income(TransactionId("i"), LocalDate(2026, 12, 1), toman(5_000), cash.id),
            Expense(TransactionId("e"), LocalDate(2026, 12, 2), toman(2_000), cash.id),
        )
        val d = data(buildFinanceCard(listOf(cash), txs, emptyList(), emptyList(), today))
        assertEquals(toman(4_000), d.totalBalance) // 1000 + 5000 - 2000
        assertEquals(toman(3_000), d.safeToSpend) // cap = income 5000, minus expense 2000, no debt
    }
}
