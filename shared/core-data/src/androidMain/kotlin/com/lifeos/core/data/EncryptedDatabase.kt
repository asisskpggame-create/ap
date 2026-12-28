package com.lifeos.core.data

import android.content.Context
import android.util.AtomicFile
import android.util.Base64
import androidx.room3.Room
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lifeos.core.data.DeviceKeys.Purpose.DATABASE
import com.lifeos.core.data.migration.*
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver

private const val LEGACY = "life-os.db"
private const val SECURE = "life-os-secure.db"

private fun Context.databaseKey(): ByteArray {
    val file = AtomicFile(File(noBackupFilesDir, "storage.key"))
    if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) {
        val sealed = file.readFully()
        return DeviceKeys.open(DeviceKeys.decryptor(DATABASE, sealed), sealed).also { check(it.size == 44) }
    }
    check(!getDatabasePath(SECURE).exists())
    val random = PasswordKeys.randomBytes(32)
    val password = Base64.encode(random, Base64.NO_WRAP)
    random.fill(0)
    val sealed = DeviceKeys.seal(DeviceKeys.encryptor(DATABASE), password)
    val stream = file.startWrite()
    try {
        stream.write(sealed)
        file.finishWrite(stream)
    } catch (e: Exception) {
        file.failWrite(stream)
        throw e
    }
    check(file.readFully().contentEquals(sealed))
    return password
}

private fun Context.buildStore(name: String, driver: SQLiteDriver) =
    Room.databaseBuilder<AppDatabase>(context = this, name = name)
        .setDriver(driver)
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
        .build()

/** Called once by AndroidStorage on a worker. Never fall back to plaintext after a key error. */
internal fun Context.openEncryptedDatabase(): AppDatabase {
    System.loadLibrary("sqlcipher")
    // A wrong key must never trigger a destructive corruption handler.
    val driver = SQLCipherDriver(databaseKey(), null, { _, error -> throw error }, true)
    fun encrypted() = buildStore(SECURE, driver)
    if (!getDatabasePath(LEGACY).exists()) return encrypted()

    return runBlocking(Dispatchers.IO) {
        val old = buildStore(LEGACY, BundledSQLiteDriver())
        val data = try { old.snapshot() } finally { old.close() }
        val target = encrypted()
        try {
            // A crash just after commit leaves two copies. Only accept an identical destination.
            if (target.snapshot() != data) target.importRows(data)
        } finally { target.close() }
        val reopened = encrypted()
        try {
            check(reopened.snapshot() == data)
            check(deleteDatabase(LEGACY) && !getDatabasePath(LEGACY).exists())
            reopened
        } catch (e: Throwable) {
            reopened.close()
            throw e
        }
    }
}
