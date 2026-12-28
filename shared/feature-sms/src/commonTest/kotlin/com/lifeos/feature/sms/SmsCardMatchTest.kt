package com.lifeos.feature.sms

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SmsCardMatchTest {
    private fun match(found: String?, vararg cards: String) = matchCard(cards.toList(), found) { it }

    @Test
    fun exactNumberPicksThatCard() = assertEquals("2222", match("2222", "1111", "2222"))

    @Test
    fun singleCardOfSenderNeedsNoMatchingNumber() {
        assertEquals("1111", match(null, "1111"))
        assertEquals("1111", match("9999", "1111"))
    }

    @Test
    fun severalCardsAreNeverGuessed() {
        assertNull(match(null, "1111", "2222"))
        assertNull(match("9999", "1111", "2222"))
    }

    @Test
    fun duplicateNumbersAreAmbiguous() = assertNull(match("1111", "1111", "1111"))

    @Test
    fun noCardsMeansNoMatch() = assertNull(match(null))
}
