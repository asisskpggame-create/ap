package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TransactionFilterTest {
    private val a = AccountId("a"); private val b = AccountId("b"); private val c = AccountId("c")
    private fun m(v: Long) = Money.of(v, MoneyUnit.TOMAN)
    private fun day(d: Int) = LocalDate(2026, 12, d)

    private val e1 = Expense(TransactionId("e1"), day(1), m(10), a, "Coffee shop", "food", "")
    private val e2 = Expense(TransactionId("e2"), day(5), m(20), b, "Taxi", "travel", "airport")
    private val i1 = Income(TransactionId("i1"), day(3), m(90), a, "Salary", null, "")
    private val t1 = Transfer(TransactionId("t1"), day(4), m(5), b, c)
    private val all = listOf(e1, e2, i1, t1)
    private fun ids(f: TransactionFilter) = filterTransactions(all, f).map { it.id.value }

    @Test fun noFilterSortsNewestFirst() = assertEquals(listOf("e2", "t1", "i1", "e1"), ids(TransactionFilter()))
    @Test fun searchIsCaseInsensitiveOnTitleCategoryNote() {
        assertEquals(listOf("e1"), ids(TransactionFilter(query = " COFFEE ")))
        assertEquals(listOf("e2"), ids(TransactionFilter(query = "travel")))
        assertEquals(listOf("e2"), ids(TransactionFilter(query = "airport")))
        assertEquals(emptyList(), ids(TransactionFilter(query = "zzz")))
    }
    @Test fun blankQueryMeansNoSearch() = assertEquals(4, ids(TransactionFilter(query = "   ")).size)
    @Test fun categoryFilter() = assertEquals(listOf("e1"), ids(TransactionFilter(category = "food")))
    @Test fun accountFilterIncludesBothSidesOfTransfer() {
        assertEquals(listOf("t1"), ids(TransactionFilter(accountId = c)))
        assertEquals(listOf("e2", "t1"), ids(TransactionFilter(accountId = b)))
    }
    @Test fun rangeIsInclusive() = assertEquals(listOf("t1", "i1"), ids(TransactionFilter(range = DateRange(day(3), day(4)))))
    @Test fun filtersCombine() = assertEquals(listOf("e2"), ids(TransactionFilter(accountId = b, category = "travel", range = DateRange(day(1), day(31)))))
}
