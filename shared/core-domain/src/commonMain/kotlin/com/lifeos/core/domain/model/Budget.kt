package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money

/**
 * Monthly spending limit for one category (Jalali-month reporting is P3-4).
 * OPEN (decide before P1-3 schema v1): category is a plain String as in the old project; a Category entity may replace it.
 */
data class Budget(
    val id: BudgetId,
    val category: String,
    val monthlyLimit: Money,
) {
    init {
        requireNotBlank(category, "Budget category")
        require(monthlyLimit.isPositive) { "Budget limit must be positive" }
    }
}
