package com.lifeos.app.security

import android.net.Uri
import android.provider.DocumentsContract
import java.security.DigestOutputStream
import java.security.MessageDigest
import com.lifeos.app.LifeApplication

internal class UnverifiedWrite : Exception()

/** Only the user-selected content URI is used. The provider never receives cleartext. */
internal class BackupDocuments(private val app: LifeApplication) {
    private val resolver get() = app.contentResolver

    suspend fun export(uri: Uri, password: CharArray, excludeVault: Boolean) {
        val written = MessageDigest.getInstance("SHA-256")
        requireNotNull(resolver.openOutputStream(uri, "wt")).use { raw ->
            try {
                app.storage.backup(DigestOutputStream(raw, written), password, excludeVault)
            } catch (e: Exception) {
                // Do not leave a partial file behind. Some providers do not allow deletion.
                runCatching { DocumentsContract.deleteDocument(resolver, uri) }
                throw e
            }
        }
        try {
            val read = MessageDigest.getInstance("SHA-256")
            requireNotNull(resolver.openInputStream(uri)).use { stream ->
                val buffer = ByteArray(8192)
                while (true) {
                    val size = stream.read(buffer)
                    if (size < 0) break
                    read.update(buffer, 0, size)
                }
            }
            check(MessageDigest.isEqual(written.digest(), read.digest()))
        } catch (_: Exception) {
            throw UnverifiedWrite()
        }
    }

    /**
     * Removes the file the picker created when export is abandoned. A file with any content is kept.
     * Best effort: some providers do not allow reading or deletion (D-49).
     */
    fun discardIfEmpty(uri: Uri) {
        runCatching {
            val empty = resolver.openInputStream(uri)?.use { it.read() == -1 } == true
            if (empty) DocumentsContract.deleteDocument(resolver, uri)
        }
    }

    suspend fun restore(uri: Uri, password: CharArray) {
        requireNotNull(resolver.openInputStream(uri)).use { app.storage.restore(it, password) }
    }
}
