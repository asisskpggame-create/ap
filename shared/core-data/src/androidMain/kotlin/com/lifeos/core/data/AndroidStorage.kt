package com.lifeos.core.data

import android.content.Context
import java.io.InputStream
import java.io.OutputStream
import com.lifeos.core.data.repository.AccountRepositoryImpl
import com.lifeos.core.data.repository.TransactionRepositoryImpl
import com.lifeos.core.data.repository.DebtRepositoryImpl
import com.lifeos.core.data.repository.BudgetRepositoryImpl
import com.lifeos.core.data.repository.HabitRepositoryImpl
import com.lifeos.core.data.repository.RoomEncryptedVaultStore
import com.lifeos.core.domain.repository.EncryptedVaultStore
import com.lifeos.core.data.repository.ReminderRepositoryImpl
import com.lifeos.core.data.repository.RoomTransactionRunner
import com.lifeos.core.data.repository.TaskRepositoryImpl
import com.lifeos.core.domain.repository.TaskRepository
import com.lifeos.core.data.repository.TopicRepositoryImpl
import com.lifeos.core.domain.repository.TopicRepository

/** One database per process. Only the application context escapes the activity. */
class AndroidStorage(context: Context) {
    private val app = context.applicationContext
    private val database by lazy { app.openEncryptedDatabase() }

    suspend fun backup(output: OutputStream, password: CharArray, excludeVault: Boolean = false) =
        database.writeArchive(output, password, excludeVault)

    suspend fun restore(input: InputStream, password: CharArray) = database.readArchive(input, password)

    val topics: TopicRepository by lazy { TopicRepositoryImpl(database.topicDao()) }
    val calendar by lazy { CalendarStore(database) }
    val reminders by lazy { ReminderRepositoryImpl(database.reminderDao()) }
    val vault: EncryptedVaultStore by lazy { RoomEncryptedVaultStore(database.vaultNoteDao()) }
    val board by lazy { BoardStore(database) }
    val journal by lazy { WorkspaceJournal(database) }
    val extras by lazy { WorkspaceExtras(database) }
    val habits by lazy { HabitRepositoryImpl(database.habitDao(), RoomTransactionRunner(database)) }

    val accounts by lazy { AccountRepositoryImpl(database.accountDao()) }
    val transactions by lazy { TransactionRepositoryImpl(database.transactionDao()) }
    val debts by lazy { DebtRepositoryImpl(database.debtDao(), RoomTransactionRunner(database)) }
    val budgets by lazy { BudgetRepositoryImpl(database.budgetDao()) }

    val tasks: TaskRepository by lazy {
        TaskRepositoryImpl(database.taskDao(), RoomTransactionRunner(database))
    }
}
