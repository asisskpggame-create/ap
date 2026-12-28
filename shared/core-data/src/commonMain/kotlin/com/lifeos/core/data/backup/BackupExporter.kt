package com.lifeos.core.data.backup

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.repository.*

/** All records in backup format v1. Vault data is outside this format. */
class BackupExporter(
    private val accounts: AccountRepository,
    private val transactions: TransactionRepository,
    private val debts: DebtRepository,
    private val budgets: BudgetRepository,
    private val tasks: TaskRepository,
    private val topics: TopicRepository,
    private val habits: HabitRepository,
    private val reminders: ReminderRepository,
) {
    suspend fun exportAll(): AppResult<BackupSnapshot> {
        val habitRows = habits.getAll().valueOrFail { return it }
        val entries = habitRows.flatMap { habits.getCheckIns(it.id).valueOrFail { failure -> return failure } }
        return AppResult.Success(BackupSnapshot(
            accounts = accounts.getAll().valueOrFail { return it },
            transactions = transactions.getAll().valueOrFail { return it },
            debts = debts.getAll().valueOrFail { return it },
            budgets = budgets.getAll().valueOrFail { return it },
            tasks = tasks.getAll().valueOrFail { return it },
            topics = topics.getAll().valueOrFail { return it },
            habits = habitRows,
            habitCheckIns = entries,
            reminders = reminders.getAll().valueOrFail { return it },
        ))
    }

    private inline fun <T> AppResult<T>.valueOrFail(fail: (AppResult.Failure) -> Nothing): T = when (this) {
        is AppResult.Failure -> fail(this)
        is AppResult.Success -> value
    }
}
