package com.lifeos.core.data

import com.lifeos.core.data.backup.BackupFile
import java.io.ByteArrayOutputStream
import java.io.InputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream

class ArchiveTooLarge : IllegalArgumentException()

internal class LimitedBuffer(private val limit: Int) : ByteArrayOutputStream() {
    override fun write(bytes: ByteArray, off: Int, len: Int) {
        if (len > limit - count) throw ArchiveTooLarge()
        super.write(bytes, off, len)
    }

    override fun write(b: Int) {
        if (count >= limit) throw ArchiveTooLarge()
        super.write(b)
    }

    override fun close() { buf.fill(0) }
}

/** Format 1 binds the KDF, purpose and container version to the authentication tag. */
@OptIn(ExperimentalSerializationApi::class)
internal object SecureArchive {
    const val MAX_BYTES = 8 * 1024 * 1024
    private const val OVERHEAD = 5 + 16 + 12 + 16
    private val context = "LifeOS/LOSB/1/PBKDF2-SHA256/600000/AES256-GCM".encodeToByteArray()

    private fun cipher(mode: Int, password: CharArray, salt: ByteArray, iv: ByteArray): Cipher {
        require(password.size >= 12)
        val raw = PasswordKeys.derive(password, salt)
        return try {
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(mode, SecretKeySpec(raw, "AES"), GCMParameterSpec(128, iv))
                updateAAD(context)
            }
        } finally { raw.fill(0) }
    }

    fun encrypt(data: StorageSnapshot, password: CharArray): ByteArray {
        data.validatePortable()
        val salt = PasswordKeys.randomBytes(BackupFile.SALT_SIZE)
        val iv = PasswordKeys.randomBytes(BackupFile.IV_SIZE)
        val plain = LimitedBuffer(MAX_BYTES - OVERHEAD).use {
            Json.encodeToStream(data, it)
            it.toByteArray()
        }
        return try {
            val encrypted = cipher(Cipher.ENCRYPT_MODE, password, salt, iv).doFinal(plain)
            BackupFile(BackupFile.CURRENT_VERSION, salt, iv, encrypted).encode()
        } finally { plain.fill(0) }
    }

    fun decrypt(input: InputStream, password: CharArray): StorageSnapshot {
        val file = LimitedBuffer(MAX_BYTES).use {
            input.copyTo(it)
            requireNotNull(BackupFile.decode(it.toByteArray()).getOrNull())
        }
        require(file.ciphertext.size > 16)
        val plain = cipher(Cipher.DECRYPT_MODE, password, file.salt, file.iv).doFinal(file.ciphertext)
        return try {
            Json.decodeFromStream<StorageSnapshot>(plain.inputStream()).also { it.validatePortable() }
        } finally { plain.fill(0) }
    }
}
