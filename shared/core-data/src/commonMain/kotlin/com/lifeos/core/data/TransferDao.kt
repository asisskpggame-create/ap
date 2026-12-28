package com.lifeos.core.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.lifeos.core.data.entity.*

/** Explicit, ordered rows. Input files cannot supply SQL, table names or schema changes. */
@Dao
interface TransferDao {
    @Query("SELECT * FROM accounts ORDER BY id")
    suspend fun accounts(): List<AccountEntity>

    @Insert
    suspend fun addAccounts(rows: List<AccountEntity>)

    @Query("SELECT * FROM transactions ORDER BY id")
    suspend fun transactions(): List<TransactionEntity>

    @Insert
    suspend fun addTransactions(rows: List<TransactionEntity>)

    @Query("SELECT * FROM debts ORDER BY id")
    suspend fun debts(): List<DebtEntity>

    @Insert
    suspend fun addDebts(rows: List<DebtEntity>)

    @Query("SELECT * FROM debt_payments ORDER BY id")
    suspend fun debtPayments(): List<DebtPaymentEntity>

    @Insert
    suspend fun addDebtPayments(rows: List<DebtPaymentEntity>)

    @Query("SELECT * FROM budgets ORDER BY id")
    suspend fun budgets(): List<BudgetEntity>

    @Insert
    suspend fun addBudgets(rows: List<BudgetEntity>)

    @Query("SELECT * FROM topics ORDER BY id")
    suspend fun topics(): List<TopicEntity>

    @Insert
    suspend fun addTopics(rows: List<TopicEntity>)

    @Query("SELECT * FROM tasks ORDER BY id")
    suspend fun tasks(): List<TaskEntity>

    @Insert
    suspend fun addTasks(rows: List<TaskEntity>)

    @Query("SELECT * FROM task_subtasks ORDER BY id")
    suspend fun taskSubtasks(): List<SubtaskEntity>

    @Insert
    suspend fun addTaskSubtasks(rows: List<SubtaskEntity>)

    @Query("SELECT * FROM habits ORDER BY id")
    suspend fun habits(): List<HabitEntity>

    @Insert
    suspend fun addHabits(rows: List<HabitEntity>)

    @Query("SELECT * FROM habit_check_ins ORDER BY habitId, date")
    suspend fun habitCheckIns(): List<HabitCheckInEntity>

    @Insert
    suspend fun addHabitCheckIns(rows: List<HabitCheckInEntity>)

    @Query("SELECT * FROM reminders ORDER BY id")
    suspend fun reminders(): List<ReminderEntity>

    @Insert
    suspend fun addReminders(rows: List<ReminderEntity>)

    @Query("SELECT * FROM vault_notes ORDER BY id")
    suspend fun vaultNotes(): List<VaultNoteEntity>

    @Insert
    suspend fun addVaultNotes(rows: List<VaultNoteEntity>)

    @Query("SELECT * FROM calendar_events ORDER BY id")
    suspend fun calendarEvents(): List<CalendarRow>

    @Insert
    suspend fun addCalendarEvents(rows: List<CalendarRow>)

    @Query("SELECT * FROM workspace_journal ORDER BY seq")
    suspend fun workspaceJournal(): List<JournalRow>

    @Insert
    suspend fun addWorkspaceJournal(rows: List<JournalRow>)
}
