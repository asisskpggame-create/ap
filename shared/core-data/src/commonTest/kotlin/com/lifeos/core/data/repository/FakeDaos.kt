package com.lifeos.core.data.repository

import com.lifeos.core.data.dao.AccountDao
import com.lifeos.core.data.dao.TransactionDao
import com.lifeos.core.data.entity.AccountEntity
import com.lifeos.core.data.entity.TransactionEntity

/** In-memory DAOs for repository tests. [failWith] makes every call throw, to test the Storage failure path. */
class FakeAccountDao(var failWith: Exception? = null) : AccountDao {
    val rows = linkedMapOf<String, AccountEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(account: AccountEntity) { check(); rows[account.id] = account }
    override suspend fun update(account: AccountEntity) { check(); rows[account.id] = account }
    override suspend fun getAll(): List<AccountEntity> { check(); return rows.values.sortedBy { it.name } }
    override suspend fun getById(id: String): AccountEntity? { check(); return rows[id] }
    override suspend fun archive(id: String) { check(); rows[id]?.let { rows[id] = it.copy(isArchived = true) } }
}

/** Mimics the UNIQUE index on idempotencyKey (null keys never collide) and the primary key. */
class FakeTransactionDao(var failWith: Exception? = null) : TransactionDao {
    val rows = linkedMapOf<String, TransactionEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(transaction: TransactionEntity) {
        check()
        require(!conflicts(transaction)) { "constraint" }
        rows[transaction.id] = transaction
    }

    override suspend fun insertIgnore(transaction: TransactionEntity): Long {
        check()
        if (conflicts(transaction)) return -1L
        rows[transaction.id] = transaction
        return rows.size.toLong()
    }

    private fun conflicts(t: TransactionEntity) =
        t.id in rows || (t.idempotencyKey != null && rows.values.any { it.idempotencyKey == t.idempotencyKey })

    override suspend fun update(transaction: TransactionEntity) { check(); rows[transaction.id] = transaction }
    override suspend fun getAll(): List<TransactionEntity> { check(); return rows.values.sortedByDescending { it.date } }
    override suspend fun getById(id: String): TransactionEntity? { check(); return rows[id] }
    override suspend fun getBetween(fromDate: String, toDate: String): List<TransactionEntity> {
        check()
        return rows.values.filter { it.date >= fromDate && it.date <= toDate }.sortedByDescending { it.date }
    }
    override suspend fun delete(id: String) { check(); rows.remove(id) }
}
