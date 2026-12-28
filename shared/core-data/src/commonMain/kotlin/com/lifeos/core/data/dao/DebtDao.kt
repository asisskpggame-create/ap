package com.lifeos.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.lifeos.core.data.entity.DebtEntity
import com.lifeos.core.data.entity.DebtPaymentEntity

/**
 * Debts and their payments (all `suspend`, ADR-005). Deleting a debt removes its payments through the foreign key.
 * To change a debt's payments: [deletePaymentsOf] then [insertPayments] (the repository does both in one transaction, P1-5).
 */
@Dao
interface DebtDao {
    @Insert
    suspend fun insert(debt: DebtEntity)

    @Update
    suspend fun update(debt: DebtEntity)

    @Query("SELECT * FROM debts ORDER BY title")
    suspend fun getAll(): List<DebtEntity>

    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getById(id: String): DebtEntity?

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun delete(id: String)

    @Insert
    suspend fun insertPayments(payments: List<DebtPaymentEntity>)

    @Query("SELECT * FROM debt_payments WHERE debtId = :debtId ORDER BY sortIndex")
    suspend fun getPaymentsOf(debtId: String): List<DebtPaymentEntity>

    @Query("SELECT * FROM debt_payments ORDER BY debtId, sortIndex")
    suspend fun getAllPayments(): List<DebtPaymentEntity>

    @Query("DELETE FROM debt_payments WHERE debtId = :debtId")
    suspend fun deletePaymentsOf(debtId: String)
}
