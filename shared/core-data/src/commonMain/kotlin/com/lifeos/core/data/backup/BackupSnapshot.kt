package com.lifeos.core.data.backup

import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.Transaction

/**
 * Everything the app stores, as domain objects, at one moment (ROADMAP P1-6). Payments and subtasks live inside
 * their [Debt] / [Task]; habit check-ins are a separate list. [version] is the backup FORMAT version (not the
 * database schema version); only [CURRENT_VERSION] can be read.
 */
data class BackupSnapshot(
    val version: Int = CURRENT_VERSION,
    val accounts: List<Account> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val debts: List<Debt> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val topics: List<Topic> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val habitCheckIns: List<HabitCheckIn> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
) {
    init { require(version >= 1) { "Backup version must be >= 1" } }

    val isEmpty: Boolean get() = accounts.isEmpty() && transactions.isEmpty() && debts.isEmpty() &&
        budgets.isEmpty() && tasks.isEmpty() && topics.isEmpty() && habits.isEmpty() &&
        habitCheckIns.isEmpty() && reminders.isEmpty()

    companion object {
        const val CURRENT_VERSION = 1
    }
}
