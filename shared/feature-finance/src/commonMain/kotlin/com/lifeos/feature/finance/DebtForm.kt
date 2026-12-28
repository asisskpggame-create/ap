package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import kotlinx.datetime.LocalDate

/** P3-3a/e: one row of the debt list. All numbers are derived by [Debt]; nothing is recomputed in the UI. */
data class DebtListItem(val debt: Debt) {
    val paid: Money get() = debt.paid
    val remaining: Money get() = debt.remaining
    val isSettled: Boolean get() = debt.isSettled
}

/** Unsettled debts first (earliest due date first, no due date last), then settled ones; ties by title. */
fun buildDebtList(debts: List<Debt>): List<DebtListItem> =
    debts.sortedWith(
        compareBy<Debt> { it.isSettled }
            .thenBy { it.dueDate == null }
            .thenBy { it.dueDate } // null only among no-due-date debts here, so the comparison is well defined
            .thenBy { it.title },
    ).map(::DebtListItem)

enum class DebtField { TITLE, COUNTERPARTY, TOTAL }
enum class DebtFieldError { REQUIRED, INVALID_AMOUNT }

sealed interface DebtFormResult {
    data class Valid(val debt: Debt) : DebtFormResult
    data class Invalid(val errors: Map<DebtField, DebtFieldError>) : DebtFormResult
}

/** P3-3b. Total goes through [Money.parse] (bad input => INVALID_AMOUNT, never zero). A new debt has no payments. */
fun validateAddDebt(
    id: DebtId,
    kind: DebtKind,
    title: String,
    counterparty: String,
    totalText: String,
    dueDate: LocalDate?,
    unit: MoneyUnit = MoneyUnit.TOMAN,
): DebtFormResult {
    val errors = linkedMapOf<DebtField, DebtFieldError>()
    if (title.isBlank()) errors[DebtField.TITLE] = DebtFieldError.REQUIRED
    if (counterparty.isBlank()) errors[DebtField.COUNTERPARTY] = DebtFieldError.REQUIRED
    val total: Money? = if (totalText.isBlank()) {
        errors[DebtField.TOTAL] = DebtFieldError.REQUIRED; null
    } else {
        Money.parse(totalText, unit)?.takeIf { it.isPositive }
            ?: run { errors[DebtField.TOTAL] = DebtFieldError.INVALID_AMOUNT; null }
    }
    if (errors.isNotEmpty() || total == null) return DebtFormResult.Invalid(errors)
    return DebtFormResult.Valid(Debt(id, title.trim(), kind, counterparty.trim(), total, dueDate))
}
