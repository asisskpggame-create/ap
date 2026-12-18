package com.example.personallifeos

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.personallifeos.util.VaultCrypto
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VaultCryptoDeviceTest {
    @Test fun encryptedVaultRecordsUseUniqueIvAndBindToPurpose() {
        val plaintext = "fixture-secret-only"
        val first = VaultCrypto.encrypt(plaintext, "instrumentation:title")
        val second = VaultCrypto.encrypt(plaintext, "instrumentation:title")
        assertNotEquals(first, second)
        assertFalse(first.contains(plaintext))
        assertEquals(plaintext, VaultCrypto.decrypt(first, "instrumentation:title"))
        assertTrue(runCatching { VaultCrypto.decrypt(first, "instrumentation:content") }.isFailure)
        assertTrue(runCatching { VaultCrypto.decrypt(plaintext, "instrumentation:title") }.isFailure)
    }
}
