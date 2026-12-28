package com.lifeos.core.data.repository

import com.lifeos.core.data.dao.BudgetDao
import com.lifeos.core.data.dao.DebtDao
import com.lifeos.core.data.entity.BudgetEntity
import com.lifeos.core.data.entity.DebtEntity
import com.lifeos.core.data.entity.DebtPaymentEntity

/** Runs the block directly (no real transaction); counts calls so tests can prove a transaction was used. */
class DirectTransactions : TransactionRunner {
    var calls = 0
    override suspend fun execute(block: suspend () -> Unit) { calls++; block() }
}

/** In-memory debt + payment tables. Mimics the primary keys, the foreign key and the cascade delete. */
class FakeDebtDao(var failWith: Exception? = null) : DebtDao {
    val debtRows = linkedMapOf<String, DebtEntity>()
    val paymentRows = linkedMapOf<String, DebtPaymentEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(debt: DebtEntity) {
        check()
        require(debt.id !in debtRows) { "constraint" }
        debtRows[debt.id] = debt
    }
    override suspend fun update(debt: DebtEntity) { check(); debtRows[debt.id] = debt }
    override suspend fun getAll(): List<DebtEntity> { check(); return debtRows.values.sortedBy { it.title } }
    override suspend fun getById(id: String): DebtEntity? { check(); return debtRows[id] }
    override suspend fun delete(id: String) {
        check()
        debtRows.remove(id)
        paymentRows.values.removeAll { it.debtId == id }
    }

    override suspend fun insertPayments(payments: List<DebtPaymentEntity>) {
        check()
        payments.forEach {
            require(it.debtId in debtRows) { "foreign key" }
            require(it.id !in paymentRows) { "constraint" }
        }
        payments.forEach { paymentRows[it.id] = it }
    }
    override suspend fun getPaymentsOf(debtId: String): List<DebtPaymentEntity> {
        check()
        return paymentRows.values.filter { it.debtId == debtId }.sortedBy { it.sortIndex }
    }
    override suspend fun getAllPayments(): List<DebtPaymentEntity> {
        check()
        return paymentRows.values.sortedWith(compareBy({ it.debtId }, { it.sortIndex }))
    }
    override suspend fun deletePaymentsOf(debtId: String) {
        check()
        paymentRows.values.removeAll { it.debtId == debtId }
    }
}

class FakeBudgetDao(var failWith: Exception? = null) : BudgetDao {
    val rows = linkedMapOf<String, BudgetEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(budget: BudgetEntity) {
        check()
        require(budget.id !in rows) { "constraint" }
        rows[budget.id] = budget
    }
    override suspend fun update(budget: BudgetEntity) { check(); rows[budget.id] = budget }
    override suspend fun getAll(): List<BudgetEntity> { check(); return rows.values.sortedBy { it.category } }
    override suspend fun getById(id: String): BudgetEntity? { check(); return rows[id] }
    override suspend fun delete(id: String) { check(); rows.remove(id) }
}
