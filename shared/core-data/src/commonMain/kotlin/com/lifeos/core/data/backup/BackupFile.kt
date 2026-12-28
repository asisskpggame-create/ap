package com.lifeos.core.data.backup

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult

/**
 * Container layout of an encrypted backup: `magic(4) | version(1) | salt(16) | iv(12) | ciphertext(rest)`.
 * This class only packs/unpacks bytes; it does NO crypto. [SALT_SIZE] and [IV_SIZE] are the usual PBKDF2-salt and
 * AES-GCM-nonce sizes; if the crypto step (P1-6d/e, library choice D-12) needs other sizes, change them HERE only.
 * [decode] never throws: any malformed or unknown-version input is a Validation failure with a fixed message.
 */
class BackupFile(
    val version: Int,
    val salt: ByteArray,
    val iv: ByteArray,
    val ciphertext: ByteArray,
) {
    init {
        require(version in 1..MAX_VERSION_BYTE) { "Backup file version out of range" }
        require(salt.size == SALT_SIZE) { "Salt must be $SALT_SIZE bytes" }
        require(iv.size == IV_SIZE) { "IV must be $IV_SIZE bytes" }
        require(ciphertext.isNotEmpty()) { "Ciphertext must not be empty" }
    }

    fun encode(): ByteArray = MAGIC + byteArrayOf(version.toByte()) + salt + iv + ciphertext

    companion object {
        const val CURRENT_VERSION = 1
        const val SALT_SIZE = 16
        const val IV_SIZE = 12
        private const val MAX_VERSION_BYTE = 255
        private val MAGIC = byteArrayOf(0x4C, 0x4F, 0x53, 0x42) // "LOSB"
        private const val HEADER_SIZE = 4 + 1 + SALT_SIZE + IV_SIZE

        fun decode(bytes: ByteArray): AppResult<BackupFile> {
            if (bytes.size <= HEADER_SIZE) return invalid("Backup file is too short")
            if (!bytes.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) return invalid("Not a backup file")
            val version = bytes[MAGIC.size].toInt() and 0xFF
            if (version != CURRENT_VERSION) return invalid("Unsupported backup file version")
            val saltStart = MAGIC.size + 1
            val ivStart = saltStart + SALT_SIZE
            return AppResult.Success(
                BackupFile(
                    version = version,
                    salt = bytes.copyOfRange(saltStart, ivStart),
                    iv = bytes.copyOfRange(ivStart, HEADER_SIZE),
                    ciphertext = bytes.copyOfRange(HEADER_SIZE, bytes.size),
                ),
            )
        }

        private fun invalid(message: String) = AppResult.Failure(AppError.Validation(message))
    }
}
