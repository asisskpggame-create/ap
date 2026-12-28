package com.lifeos.core.data

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.lifeos.core.data.dao.AccountDao
import com.lifeos.core.data.dao.BudgetDao
import com.lifeos.core.data.dao.DebtDao
import com.lifeos.core.data.dao.HabitDao
import com.lifeos.core.data.dao.ReminderDao
import com.lifeos.core.data.dao.TaskDao
import com.lifeos.core.data.dao.TopicDao
import com.lifeos.core.data.dao.TransactionDao
import com.lifeos.core.data.dao.VaultNoteDao
import com.lifeos.core.data.entity.AccountEntity
import com.lifeos.core.data.entity.BudgetEntity
import com.lifeos.core.data.entity.DebtEntity
import com.lifeos.core.data.entity.DebtPaymentEntity
import com.lifeos.core.data.entity.HabitCheckInEntity
import com.lifeos.core.data.entity.HabitEntity
import com.lifeos.core.data.entity.ReminderEntity
import com.lifeos.core.data.entity.SubtaskEntity
import com.lifeos.core.data.entity.TaskEntity
import com.lifeos.core.data.entity.TopicEntity
import com.lifeos.core.data.entity.TransactionEntity
import com.lifeos.core.data.entity.VaultNoteEntity

/** Schema snapshots live in docs/schemas. */
@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        DebtEntity::class,
        DebtPaymentEntity::class,
        BudgetEntity::class,
        TaskEntity::class,
        SubtaskEntity::class,
        TopicEntity::class,
        HabitEntity::class,
        HabitCheckInEntity::class,
        ReminderEntity::class,
        VaultNoteEntity::class,
        CalendarRow::class,
        JournalRow::class,
        TopicMessage::class,
        TopicMedia::class,
        HabitAmount::class,
    ],
    version = 7,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun debtDao(): DebtDao
    abstract fun budgetDao(): BudgetDao
    abstract fun taskDao(): TaskDao
    abstract fun topicDao(): TopicDao
    abstract fun habitDao(): HabitDao
    abstract fun reminderDao(): ReminderDao
    abstract fun vaultNoteDao(): VaultNoteDao
    abstract fun calendarDao(): CalendarDao
    abstract fun journalDao(): JournalDao
    abstract fun transferDao(): TransferDao
    abstract fun extrasDao(): ExtrasDao
}

// The compiler generates the `actual` for each target.
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
