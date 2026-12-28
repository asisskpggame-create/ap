package com.lifeos.core.data.backup

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class BackupFileTest {
    private val salt = ByteArray(BackupFile.SALT_SIZE) { it.toByte() }
    private val iv = ByteArray(BackupFile.IV_SIZE) { (100 + it).toByte() }
    private val cipher = byteArrayOf(1, 2, 3, -1, -128, 127)
    private fun file() = BackupFile(BackupFile.CURRENT_VERSION, salt, iv, cipher)

    private fun assertInvalid(bytes: ByteArray) {
        val failure = assertIs<AppResult.Failure>(BackupFile.decode(bytes))
        assertIs<AppError.Validation>(failure.error)
    }

    @Test
    fun encodeDecodeRoundTripKeepsEveryPart() {
        val decoded = BackupFile.decode(file().encode()).getOrNull()!!
        assertEquals(BackupFile.CURRENT_VERSION, decoded.version)
        assertContentEquals(salt, decoded.salt)
        assertContentEquals(iv, decoded.iv)
        assertContentEquals(cipher, decoded.ciphertext)
    }

    @Test
    fun layoutStartsWithMagicThenVersion() {
        val bytes = file().encode()
        assertContentEquals(byteArrayOf(0x4C, 0x4F, 0x53, 0x42), bytes.copyOfRange(0, 4))
        assertEquals(1, bytes[4].toInt())
        assertEquals(4 + 1 + BackupFile.SALT_SIZE + BackupFile.IV_SIZE + cipher.size, bytes.size)
    }

    @Test
    fun unknownVersionIsRejected() {
        for (v in listOf(0, 2, 255)) {
            val bytes = file().encode().also { it[4] = v.toByte() }
            assertInvalid(bytes)
        }
    }

    @Test
    fun wrongMagicTruncatedAndEmptyInputsAreRejected() {
        assertInvalid(file().encode().also { it[0] = 0 })
        assertInvalid(file().encode().copyOfRange(0, 20))
        assertInvalid(file().encode().copyOfRange(0, 4 + 1 + BackupFile.SALT_SIZE + BackupFile.IV_SIZE)) // no ciphertext
        assertInvalid(ByteArray(0))
    }

    @Test
    fun constructorRejectsBadSizes() {
        assertFailsWith<IllegalArgumentException> { BackupFile(1, ByteArray(3), iv, cipher) }
        assertFailsWith<IllegalArgumentException> { BackupFile(1, salt, ByteArray(3), cipher) }
        assertFailsWith<IllegalArgumentException> { BackupFile(1, salt, iv, ByteArray(0)) }
        assertFailsWith<IllegalArgumentException> { BackupFile(0, salt, iv, cipher) }
    }
}
