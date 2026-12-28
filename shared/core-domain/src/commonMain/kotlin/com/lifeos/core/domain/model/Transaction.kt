package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money
import kotlinx.datetime.LocalDate

enum class TransactionSource { MANUAL, SMS }

/**
 * Confirmed money movement. Illegal states are unrepresentable:
 * - [amount] is always a POSITIVE magnitude; direction comes from the subtype.
 * - [Transfer] has two different own accounts and is a different type from [Expense]/[Income], so it can never be
 *   counted as income or expense by accident (ROADMAP §3 ✅7; the aggregation rule itself is P1-2).
 * - Unconfirmed/ambiguous SMS candidates (NEEDS_REVIEW) are NOT Transactions; they live in the SMS phase (P2).
 *
 * [date] is the civil (Gregorian) date as recorded in Iran; Jalali is presentation only. Sorting within a day uses
 * the persistence timestamp added in P1-3.
 */
sealed interface Transaction {
    val id: TransactionId
    val date: LocalDate
    val amount: Money
    val title: String
    val category: String?
    val note: String
    val source: TransactionSource
    val idempotencyKey: IdempotencyKey?
}

data class Expense(
    override val id: TransactionId,
    override val date: LocalDate,
    override val amount: Money,
    val accountId: AccountId,
    override val title: String = "",
    override val category: String? = null,
    override val note: String = "",
    override val source: TransactionSource = TransactionSource.MANUAL,
    override val idempotencyKey: IdempotencyKey? = null,
) : Transaction {
    init { validateTransaction(amount, category) }
}

data class Income(
    override val id: TransactionId,
    override val date: LocalDate,
    override val amount: Money,
    val accountId: AccountId,
    override val title: String = "",
    override val category: String? = null,
    override val note: String = "",
    override val source: TransactionSource = TransactionSource.MANUAL,
    override val idempotencyKey: IdempotencyKey? = null,
) : Transaction {
    init { validateTransaction(amount, category) }
}

data class Transfer(
    override val id: TransactionId,
    override val date: LocalDate,
    override val amount: Money,
    val fromAccountId: AccountId,
    val toAccountId: AccountId,
    override val title: String = "",
    override val category: String? = null,
    override val note: String = "",
    override val source: TransactionSource = TransactionSource.MANUAL,
    override val idempotencyKey: IdempotencyKey? = null,
) : Transaction {
    init {
        validateTransaction(amount, category)
        require(fromAccountId != toAccountId) { "Transfer must be between two different accounts" }
    }
}

private fun validateTransaction(amount: Money, category: String?) {
    require(amount.isPositive) { "Transaction amount must be positive (direction is the subtype)" }
    require(category == null || category.isNotBlank()) { "Transaction category must be null or non-blank" }
}
