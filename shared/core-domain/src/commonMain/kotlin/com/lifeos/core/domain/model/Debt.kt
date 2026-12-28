package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money
import kotlinx.datetime.LocalDate

enum class DebtKind { OWED_BY_ME, OWED_TO_ME }

/** One recorded payment. Its unique [id] is what makes a retried payment impossible to apply twice. */
data class DebtPayment(
    val id: DebtPaymentId,
    val date: LocalDate,
    val amount: Money,
) {
    init { require(amount.isPositive) { "Payment amount must be positive" } }
}

/**
 * A debt (OWED_BY_ME) or receivable (OWED_TO_ME). [paid], [remaining] and [isSettled] are DERIVED from [payments]
 * (single source of truth; the old project stored paidAmount + isSettled separately). Overpayment is rejected.
 * Ticking a linked task never records a payment (ROADMAP P4-4); only a [DebtPayment] does.
 */
data class Debt(
    val id: DebtId,
    val title: String,
    val kind: DebtKind,
    val counterparty: String,
    val total: Money,
    val dueDate: LocalDate? = null,
    val payments: List<DebtPayment> = emptyList(),
) {
    val paid: Money = payments.fold(Money.zero(total.currency)) { acc, p -> acc + p.amount }
    val remaining: Money = total - paid
    val isSettled: Boolean get() = remaining.isZero

    init {
        requireNotBlank(title, "Debt title")
        requireNotBlank(counterparty, "Debt counterparty")
        require(total.isPositive) { "Debt total must be positive" }
        require(payments.map { it.id }.toSet().size == payments.size) { "Duplicate payment ids" }
        require(!remaining.isNegative) { "Payments exceed the debt total" }
    }
}
