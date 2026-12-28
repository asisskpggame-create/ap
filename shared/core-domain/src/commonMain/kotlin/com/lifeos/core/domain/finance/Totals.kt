package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction

/** Sum of [Income] dated inside [range]. [com.lifeos.core.domain.model.Transfer] is never income (ROADMAP §3 ✅7). */
fun totalIncome(transactions: List<Transaction>, range: DateRange): Money =
    transactions.asSequence()
        .filterIsInstance<Income>()
        .filter { it.date in range }
        .fold(Money.zero()) { sum, tx -> sum + tx.amount }

/** Sum of [Expense] dated inside [range]. [com.lifeos.core.domain.model.Transfer] is never an expense. */
fun totalExpense(transactions: List<Transaction>, range: DateRange): Money =
    transactions.asSequence()
        .filterIsInstance<Expense>()
        .filter { it.date in range }
        .fold(Money.zero()) { sum, tx -> sum + tx.amount }
