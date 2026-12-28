package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppResult

/** Every encrypted vault string starts with this marker; anything else is rejected as "unencrypted". */
object VaultRecordFormat {
    const val PREFIX = "vault:v1:"
}

/**
 * Encrypts vault text before it reaches the database or a backup (ROADMAP: plaintext in DB/backup/log is forbidden).
 *
 * - [purpose] is bound to the ciphertext (AES-GCM associated data), so a title cannot be swapped with a body:
 *   decrypting with another purpose fails.
 * - Results are [AppResult], never exceptions; failure messages never contain the plaintext or the key.
 * - Two encryptions of the same text must differ (random IV).
 *
 * The Android implementation is `AndroidKeystoreVaultCipher` (P5-2b). Any implementation must pass
 * `VaultCipherContract` (commonTest).
 */
interface VaultCipher {
    fun encrypt(plaintext: String, purpose: String): AppResult<String>
    fun decrypt(encoded: String, purpose: String): AppResult<String>
}
