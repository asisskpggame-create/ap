package com.lifeos.core.data

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.lifeos.core.data.migration.VAULT_NOTES_MIGRATION_SQL
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Checks only the SHAPE of the migration SQL on a real SQLite (column names, types, NOT NULL, primary key) and that
 * it is safe to run twice. It is NOT Room's migration test: that needs exported schemas (D-27).
 */
class VaultMigrationSqlTest {
    private data class Column(val name: String, val type: String, val notNull: Boolean, val pk: Boolean)

    @Test
    fun createsTheExpectedColumnsAndIsIdempotent() {
        val connection = BundledSQLiteDriver().open(":memory:")
        try {
            repeat(2) { VAULT_NOTES_MIGRATION_SQL.forEach { connection.execSQL(it) } }

            val columns = mutableListOf<Column>()
            val statement = connection.prepare("PRAGMA table_info(`vault_notes`)")
            try {
                while (statement.step()) {
                    columns += Column(statement.getText(1), statement.getText(2), statement.getLong(3) == 1L, statement.getLong(5) == 1L)
                }
            } finally {
                statement.close()
            }

            assertEquals(
                listOf(
                    Column("id", "TEXT", notNull = true, pk = true),
                    Column("encryptedTitle", "TEXT", notNull = true, pk = false),
                    Column("encryptedBody", "TEXT", notNull = true, pk = false),
                    Column("createdAtEpochMillis", "INTEGER", notNull = true, pk = false),
                    Column("updatedAtEpochMillis", "INTEGER", notNull = true, pk = false),
                ),
                columns,
            )
        } finally {
            connection.close()
        }
    }
}
