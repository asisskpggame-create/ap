package com.example.personallifeos

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.personallifeos.data.local.AppDatabase
import com.example.personallifeos.util.VaultCrypto
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VaultMigrationDeviceTest {
    @Test fun legacyVaultDataIsPreservedAndEncrypted() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val config = SupportSQLiteOpenHelper.Configuration.builder(ctx)
            .callback(object : SupportSQLiteOpenHelper.Callback(9) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE vault_notes (id TEXT PRIMARY KEY NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, isEncrypted INTEGER NOT NULL)")
                    db.execSQL("INSERT INTO vault_notes VALUES ('migration-fixture', 'legacy title', 'legacy content', 1)")
                }
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }).build()
        FrameworkSQLiteOpenHelperFactory().create(config).use { helper ->
            val db = helper.writableDatabase
            db.beginTransaction()
            try {
                AppDatabase.MIGRATION_9_10.migrate(db)
                db.setTransactionSuccessful()
            } finally { db.endTransaction() }
            db.query("SELECT id, title, content, isEncrypted FROM vault_notes").use { row ->
                assertTrue(row.moveToFirst())
                assertEquals("migration-fixture", row.getString(0))
                assertNotEquals("legacy title", row.getString(1))
                assertNotEquals("legacy content", row.getString(2))
                assertEquals("legacy title", VaultCrypto.decrypt(row.getString(1), "migration-fixture:title"))
                assertEquals("legacy content", VaultCrypto.decrypt(row.getString(2), "migration-fixture:content"))
                assertEquals(1, row.getInt(3))
                assertFalse(row.moveToNext())
            }
        }
    }
}
