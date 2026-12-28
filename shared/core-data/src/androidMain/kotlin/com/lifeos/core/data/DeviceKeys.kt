package com.lifeos.core.data

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Independent, non-exportable keys for the database, password verifier and biometric challenge. */
object DeviceKeys {
    private const val PROVIDER = "AndroidKeyStore"
    private val store by lazy { KeyStore.getInstance(PROVIDER).apply { load(null) } }

    enum class Purpose { DATABASE, LOGIN, BIOMETRIC, SMS }

    private val Purpose.alias get() = "lifeos.v1." + name

    @Synchronized
    fun exists(purpose: Purpose) = store.containsAlias(purpose.alias)

    @Synchronized
    fun removeBiometric() = store.deleteEntry(Purpose.BIOMETRIC.alias)

    @Synchronized
    private fun key(purpose: Purpose, create: Boolean): SecretKey {
        val existing = store.getKey(purpose.alias, null) as? SecretKey
        if (existing != null) return existing
        check(create)
        val spec = KeyGenParameterSpec.Builder(purpose.alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        if (purpose == Purpose.BIOMETRIC) {
            spec.setUserAuthenticationRequired(true)
            spec.setInvalidatedByBiometricEnrollment(true)
            if (Build.VERSION.SDK_INT >= 30) {
                spec.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
            }
        }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER).run {
            init(spec.build())
            generateKey()
        }
    }

    fun encryptor(purpose: Purpose) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        init(Cipher.ENCRYPT_MODE, key(purpose, create = true))
        check(iv.size == 12)
    }

    fun decryptor(purpose: Purpose, sealed: ByteArray) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        require(sealed.size > 28)
        init(Cipher.DECRYPT_MODE, key(purpose, create = false), GCMParameterSpec(128, sealed, 0, 12))
    }

    fun seal(cipher: Cipher, plain: ByteArray): ByteArray = cipher.iv + cipher.doFinal(plain)

    fun open(cipher: Cipher, sealed: ByteArray): ByteArray = cipher.doFinal(sealed, 12, sealed.size - 12)
}
