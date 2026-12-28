package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate

enum class TransactionKind { EXPENSE, INCOME, TRANSFER }

/** Which form field an error belongs to. The Persian message is chosen by the UI from [FieldError]; no text here. */
enum class TransactionField { AMOUNT, ACCOUNT, FROM_ACCOUNT, TO_ACCOUNT }

enum class FieldError {
    /** Field left empty. */
    REQUIRED,

    /** Amount is not an exact positive number of rials in the chosen unit (never silently turned into zero). */
    INVALID_AMOUNT,

    /** Transfer source and destination are the same account. */
    SAME_ACCOUNT,
}

/**
 * Raw form input of "add transaction" (P3-2a/2c). Everything is exactly what the user typed/picked.
 *
 * For [TransactionKind.EXPENSE]/[TransactionKind.INCOME] only [accountId] is used. For [TransactionKind.TRANSFER]
 * [accountId] is the SOURCE and [toAccountId] the destination. [date] is supplied by the caller (no hidden clock).
 */
data class AddTransactionInput(
    val kind: TransactionKind,
    val amountText: String = "",
    val accountId: AccountId? = null,
    val toAccountId: AccountId? = null,
    val date: LocalDate,
    val title: String = "",
    val category: String = "",
    val note: String = "",
)

sealed interface AddTransactionValidation {
    data class Valid(val transaction: Transaction) : AddTransactionValidation

    /** Never empty. One entry per bad field so the form can mark them all at once. */
    data class Invalid(val errors: Map<TransactionField, FieldError>) : AddTransactionValidation {
        init { require(errors.isNotEmpty()) { "Invalid without errors" } }
    }
}

/**
 * Pure validation + construction. The only way the form produces a [Transaction]; nothing here touches storage.
 * - Amount goes through [Money.parse]: blank => REQUIRED, malformed / sub-rial / overflow / zero => INVALID_AMOUNT.
 * - TRANSFER yields a [Transfer] only; an EXPENSE/INCOME can never be produced from a transfer form (ROADMAP §3 ✅7).
 *   A category typed for a transfer is dropped: transfers are neither income nor expense, so a category has no meaning.
 * - [newId] is supplied by the caller (the domain never generates ids).
 */
fun validateAddTransaction(
    input: AddTransactionInput,
    newId: TransactionId,
    unit: MoneyUnit = MoneyUnit.TOMAN,
): AddTransactionValidation {
    val errors = linkedMapOf<TransactionField, FieldError>()

    val amount: Money? = when {
        input.amountText.isBlank() -> { errors[TransactionField.AMOUNT] = FieldError.REQUIRED; null }
        else -> Money.parse(input.amountText, unit)?.takeIf { it.isPositive }
            ?: run { errors[TransactionField.AMOUNT] = FieldError.INVALID_AMOUNT; null }
    }

    val from = input.accountId
    val to = input.toAccountId
    if (input.kind == TransactionKind.TRANSFER) {
        if (from == null) errors[TransactionField.FROM_ACCOUNT] = FieldError.REQUIRED
        if (to == null) errors[TransactionField.TO_ACCOUNT] = FieldError.REQUIRED
        if (from != null && from == to) errors[TransactionField.TO_ACCOUNT] = FieldError.SAME_ACCOUNT
    } else if (from == null) {
        errors[TransactionField.ACCOUNT] = FieldError.REQUIRED
    }

    if (errors.isNotEmpty() || amount == null || from == null) return AddTransactionValidation.Invalid(errors)

    val title = input.title.trim()
    val note = input.note.trim()
    val category = input.category.trim().ifEmpty { null }

    val transaction: Transaction = when (input.kind) {
        TransactionKind.EXPENSE -> Expense(newId, input.date, amount, from, title, category, note)
        TransactionKind.INCOME -> Income(newId, input.date, amount, from, title, category, note)
        // `to` is non-null here: a null destination was reported above.
        TransactionKind.TRANSFER -> Transfer(newId, input.date, amount, from, to!!, title, null, note)
    }
    return AddTransactionValidation.Valid(transaction)
}
