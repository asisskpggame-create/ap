package com.lifeos.core.data.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * v1 -> v2: adds the encrypted vault table (P5-2c). Only a new table, so no existing row is touched.
 * The SQL must stay identical to what Room generates for `VaultNoteEntity` (types, NOT NULL, primary key),
 * otherwise Room refuses to open a migrated database.
 */
val VAULT_NOTES_MIGRATION_SQL: List<String> = listOf(
    "CREATE TABLE IF NOT EXISTS `vault_notes` (" +
        "`id` TEXT NOT NULL, " +
        "`encryptedTitle` TEXT NOT NULL, " +
        "`encryptedBody` TEXT NOT NULL, " +
        "`createdAtEpochMillis` INTEGER NOT NULL, " +
        "`updatedAtEpochMillis` INTEGER NOT NULL, " +
        "PRIMARY KEY(`id`))",
)

val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        VAULT_NOTES_MIGRATION_SQL.forEach { connection.execSQL(it) }
    }
}

val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS calendar_events (" +
            "id TEXT NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(id))")
    }
}

val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // Bit zero is Saturday. Existing habits were daily.
        connection.execSQL("ALTER TABLE habits ADD COLUMN weekdayMask INTEGER NOT NULL DEFAULT 127")
        connection.execSQL("ALTER TABLE habits ADD COLUMN topicId TEXT")
    }
}

val MIGRATION_4_5: Migration = object : Migration(4, 5) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE topics ADD COLUMN parentId TEXT")
        connection.execSQL("ALTER TABLE topics ADD COLUMN isFolder INTEGER NOT NULL DEFAULT 0")
        connection.execSQL("ALTER TABLE topics ADD COLUMN blocksJson TEXT")
        connection.execSQL("ALTER TABLE tasks ADD COLUMN boardIndex INTEGER")
    }
}

val MIGRATION_6_7: Migration = object : Migration(6, 7) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE tasks ADD COLUMN customCategory TEXT")
        connection.execSQL("ALTER TABLE habits ADD COLUMN target INTEGER NOT NULL DEFAULT 1")
        connection.execSQL("ALTER TABLE habits ADD COLUMN unit TEXT NOT NULL DEFAULT 'بار'")
        connection.execSQL("CREATE TABLE topic_messages (id TEXT NOT NULL PRIMARY KEY, topicId TEXT NOT NULL, " +
            "sent INTEGER NOT NULL, kind TEXT NOT NULL, text TEXT NOT NULL, reply TEXT, pinned INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX index_topic_messages_topicId_sent ON topic_messages(topicId, sent)")
        connection.execSQL("CREATE TABLE topic_media (id TEXT NOT NULL PRIMARY KEY, encoded TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE habit_amounts (habitId TEXT NOT NULL, day TEXT NOT NULL, " +
            "amount INTEGER NOT NULL, PRIMARY KEY(habitId, day))")
    }
}

val MIGRATION_5_6: Migration = object : Migration(5, 6) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS workspace_journal (" +
            "seq INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, kind TEXT NOT NULL, owner TEXT NOT NULL, " +
            "savedAt INTEGER NOT NULL, label TEXT NOT NULL, payload TEXT NOT NULL, batch TEXT)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_workspace_journal_kind_owner_seq " +
            "ON workspace_journal (kind, owner, seq)")
    }
}
