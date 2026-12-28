package com.lifeos.core.data.entity

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BudgetMapperTest {
    private val budget = Budget(BudgetId("b1"), "غذا", Money(1_000_000))

    @Test
    fun roundTrip() = assertEquals(budget, budget.toEntity().toDomain())

    @Test
    fun limitStoredAsRials() = assertEquals(1_000_000L, budget.toEntity().monthlyLimitMinor)

    @Test
    fun corruptRowsFailLoudly() {
        val e = budget.toEntity()
        assertFailsWith<IllegalArgumentException> { e.copy(monthlyLimitMinor = 0).toDomain() }
        assertFailsWith<IllegalArgumentException> { e.copy(category = " ").toDomain() }
    }
}
