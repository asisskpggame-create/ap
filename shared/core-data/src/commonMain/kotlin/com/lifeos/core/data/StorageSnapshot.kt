package com.lifeos.core.data

import androidx.room3.withReadTransaction
import androidx.room3.withWriteTransaction
import com.lifeos.core.data.entity.*
import kotlinx.serialization.Serializable

@Serializable
internal data class StorageSnapshot(
    val schema: Int,
    val accounts: List<AccountEntity>,
    val transactions: List<TransactionEntity>,
    val debts: List<DebtEntity>,
    val debtPayments: List<DebtPaymentEntity>,
    val budgets: List<BudgetEntity>,
    val topics: List<TopicEntity>,
    val tasks: List<TaskEntity>,
    val taskSubtasks: List<SubtaskEntity>,
    val habits: List<HabitEntity>,
    val habitCheckIns: List<HabitCheckInEntity>,
    val reminders: List<ReminderEntity>,
    val vaultNotes: List<VaultNoteEntity>,
    val calendarEvents: List<CalendarRow>,
    val workspaceJournal: List<JournalRow>,
    val messages: List<TopicMessage> = emptyList(),
    val media: List<TopicMedia> = emptyList(),
    val amounts: List<HabitAmount> = emptyList(),
) {
    val empty get() =
        accounts.isEmpty() &&
        transactions.isEmpty() &&
        debts.isEmpty() &&
        debtPayments.isEmpty() &&
        budgets.isEmpty() &&
        topics.isEmpty() &&
        tasks.isEmpty() &&
        taskSubtasks.isEmpty() &&
        habits.isEmpty() &&
        habitCheckIns.isEmpty() &&
        reminders.isEmpty() &&
        vaultNotes.isEmpty() &&
        calendarEvents.isEmpty() &&
        workspaceJournal.isEmpty() && messages.isEmpty() && media.isEmpty() && amounts.isEmpty()

    fun validatePortable(mediaIds: Set<String> = media.map { it.id }.toSet()) {
        require(schema in 6..7)
        require(mediaIds == messages.filter { it.kind != "text" }.map { it.id }.toSet())
        if (vaultNotes.isNotEmpty()) throw DeviceOnlyNotes()
        accounts.forEach { it.toDomain() }
        transactions.forEach { it.toDomain() }
        val payments = debtPayments.groupBy { it.debtId }
        debts.forEach { it.toDomain(payments[it.id].orEmpty()) }
        budgets.forEach { it.toDomain() }
        topics.forEach { it.toDomain() }
        val children = taskSubtasks.groupBy { it.taskId }
        tasks.forEach { it.toDomain(children[it.id].orEmpty()) }
        habits.forEach { it.toDomain() }
        habitCheckIns.forEach { it.toDomain() }
        reminders.forEach { it.toDomain() }
        workspaceJournal.forEach { it.validatePayload() }
        calendarEvents.forEach { it.decode() }
    }
}

class DeviceOnlyNotes : IllegalStateException()
class DestinationNotEmpty : IllegalStateException()

internal suspend fun AppDatabase.snapshot(withMedia: Boolean = true): StorageSnapshot = withReadTransaction {
    with(transferDao()) {
        StorageSnapshot(
            schema = 7,
            messages = extrasDao().messages(),
            media = if (withMedia) extrasDao().media() else emptyList(),
            amounts = extrasDao().amounts(),
            accounts = accounts(),
            transactions = transactions(),
            debts = debts(),
            debtPayments = debtPayments(),
            budgets = budgets(),
            topics = topics(),
            tasks = tasks(),
            taskSubtasks = taskSubtasks(),
            habits = habits(),
            habitCheckIns = habitCheckIns(),
            reminders = reminders(),
            vaultNotes = vaultNotes(),
            calendarEvents = calendarEvents(),
            workspaceJournal = workspaceJournal(),
        )
    }
}

internal suspend fun AppDatabase.importRows(data: StorageSnapshot) {
    withWriteTransaction {
        if (!snapshot().empty) throw DestinationNotEmpty()
        insertRows(data)
        check(snapshot() == data.copy(schema = 7))
    }
}

/** The caller owns the transaction. */
internal suspend fun AppDatabase.insertRows(data: StorageSnapshot) {
    with(transferDao()) {
        addAccounts(data.accounts)
        addTransactions(data.transactions)
        addDebts(data.debts)
        addDebtPayments(data.debtPayments)
        addBudgets(data.budgets)
        addTopics(data.topics)
        addTasks(data.tasks)
        addTaskSubtasks(data.taskSubtasks)
        addHabits(data.habits)
        addHabitCheckIns(data.habitCheckIns)
        addReminders(data.reminders)
        addVaultNotes(data.vaultNotes)
        addCalendarEvents(data.calendarEvents)
        addWorkspaceJournal(data.workspaceJournal)
    }
    extrasDao().insertMessages(data.messages)
    extrasDao().insertMedia(data.media)
    extrasDao().insertAmounts(data.amounts)
}
