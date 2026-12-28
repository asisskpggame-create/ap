package com.lifeos.feature.vault

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM with a non-exportable Android Keystore key (P5-2b), ported from the legacy `VaultCrypto.kt`.
 * Record = PREFIX + Base64(IV[12] + ciphertext + tag[16]); [purpose] is the GCM associated data.
 *
 * - The key never leaves the Keystore and is never stored or logged; it is created on the first [encrypt].
 * - A missing key on [decrypt] (for example app data restored on another phone) is reported as
 *   [AppError.NotFound], never silently replaced by a new key, because a new key could not open old notes.
 * - Failure messages are fixed strings: no plaintext, no key material, no exception text.
 *
 * UNVERIFIED (D-25): written without a compiler or a device. The contract in `VaultCipherContract` must be run
 * against this class on a device (P5-2d, BLOCKED_DEVICE) before it protects real notes.
 */
class AndroidKeystoreVaultCipher(private val alias: String = DEFAULT_ALIAS) : VaultCipher {

    override fun encrypt(plaintext: String, purpose: String): AppResult<String> = try {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key(createIfMissing = true))
        cipher.updateAAD(purpose.toByteArray(Charsets.UTF_8))
        val payload = cipher.iv + cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        AppResult.Success(VaultRecordFormat.PREFIX + Base64.getEncoder().encodeToString(payload))
    } catch (e: GeneralSecurityException) {
        AppResult.Failure(AppError.Storage("Vault encryption failed"))
    }

    override fun decrypt(encoded: String, purpose: String): AppResult<String> {
        if (!encoded.startsWith(VaultRecordFormat.PREFIX)) {
            return AppResult.Failure(AppError.Validation("Unencrypted vault record"))
        }
        val payload = try {
            Base64.getDecoder().decode(encoded.removePrefix(VaultRecordFormat.PREFIX))
        } catch (e: IllegalArgumentException) {
            return AppResult.Failure(AppError.Validation("Invalid vault record"))
        }
        if (payload.size < IV_BYTES + TAG_BYTES) return AppResult.Failure(AppError.Validation("Invalid vault record"))

        return try {
            val secret = key(createIfMissing = false)
                ?: return AppResult.Failure(AppError.NotFound("Vault key is unavailable"))
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secret, GCMParameterSpec(TAG_BYTES * 8, payload, 0, IV_BYTES))
            cipher.updateAAD(purpose.toByteArray(Charsets.UTF_8))
            val plain = cipher.doFinal(payload, IV_BYTES, payload.size - IV_BYTES)
            AppResult.Success(String(plain, Charsets.UTF_8))
        } catch (e: GeneralSecurityException) { // includes a bad tag: wrong purpose or tampered data
            AppResult.Failure(AppError.Validation("Vault record could not be decrypted"))
        }
    }

    @Synchronized
    private fun key(createIfMissing: Boolean): SecretKey? {
        val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        if (!createIfMissing) return null
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val DEFAULT_ALIAS = "life_os_vault_v2" // new alias: the legacy key (…_v1) belongs to the old app
        const val KEYSTORE = "AndroidKeyStore" // exact provider name; case matters
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BYTES = 16
    }
}
