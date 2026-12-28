package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId

interface BudgetRepository {
    suspend fun getAll(): AppResult<List<Budget>>
    suspend fun upsert(budget: Budget): AppResult<Unit>
    suspend fun delete(id: BudgetId): AppResult<Unit>
}
