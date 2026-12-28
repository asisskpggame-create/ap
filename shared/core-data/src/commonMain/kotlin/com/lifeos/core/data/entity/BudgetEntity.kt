package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId

/** Room row for [Budget] (table `budgets`). Category stays a plain String (D-08); limit is positive rials. */
@Entity(tableName = "budgets")
@kotlinx.serialization.Serializable
data class BudgetEntity(
    @PrimaryKey val id: String,
    val category: String,
    val monthlyLimitMinor: Long,
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id.value,
    category = category,
    monthlyLimitMinor = monthlyLimit.amountMinor,
)

/** Throws [IllegalArgumentException] for a corrupt row (blank category, non-positive limit). */
fun BudgetEntity.toDomain(): Budget = Budget(BudgetId(id), category, Money(monthlyLimitMinor))
