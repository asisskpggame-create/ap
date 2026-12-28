package com.lifeos.core.data

import java.nio.ByteBuffer
import java.security.MessageDigest

class BadPassword : Exception()
class CoolingDown(val seconds: Long) : Exception()

/** Version 1. The entire record, including retry state, is sealed by Android Keystore. */
class LoginRecord private constructor(
    private val salt: ByteArray,
    private val verifier: ByteArray,
    private val attempts: Int,
    private val until: Long,
    val biometric: ByteArray,
) {
    fun withBiometric(value: ByteArray) = LoginRecord(salt, verifier, 0, 0, value)

    fun verify(password: CharArray, now: Long, persist: (LoginRecord) -> Unit) {
        val remaining = until - now
        if (remaining > 0 && attempts >= 5) {
            // A backwards clock adjustment must not lock the user out indefinitely.
            val wait = minOf(remaining, PasswordKeys.delayMillis(attempts))
            if (wait != remaining) persist(LoginRecord(salt, verifier, attempts, now + wait, biometric))
            throw CoolingDown((wait + 999) / 1000)
        }
        val candidate = PasswordKeys.derive(password, salt)
        val matches = MessageDigest.isEqual(candidate, verifier)
        candidate.fill(0)
        if (!matches) {
            val failures = (attempts + 1).coerceAtMost(10)
            val delay = PasswordKeys.delayMillis(failures)
            persist(LoginRecord(salt, verifier, failures, now + delay, biometric))
            if (delay > 0) throw CoolingDown(delay / 1000)
            throw BadPassword()
        }
        if (attempts > 0) persist(withBiometric(biometric))
    }

    fun encode(): ByteArray {
        require(biometric.isEmpty() || biometric.size == CHALLENGE_SIZE)
        return ByteBuffer.allocate(HEADER_SIZE + biometric.size)
            .put(salt).put(verifier).putInt(attempts).putLong(until).put(biometric).array()
    }

    companion object {
        private const val HEADER_SIZE = 16 + 32 + 4 + 8
        private const val CHALLENGE_SIZE = 12 + 32 + 16

        fun enroll(password: CharArray): LoginRecord {
            val salt = PasswordKeys.randomBytes(16)
            return LoginRecord(salt, PasswordKeys.derive(password, salt), 0, 0, byteArrayOf())
        }

        fun decode(raw: ByteArray): LoginRecord {
            require(raw.size == HEADER_SIZE || raw.size == HEADER_SIZE + CHALLENGE_SIZE)
            val buffer = ByteBuffer.wrap(raw)
            val salt = ByteArray(16).also { buffer.get(it) }
            val verifier = ByteArray(32).also { buffer.get(it) }
            val attempts = buffer.int
            require(attempts in 0..10)
            return LoginRecord(salt, verifier, attempts, buffer.long, ByteArray(buffer.remaining()).also { buffer.get(it) })
        }
    }
}
