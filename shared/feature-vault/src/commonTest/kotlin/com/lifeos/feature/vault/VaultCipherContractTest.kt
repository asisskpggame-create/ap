package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** What EVERY [VaultCipher] must do. The real Android cipher runs this on a device (P5-2d, BLOCKED_DEVICE). */
abstract class VaultCipherContract {
    abstract fun newCipher(): VaultCipher

    private val text = "یادداشت محرمانه ۱۲۳ secret"

    private fun encrypted(cipher: VaultCipher, purpose: String = "note.body"): String =
        (cipher.encrypt(text, purpose) as AppResult.Success).value

    @Test
    fun roundTripReturnsTheSameText() {
        val cipher = newCipher()
        assertEquals(AppResult.Success(text), cipher.decrypt(encrypted(cipher), "note.body"))
        val empty = (cipher.encrypt("", "p") as AppResult.Success).value
        assertEquals(AppResult.Success(""), cipher.decrypt(empty, "p"))
    }

    @Test
    fun ciphertextHasTheMarkerAndNoPlaintext() {
        val encoded = encrypted(newCipher())
        assertTrue(encoded.startsWith(VaultRecordFormat.PREFIX))
        assertFalse(encoded.contains("secret"))
    }

    @Test
    fun sameTextEncryptsDifferentlyEachTime() {
        val cipher = newCipher()
        assertNotEquals(encrypted(cipher), encrypted(cipher))
    }

    @Test
    fun anotherPurposeCannotDecrypt() {
        val cipher = newCipher()
        assertIs<AppResult.Failure>(cipher.decrypt(encrypted(cipher, "note.title"), "note.body"))
    }

    @Test
    fun unencryptedTextIsRejected() {
        val failure = assertIs<AppResult.Failure>(newCipher().decrypt("just plain text", "note.body"))
        assertIs<AppError.Validation>(failure.error)
    }

    @Test
    fun tamperedCiphertextIsRejected() {
        val cipher = newCipher()
        val encoded = encrypted(cipher)
        val i = VaultRecordFormat.PREFIX.length + 24 // inside the ciphertext, after the 12-byte IV
        val flipped = encoded.substring(0, i) + (if (encoded[i] == 'A') 'B' else 'A') + encoded.substring(i + 1)
        assertIs<AppResult.Failure>(cipher.decrypt(flipped, "note.body"))
    }

    @Test
    fun failureMessagesNeverHoldThePlaintext() {
        val cipher = newCipher()
        val failure = assertIs<AppResult.Failure>(cipher.decrypt(encrypted(cipher, "a"), "b"))
        assertFalse(failure.error.message.contains("secret"))
    }
}

/**
 * NOT secure: a map-backed stand-in so the contract itself is checked on the JVM and so other modules can test
 * against a [VaultCipher] without a device. The ciphertext is only a lookup token.
 */
class FakeVaultCipher : VaultCipher {
    private val store = HashMap<String, Pair<String, String>>() // token -> (purpose, plaintext)
    private var counter = 0

    override fun encrypt(plaintext: String, purpose: String): AppResult<String> {
        val token = "fake-" + (++counter).toString().padStart(8, '0') + "-0123456789abcdef0123456789"
        store[token] = purpose to plaintext
        return AppResult.Success(VaultRecordFormat.PREFIX + token)
    }

    override fun decrypt(encoded: String, purpose: String): AppResult<String> {
        if (!encoded.startsWith(VaultRecordFormat.PREFIX)) return AppResult.Failure(AppError.Validation("Unencrypted vault record"))
        val entry = store[encoded.removePrefix(VaultRecordFormat.PREFIX)]
            ?: return AppResult.Failure(AppError.Validation("Invalid vault record"))
        if (entry.first != purpose) return AppResult.Failure(AppError.Validation("Vault record purpose mismatch"))
        return AppResult.Success(entry.second)
    }
}

class FakeVaultCipherContractTest : VaultCipherContract() {
    override fun newCipher(): VaultCipher = FakeVaultCipher()
}
