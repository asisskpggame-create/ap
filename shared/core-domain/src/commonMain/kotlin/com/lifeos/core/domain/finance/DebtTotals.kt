package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtKind

/** Sum of the remaining amount of all unsettled debts of [kind]. Settled debts add zero. */
fun totalRemaining(debts: List<Debt>, kind: DebtKind): Money =
    debts.asSequence()
        .filter { it.kind == kind && !it.isSettled }
        .fold(Money.zero()) { sum, debt -> sum + debt.remaining }
