package com.lifeos.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.lifeos.core.data.entity.TransactionEntity

/**
 * Transactions table access (all `suspend`, ADR-005). Dates are ISO `yyyy-MM-dd`, so string comparison equals
 * date comparison. Plain [insert] fails on a duplicate id or key; use [insertIgnore] for retried/imported records.
 */
@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity)

    /**
     * Idempotent insert (P1-4b): returns the new row id, or -1 if the row was IGNORED because the same
     * idempotencyKey (or the same id) already exists.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY date DESC, id")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: String): TransactionEntity?

    /** Both [fromDate] and [toDate] are inclusive ISO dates. */
    @Query("SELECT * FROM transactions WHERE date >= :fromDate AND date <= :toDate ORDER BY date DESC, id")
    suspend fun getBetween(fromDate: String, toDate: String): List<TransactionEntity>

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun delete(id: String)
}
