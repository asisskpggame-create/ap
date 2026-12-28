package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class IdempotencyKeysTest {
    @Test
    fun sha256KnownVectors() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", IdempotencyKeys.sha256Hex("abc"))
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", IdempotencyKeys.sha256Hex(""))
    }

    @Test
    fun sha256IsLowercaseHexOf64Chars() {
        val h = IdempotencyKeys.sha256Hex("بانک ملی")
        assertEquals(64, h.length)
        assertEquals(h.lowercase(), h)
        IdempotencyKey(h) // valid by construction
    }

    private fun key(
        bank: String = "SAMAN",
        direction: String = "WITHDRAWAL",
        amount: Long = 100_000,
        card: String? = "9876",
        ref: String = "11",
    ) = IdempotencyKeys.forSms(bank, direction, Money(amount), card, ref)

    @Test
    fun sameInputSameKey() = assertEquals(key(), key())

    @Test
    fun anyDifferenceChangesKey() {
        val base = key()
        assertNotEquals(base, key(amount = 200_000))
        assertNotEquals(base, key(card = "5432"))
        assertNotEquals(base, key(card = null))
        assertNotEquals(base, key(ref = "12"))
        assertNotEquals(base, key(bank = "MELLI"))
        assertNotEquals(base, key(direction = "DEPOSIT"))
    }

    @Test
    fun blankPartsAreRejected() {
        assertFailsWith<IllegalArgumentException> { key(bank = " ") }
        assertFailsWith<IllegalArgumentException> { key(direction = "") }
        assertFailsWith<IllegalArgumentException> { key(ref = "  ") }
    }
}
