package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.Transfer

/**
 * Current balance of [account] = openingBalance + income - expense + transfers in - transfers out.
 * Derived on demand, never stored (ADR-003). Transactions of other accounts are ignored.
 */
fun accountBalance(account: Account, transactions: List<Transaction>): Money =
    transactions.fold(account.openingBalance) { balance, tx ->
        when (tx) {
            is Income -> if (tx.accountId == account.id) balance + tx.amount else balance
            is Expense -> if (tx.accountId == account.id) balance - tx.amount else balance
            is Transfer -> when (account.id) {
                tx.toAccountId -> balance + tx.amount
                tx.fromAccountId -> balance - tx.amount
                else -> balance
            }
        }
    }
