package com.lifeos.core.data

import kotlin.test.*

class LoginRecordTest {
    private val password = "یک رمز طولانی و آزمایشی".toCharArray()
    private val wrong = "رمز ورود اشتباه".toCharArray()

    @Test fun retryStateSurvivesReloadAndResetsAfterSuccess() {
        var disk = LoginRecord.enroll(password).encode()
        fun verify(input: CharArray, now: Long) =
            LoginRecord.decode(disk).verify(input, now) { disk = it.encode() }
        repeat(4) { assertFailsWith<BadPassword> { verify(wrong, 1000) } }
        assertEquals(30, assertFailsWith<CoolingDown> { verify(wrong, 1000) }.seconds)
        assertEquals(1, assertFailsWith<CoolingDown> { verify(password, 30_999) }.seconds)
        verify(password, 31_000)
        assertFailsWith<BadPassword> { verify(wrong, 32_000) }
    }

    @Test fun passwordIsSaltedAndEnrollmentResetsBiometrics() {
        val challenge = PasswordKeys.randomBytes(60)
        val record = LoginRecord.enroll(password).withBiometric(challenge).encode()
        val loaded = LoginRecord.decode(record)
        assertContentEquals(challenge, loaded.biometric)
        loaded.verify(password, 1) { fail() }
        val fresh = LoginRecord.enroll(password)
        assertTrue(fresh.biometric.isEmpty())
        assertFalse(record.copyOf(48).contentEquals(fresh.encode().copyOf(48)))
    }

    @Test fun refusesTruncatedAndInvalidRecords() {
        for (length in listOf(0, 59, 61, 119, 121)) {
            assertFailsWith<IllegalArgumentException> { LoginRecord.decode(ByteArray(length)) }
        }
        assertFailsWith<IllegalArgumentException> { LoginRecord.decode(ByteArray(60) { -1 }) }
    }
}
