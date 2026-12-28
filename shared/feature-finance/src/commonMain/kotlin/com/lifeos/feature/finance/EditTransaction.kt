package com.lifeos.feature.finance

import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.common.money.MoneyFormat
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import com.lifeos.core.domain.repository.TransactionRepository

/** P3-2g: pre-fills the edit form from a stored transaction. The amount is shown in [unit] without grouping. */
fun Transaction.toInput(unit: MoneyUnit = MoneyUnit.TOMAN): AddTransactionInput {
    val text = if (unit == MoneyUnit.TOMAN) MoneyFormat.tomanInput(amount) else amount.exactIn(unit)?.toString() ?: ""
    return when (this) {
        is Expense -> AddTransactionInput(TransactionKind.EXPENSE, text, accountId, null, date, title, category ?: "", note)
        is Income -> AddTransactionInput(TransactionKind.INCOME, text, accountId, null, date, title, category ?: "", note)
        is Transfer -> AddTransactionInput(TransactionKind.TRANSFER, text, fromAccountId, toAccountId, date, title, "", note)
    }
}

sealed interface EditTransactionResult {
    data object Saved : EditTransactionResult
    data class Invalid(val errors: Map<TransactionField, FieldError>) : EditTransactionResult
    data class Failed(val error: AppError) : EditTransactionResult
}

/**
 * P3-2g. Validates with the same rules as adding, keeps the original id, [Transaction.source] and idempotency key
 * (an SMS-imported record stays marked as SMS and can never be imported twice), then calls `update`.
 */
suspend fun editTransaction(
    repository: TransactionRepository,
    original: Transaction,
    input: AddTransactionInput,
    unit: MoneyUnit = MoneyUnit.TOMAN,
): EditTransactionResult =
    when (val v = validateAddTransaction(input, original.id, unit)) {
        is AddTransactionValidation.Invalid -> EditTransactionResult.Invalid(v.errors)
        is AddTransactionValidation.Valid -> {
            val merged = when (val tx = v.transaction) {
                is Expense -> tx.copy(source = original.source, idempotencyKey = original.idempotencyKey)
                is Income -> tx.copy(source = original.source, idempotencyKey = original.idempotencyKey)
                is Transfer -> tx.copy(source = original.source, idempotencyKey = original.idempotencyKey)
            }
            when (val r = repository.update(merged)) {
                is AppResult.Success -> EditTransactionResult.Saved
                is AppResult.Failure -> EditTransactionResult.Failed(r.error)
            }
        }
    }

/**
 * Deletes only after the UI has collected an explicit confirmation ([confirmed] must be true). A call with
 * `confirmed = false` is a programming error in the UI layer and changes nothing.
 */
suspend fun deleteTransaction(repository: TransactionRepository, id: TransactionId, confirmed: Boolean): AppResult<Unit> =
    if (!confirmed) AppResult.Failure(AppError.Validation("Deletion was not confirmed")) else repository.delete(id)
