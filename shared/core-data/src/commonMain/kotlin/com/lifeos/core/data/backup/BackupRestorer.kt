package com.lifeos.core.data.backup

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.repository.AccountRepository
import com.lifeos.core.domain.repository.BudgetRepository
import com.lifeos.core.domain.repository.DebtRepository
import com.lifeos.core.domain.repository.HabitRepository
import com.lifeos.core.domain.repository.ReminderRepository
import com.lifeos.core.domain.repository.TaskRepository
import com.lifeos.core.domain.repository.TopicRepository
import com.lifeos.core.domain.repository.TransactionRepository

/**
 * Writes a [BackupSnapshot] back through the repositories, ONLY into a completely empty database (never merges and
 * never overwrites user data). The snapshot is fully validated BEFORE anything is written (known version, no
 * duplicate ids/keys, check-ins point at real habits). KNOWN LIMIT: the writes are not one DB transaction; if a
 * storage error hits mid-way the database is left partially filled and the caller must wipe it before retrying.
 * Failure texts are fixed strings: they never contain amounts, titles or ids (ROADMAP §6).
 */
class BackupRestorer(
    private val accounts: AccountRepository,
    private val transactions: TransactionRepository,
    private val debts: DebtRepository,
    private val budgets: BudgetRepository,
    private val tasks: TaskRepository,
    private val topics: TopicRepository,
    private val habits: HabitRepository,
    private val reminders: ReminderRepository,
) {
    private val exporter = BackupExporter(accounts, transactions, debts, budgets, tasks, topics, habits, reminders)

    suspend fun restore(snapshot: BackupSnapshot): AppResult<Unit> {
        if (snapshot.version != BackupSnapshot.CURRENT_VERSION) return invalid("Unsupported backup version")
        validate(snapshot)?.let { return invalid(it) }
        val current = exporter.exportAll().valueOrFail { return it }
        if (!current.isEmpty) return invalid("Restore requires an empty database")

        // Parents before children (check-ins need their habit).
        snapshot.accounts.forEach { accounts.upsert(it).orFail { f -> return f } }
        snapshot.topics.forEach { topics.upsert(it).orFail { f -> return f } }
        snapshot.habits.forEach { habits.upsert(it).orFail { f -> return f } }
        snapshot.habitCheckIns.forEach { habits.addCheckIn(it).orFail { f -> return f } }
        snapshot.debts.forEach { debts.upsert(it).orFail { f -> return f } }
        snapshot.budgets.forEach { budgets.upsert(it).orFail { f -> return f } }
        snapshot.tasks.forEach { tasks.upsert(it).orFail { f -> return f } }
        snapshot.transactions.forEach {
            val stored = transactions.add(it).valueOrFail { f -> return f }
            if (!stored) return invalid("Backup contains a duplicate transaction")
        }
        snapshot.reminders.forEach { reminders.upsert(it).orFail { f -> return f } }
        return AppResult.Success(Unit)
    }

    private fun validate(s: BackupSnapshot): String? {
        fun <T> hasDuplicates(items: List<T>) = items.toSet().size != items.size
        return when {
            hasDuplicates(s.accounts.map { it.id }) -> "Backup contains duplicate account ids"
            hasDuplicates(s.transactions.map { it.id }) -> "Backup contains duplicate transaction ids"
            hasDuplicates(s.transactions.mapNotNull { it.idempotencyKey }) -> "Backup contains duplicate transaction keys"
            hasDuplicates(s.debts.map { it.id }) -> "Backup contains duplicate debt ids"
            hasDuplicates(s.debts.flatMap { d -> d.payments.map { it.id } }) -> "Backup contains duplicate payment ids"
            hasDuplicates(s.budgets.map { it.id }) -> "Backup contains duplicate budget ids"
            hasDuplicates(s.tasks.map { it.id }) -> "Backup contains duplicate task ids"
            hasDuplicates(s.tasks.flatMap { t -> t.subtasks.map { it.id } }) -> "Backup contains duplicate subtask ids"
            hasDuplicates(s.topics.map { it.id }) -> "Backup contains duplicate topic ids"
            hasDuplicates(s.habits.map { it.id }) -> "Backup contains duplicate habit ids"
            hasDuplicates(s.habitCheckIns) -> "Backup contains duplicate check-ins"
            hasDuplicates(s.reminders.map { it.id }) -> "Backup contains duplicate reminder ids"
            s.habitCheckIns.any { c -> s.habits.none { it.id == c.habitId } } -> "Backup has a check-in for an unknown habit"
            else -> null
        }
    }

    private fun invalid(message: String) = AppResult.Failure(AppError.Validation(message))

    private inline fun <T> AppResult<T>.valueOrFail(onFailure: (AppResult.Failure) -> Nothing): T = when (this) {
        is AppResult.Success -> value
        is AppResult.Failure -> onFailure(this)
    }

    private inline fun AppResult<*>.orFail(onFailure: (AppResult.Failure) -> Nothing) {
        if (this is AppResult.Failure) onFailure(this)
    }
}
