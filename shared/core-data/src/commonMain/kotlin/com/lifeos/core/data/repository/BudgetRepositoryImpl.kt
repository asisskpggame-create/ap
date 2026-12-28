package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.BudgetDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import com.lifeos.core.domain.repository.BudgetRepository

class BudgetRepositoryImpl(private val dao: BudgetDao) : BudgetRepository {
    override suspend fun getAll(): AppResult<List<Budget>> = storageCall { dao.getAll().map { it.toDomain() } }

    override suspend fun upsert(budget: Budget): AppResult<Unit> = storageCall {
        val entity = budget.toEntity()
        if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
    }

    override suspend fun delete(id: BudgetId): AppResult<Unit> = storageCall { dao.delete(id.value) }
}
