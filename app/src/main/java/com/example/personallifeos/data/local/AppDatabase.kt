package com.example.personallifeos.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File

@Database(
    entities = [
        TaskEntity::class,
        TopicEntity::class,
        ReminderEntity::class,
        HabitEntity::class,
        ExpenseEntity::class,
        DebtEntity::class,
        HealthLogEntity::class,
        VaultNoteEntity::class,
        BankConfigEntity::class,
        SmsProcessingHistoryEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun lifeOsDao(): LifeOsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private fun applyUniqueIdempotencyIndex(db: SupportSQLiteDatabase) {
            // 1. Sanitize empty or blank strings to NULL so they do not conflict in unique index
            safeExec(db, "UPDATE expenses SET idempotencyKey = NULL WHERE idempotencyKey IS NOT NULL AND (idempotencyKey = '' OR trim(idempotencyKey) = '')")
            // 2. Preserve transactions while clearing duplicate idempotency keys to ensure unique index creation succeeds
            safeExec(db, "UPDATE expenses SET idempotencyKey = NULL WHERE idempotencyKey IS NOT NULL AND rowid NOT IN (SELECT min(rowid) FROM expenses WHERE idempotencyKey IS NOT NULL GROUP BY idempotencyKey)")
            // 3. Create the UNIQUE index as required by Room
            safeExec(db, "CREATE UNIQUE INDEX IF NOT EXISTS `index_expenses_idempotencyKey` ON `expenses` (`idempotencyKey`)")
        }

        private fun migrateToVersion7(db: SupportSQLiteDatabase) {
            safeExec(db, "ALTER TABLE tasks ADD COLUMN topicId TEXT")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN description TEXT NOT NULL DEFAULT ''")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN status TEXT NOT NULL DEFAULT 'TODO'")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN subtasksSerialized TEXT NOT NULL DEFAULT ''")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN reminderTime TEXT")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN reminderEpochMillis INTEGER")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN reminderRepeatMode TEXT NOT NULL DEFAULT 'ONCE'")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN reminderBeforeMinutes INTEGER NOT NULL DEFAULT 0")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN isMajorMission INTEGER NOT NULL DEFAULT 0")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN completedAt TEXT")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN activityLogSerialized TEXT NOT NULL DEFAULT ''")
            safeExec(db, "ALTER TABLE tasks ADD COLUMN linkedDebtId TEXT")

            safeExec(db, "ALTER TABLE expenses ADD COLUMN accountName TEXT DEFAULT 'حساب پیش‌فرض'")
            safeExec(db, "ALTER TABLE expenses ADD COLUMN idempotencyKey TEXT")
            safeExec(db, "ALTER TABLE expenses ADD COLUMN type TEXT NOT NULL DEFAULT 'EXPENSE'")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `topics` (
                    `id` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `iconEmoji` TEXT NOT NULL,
                    `colorHex` INTEGER NOT NULL,
                    `startDate` TEXT NOT NULL,
                    `endDate` TEXT,
                    `priority` TEXT NOT NULL,
                    `tagOrCategory` TEXT NOT NULL,
                    `isActive` INTEGER NOT NULL,
                    `isArchived` INTEGER NOT NULL,
                    `reminderEnabled` INTEGER NOT NULL,
                    `reminderTime` TEXT,
                    `topicNote` TEXT NOT NULL,
                    `createdAt` TEXT NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `reminders` (
                    `id` TEXT NOT NULL,
                    `entityType` TEXT NOT NULL,
                    `entityId` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `triggerTime` TEXT NOT NULL,
                    `isSnoozed` INTEGER NOT NULL,
                    `isCompleted` INTEGER NOT NULL,
                    `sensitiveAmountToman` INTEGER,
                    `topicId` TEXT,
                    `topicTitle` TEXT,
                    `repeatMode` TEXT NOT NULL,
                    `snoozeIntervalMinutes` INTEGER NOT NULL,
                    `triggerEpochMillis` INTEGER,
                    `isEnabled` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }

        private fun migrateToVersion8(db: SupportSQLiteDatabase) {
            migrateToVersion7(db)
            applyUniqueIdempotencyIndex(db)
        }

        private fun createBankConfigsAndHistoryTables(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `bank_configs` (
                    `bankNameKey` TEXT NOT NULL,
                    `senderNumber` TEXT NOT NULL,
                    `requireSenderMatch` INTEGER NOT NULL,
                    `customBankName` TEXT,
                    `isEnabled` INTEGER NOT NULL,
                    `verifiedTemplateKeysSerialized` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    `verificationEvidence` TEXT,
                    PRIMARY KEY(`bankNameKey`)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sms_processing_history` (
                    `id` TEXT NOT NULL,
                    `timestampMillis` INTEGER NOT NULL,
                    `receivedTimeFa` TEXT NOT NULL,
                    `senderAddress` TEXT NOT NULL,
                    `senderSource` TEXT NOT NULL,
                    `detectedBank` TEXT NOT NULL,
                    `bankFaName` TEXT NOT NULL,
                    `transactionDirection` TEXT NOT NULL,
                    `rawExtractedAmount` INTEGER NOT NULL,
                    `finalAmountToman` INTEGER NOT NULL,
                    `detectedCurrency` TEXT NOT NULL,
                    `templateId` TEXT NOT NULL,
                    `templateVersion` INTEGER NOT NULL,
                    `verificationStatus` TEXT NOT NULL,
                    `reviewReasonFa` TEXT,
                    `processingResult` TEXT NOT NULL,
                    `errorDetails` TEXT,
                    `idempotencyKey` TEXT NOT NULL,
                    `linkedExpenseId` TEXT,
                    `processingChannel` TEXT NOT NULL,
                    `maskedCardOrAccount` TEXT,
                    `trackingCode` TEXT,
                    `userConfirmedTimestamp` INTEGER,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            safeExec(db, "CREATE INDEX IF NOT EXISTS `index_sms_processing_history_idempotencyKey` ON `sms_processing_history` (`idempotencyKey`)")
            safeExec(db, "CREATE INDEX IF NOT EXISTS `index_sms_processing_history_timestampMillis` ON `sms_processing_history` (`timestampMillis`)")
        }

        private fun migrateToVersion9(db: SupportSQLiteDatabase) {
            migrateToVersion8(db)
            createBankConfigsAndHistoryTables(db)
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) = createBankConfigsAndHistoryTables(db)
        }

        val MIGRATION_7_9 = object : Migration(7, 9) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion9(db)
        }

        val MIGRATION_1_9 = object : Migration(1, 9) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion9(db)
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = applyUniqueIdempotencyIndex(db)
        }

        val MIGRATION_6_8 = object : Migration(6, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion8(db)
        }

        val MIGRATION_5_8 = object : Migration(5, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion8(db)
        }

        val MIGRATION_4_8 = object : Migration(4, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion8(db)
        }

        val MIGRATION_3_8 = object : Migration(3, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion8(db)
        }

        val MIGRATION_2_8 = object : Migration(2, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion8(db)
        }

        val MIGRATION_1_8 = object : Migration(1, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion8(db)
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_5_7 = object : Migration(5, 7) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_4_7 = object : Migration(4, 7) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_3_7 = object : Migration(3, 7) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_2_7 = object : Migration(2, 7) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_1_7 = object : Migration(1, 7) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_2_4 = object : Migration(2, 4) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_1_4 = object : Migration(1, 4) {
            override fun migrate(db: SupportSQLiteDatabase) = migrateToVersion7(db)
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Encrypt legacy plaintext before exposing any records to the UI.
                db.query("PRAGMA secure_delete = ON").use { it.moveToFirst() }
                val rows = mutableListOf<Triple<String, String, String>>()
                db.query("SELECT id, title, content FROM vault_notes").use { cursor ->
                    while (cursor.moveToNext()) rows.add(Triple(cursor.getString(0), cursor.getString(1), cursor.getString(2)))
                }
                for ((id, title, content) in rows) {
                    val encryptedTitle = com.example.personallifeos.util.VaultCrypto.encrypt(title, "$id:title")
                    val encryptedContent = com.example.personallifeos.util.VaultCrypto.encrypt(content, "$id:content")
                    db.execSQL("UPDATE vault_notes SET title = ?, content = ?, isEncrypted = 1 WHERE id = ?", arrayOf(encryptedTitle, encryptedContent, id))
                }
            }
        }

        private fun safeExec(db: SupportSQLiteDatabase, sql: String) {
            try {
                db.execSQL(sql)
            } catch (_: Exception) {
                // Column or table already exists
            }
        }

        private fun migrateLegacyDatabaseFileIfNeeded(context: Context) {
            try {
                val oldDbFile = context.getDatabasePath("personal_life_os_cache.db")
                val newDbFile = context.getDatabasePath("personal_life_os.db")
                if (oldDbFile.exists() && !newDbFile.exists()) {
                    newDbFile.parentFile?.mkdirs()
                    oldDbFile.copyTo(newDbFile, overwrite = true)

                    val oldWal = File(oldDbFile.parentFile, "personal_life_os_cache.db-wal")
                    val newWal = File(newDbFile.parentFile, "personal_life_os.db-wal")
                    if (oldWal.exists()) oldWal.copyTo(newWal, overwrite = true)

                    val oldShm = File(oldDbFile.parentFile, "personal_life_os_cache.db-shm")
                    val newShm = File(newDbFile.parentFile, "personal_life_os.db-shm")
                    if (oldShm.exists()) oldShm.copyTo(newShm, overwrite = true)

                    Log.i("AppDatabase", "Successfully migrated legacy personal_life_os_cache.db to personal_life_os.db")
                }
            } catch (e: Exception) {
                Log.e("AppDatabase", "Error migrating legacy database files: ${e.message}", e)
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                migrateLegacyDatabaseFileIfNeeded(context.applicationContext)
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "personal_life_os.db"
                )
                    .addMigrations(
                        MIGRATION_9_10,
                        MIGRATION_8_9,
                        MIGRATION_7_9,
                        MIGRATION_1_9,
                        MIGRATION_7_8,
                        MIGRATION_6_8,
                        MIGRATION_5_8,
                        MIGRATION_4_8,
                        MIGRATION_3_8,
                        MIGRATION_2_8,
                        MIGRATION_1_8,
                        MIGRATION_6_7,
                        MIGRATION_5_7,
                        MIGRATION_4_7,
                        MIGRATION_3_7,
                        MIGRATION_2_7,
                        MIGRATION_1_7,
                        MIGRATION_3_4,
                        MIGRATION_2_4,
                        MIGRATION_1_4
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

}
