package com.lifeos.feature.finance

import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.Transfer

/** P3-2e/f. A null field means "no restriction". [query] is matched against title, category and note. */
data class TransactionFilter(
    val query: String = "",
    val category: String? = null,
    val accountId: AccountId? = null,
    val range: DateRange? = null,
)

/** True when [this] touches [id]: the account of an Expense/Income, or either side of a Transfer. */
internal fun Transaction.involves(id: AccountId): Boolean = when (this) {
    is Expense -> accountId == id
    is Income -> accountId == id
    is Transfer -> fromAccountId == id || toAccountId == id
}

/**
 * Pure. Newest date first; same-day order keeps the input order (stable sort; a real same-day order needs the
 * persistence timestamp from P1-3). Search is a case-insensitive substring match after trimming; blank = no search.
 */
fun filterTransactions(transactions: List<Transaction>, filter: TransactionFilter): List<Transaction> {
    val q = filter.query.trim()
    return transactions.asSequence()
        .filter { filter.range == null || it.date in filter.range }
        .filter { filter.category == null || it.category == filter.category }
        .filter { filter.accountId == null || it.involves(filter.accountId) }
        .filter { q.isEmpty() || it.title.contains(q, ignoreCase = true) || (it.category?.contains(q, ignoreCase = true) == true) || it.note.contains(q, ignoreCase = true) }
        .sortedByDescending { it.date }
        .toList()
}
