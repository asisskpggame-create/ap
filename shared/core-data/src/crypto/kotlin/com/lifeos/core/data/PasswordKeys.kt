package com.lifeos.core.data

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordKeys {
    private val random = SecureRandom()
    fun randomBytes(count: Int) = ByteArray(count).also(random::nextBytes)

    fun derive(password: CharArray, salt: ByteArray): ByteArray {
        require(password.size in 8..128 && password.any { !it.isWhitespace() })
        require(salt.size == 16)
        val spec = PBEKeySpec(password, salt, 600_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun delayMillis(failures: Int): Long =
        if (failures < 5) 0 else minOf(900_000L, 30_000L shl (failures - 5).coerceAtMost(5))
}
