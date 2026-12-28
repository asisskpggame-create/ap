package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId

enum class BudgetField { CATEGORY, LIMIT }

enum class BudgetFieldError { REQUIRED, INVALID_AMOUNT, DUPLICATE_CATEGORY }

sealed interface BudgetFormResult {
    data class Valid(val budget: Budget) : BudgetFormResult
    data class Invalid(val errors: Map<BudgetField, BudgetFieldError>) : BudgetFormResult
}

/**
 * P3-4c. Validates the "category budget" form. One budget per category: [existing] budgets (other than [editing],
 * when editing) with the same trimmed category name make it DUPLICATE_CATEGORY. The limit goes through
 * [Money.parse]: blank => REQUIRED; malformed/zero/negative/sub-rial/overflow => INVALID_AMOUNT (never zero).
 * [newId] is supplied by the caller; when editing pass the existing budget's id.
 */
fun validateBudgetForm(
    categoryText: String,
    limitText: String,
    newId: BudgetId,
    existing: List<Budget>,
    unit: MoneyUnit = MoneyUnit.TOMAN,
): BudgetFormResult {
    val errors = linkedMapOf<BudgetField, BudgetFieldError>()
    val category = categoryText.trim()
    if (category.isEmpty()) errors[BudgetField.CATEGORY] = BudgetFieldError.REQUIRED
    else if (existing.any { it.category == category && it.id != newId }) errors[BudgetField.CATEGORY] = BudgetFieldError.DUPLICATE_CATEGORY

    val limit: Money? = if (limitText.isBlank()) {
        errors[BudgetField.LIMIT] = BudgetFieldError.REQUIRED; null
    } else {
        Money.parse(limitText, unit)?.takeIf { it.isPositive }
            ?: run { errors[BudgetField.LIMIT] = BudgetFieldError.INVALID_AMOUNT; null }
    }
    if (errors.isNotEmpty() || limit == null) return BudgetFormResult.Invalid(errors)
    return BudgetFormResult.Valid(Budget(newId, category, limit))
}
