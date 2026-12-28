package com.lifeos.core.data.repository

import androidx.room3.withWriteTransaction
import com.lifeos.core.data.AppDatabase

/** Runs several DAO calls as one all-or-nothing unit. */
interface TransactionRunner {
    suspend fun execute(block: suspend () -> Unit)
}

class RoomTransactionRunner(private val database: AppDatabase) : TransactionRunner {
    override suspend fun execute(block: suspend () -> Unit) {
        database.withWriteTransaction { block() }
    }
}
