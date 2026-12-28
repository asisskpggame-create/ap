package com.lifeos.core.common.money

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MoneyTest {

    // ---- unit table: the only place conversion factors are asserted literally ----
    @Test
    fun unitFactorsAreExactlyWhatTheyAreCalled() {
        assertEquals(1L, MoneyUnit.RIAL.rialsPerUnit)
        assertEquals(10L, MoneyUnit.TOMAN.rialsPerUnit)
        assertEquals(10_000L, MoneyUnit.THOUSAND_TOMAN.rialsPerUnit)
        assertEquals(10_000_000L, MoneyUnit.MILLION_TOMAN.rialsPerUnit)
        // Relationships between units (a x1000 mistake breaks these immediately).
        assertEquals(1_000L * MoneyUnit.TOMAN.rialsPerUnit, MoneyUnit.THOUSAND_TOMAN.rialsPerUnit)
        assertEquals(1_000L * MoneyUnit.THOUSAND_TOMAN.rialsPerUnit, MoneyUnit.MILLION_TOMAN.rialsPerUnit)
    }

    @Test
    fun oneOfEachUnitInRialsAndToman() {
        assertEquals(10L, Money.of(1, MoneyUnit.TOMAN).amountMinor)
        assertEquals(10_000L, Money.of(1, MoneyUnit.THOUSAND_TOMAN).amountMinor)
        assertEquals(10_000_000L, Money.of(1, MoneyUnit.MILLION_TOMAN).amountMinor)
        assertEquals(1_000L, Money.of(1, MoneyUnit.THOUSAND_TOMAN).exactIn(MoneyUnit.TOMAN))
        assertEquals(1_000_000L, Money.of(1, MoneyUnit.MILLION_TOMAN).exactIn(MoneyUnit.TOMAN))
        assertEquals(1_000L, Money.of(1, MoneyUnit.MILLION_TOMAN).exactIn(MoneyUnit.THOUSAND_TOMAN))
    }

    @Test
    fun conversionRoundTripsForEveryUnitAndNeverDriftsByAThousand() {
        for (unit in MoneyUnit.entries) {
            for (v in listOf(0L, 1L, 7L, 999L, 1_000L, 1_001L, 123_456L)) {
                val money = Money.of(v, unit)
                assertEquals(v, money.exactIn(unit), "round-trip $v ${unit.name}")
                assertEquals(v * unit.rialsPerUnit, money.amountMinor)
                // Cross-check through toman: must equal v * (rials-per-unit / 10), never off by 10^3.
                if (unit != MoneyUnit.RIAL) {
                    assertEquals(v * (unit.rialsPerUnit / 10), money.exactIn(MoneyUnit.TOMAN))
                }
            }
        }
    }

    // ---- rounding (documented: DOWN = toward zero, HALF_UP = ties away from zero) ----
    @Test
    fun exactInReturnsNullWhenNotWhole() {
        assertEquals(1L, Money(10).exactIn(MoneyUnit.TOMAN))
        assertNull(Money(15).exactIn(MoneyUnit.TOMAN))
        assertNull(Money(-15).exactIn(MoneyUnit.TOMAN))
        assertEquals(15L, Money(15).exactIn(MoneyUnit.RIAL))
    }

    @Test
    fun halfUpRoundsTiesAwayFromZeroSymmetrically() {
        val cases = listOf(14L to 1L, 15L to 2L, 5L to 1L, 4L to 0L, 0L to 0L, -4L to 0L, -5L to -1L, -14L to -1L, -15L to -2L)
        for ((rials, expectedToman) in cases) {
            assertEquals(expectedToman, Money(rials).roundedIn(MoneyUnit.TOMAN, MoneyRounding.HALF_UP), "HALF_UP $rials")
            // HALF_UP is the default.
            assertEquals(expectedToman, Money(rials).roundedIn(MoneyUnit.TOMAN), "default $rials")
        }
    }

    @Test
    fun downTruncatesTowardZero() {
        assertEquals(1L, Money(19).roundedIn(MoneyUnit.TOMAN, MoneyRounding.DOWN))
        assertEquals(-1L, Money(-19).roundedIn(MoneyUnit.TOMAN, MoneyRounding.DOWN))
        assertEquals(0L, Money(9).roundedIn(MoneyUnit.TOMAN, MoneyRounding.DOWN))
    }

    @Test
    fun roundingAcrossLargerUnits() {
        assertEquals(1L, Money(5_000).roundedIn(MoneyUnit.THOUSAND_TOMAN)) // 0.5 -> 1
        assertEquals(0L, Money(4_999).roundedIn(MoneyUnit.THOUSAND_TOMAN))
        assertEquals(3L, Money(25_000_000).roundedIn(MoneyUnit.MILLION_TOMAN)) // 2.5 -> 3
        assertEquals(2L, Money(24_999_999).roundedIn(MoneyUnit.MILLION_TOMAN))
        assertEquals(2L, Money(25_000_000).roundedIn(MoneyUnit.MILLION_TOMAN, MoneyRounding.DOWN))
    }

    @Test
    fun roundingHandlesLongExtremesWithoutOverflow() {
        assertEquals(Long.MAX_VALUE / 10 + 1, Money(Long.MAX_VALUE).roundedIn(MoneyUnit.TOMAN)) // ...807 -> .808/10 rounds up
        assertEquals(Long.MIN_VALUE / 10 - 1, Money(Long.MIN_VALUE).roundedIn(MoneyUnit.TOMAN)) // ...808 -> away from zero
        assertEquals(Long.MAX_VALUE, Money(Long.MAX_VALUE).roundedIn(MoneyUnit.RIAL))
    }

    // ---- construction overflow ----
    @Test
    fun ofThrowsOnOverflowInsteadOfWrapping() {
        assertFailsWith<ArithmeticException> { Money.of(Long.MAX_VALUE, MoneyUnit.TOMAN) }
        assertFailsWith<ArithmeticException> { Money.of(Long.MIN_VALUE, MoneyUnit.TOMAN) }
        assertEquals(Long.MAX_VALUE, Money.of(Long.MAX_VALUE, MoneyUnit.RIAL).amountMinor)
        assertEquals(Long.MAX_VALUE / 10 * 10, Money.of(Long.MAX_VALUE / 10, MoneyUnit.TOMAN).amountMinor)
    }

    // ---- arithmetic ----
    @Test
    fun plusMinusAndNegate() {
        assertEquals(Money(150), Money(100) + Money(50))
        assertEquals(Money(-50), Money(100) - Money(150))
        assertEquals(Money(-7), -Money(7))
        assertEquals(Money.zero(), Money(5) - Money(5))
    }

    @Test
    fun arithmeticThrowsOnOverflow() {
        assertFailsWith<ArithmeticException> { Money(Long.MAX_VALUE) + Money(1) }
        assertFailsWith<ArithmeticException> { Money(Long.MIN_VALUE) + Money(-1) }
        assertFailsWith<ArithmeticException> { Money(Long.MIN_VALUE) - Money(1) }
        assertFailsWith<ArithmeticException> { Money(Long.MAX_VALUE) - Money(-1) }
        assertFailsWith<ArithmeticException> { -Money(Long.MIN_VALUE) }
        assertEquals(Money(Long.MAX_VALUE), Money(Long.MAX_VALUE - 1) + Money(1))
    }

    @Test
    fun signsAndComparison() {
        assertTrue(Money(0).isZero)
        assertTrue(Money(-1).isNegative)
        assertTrue(Money(1).isPositive)
        assertFalse(Money(0).isNegative || Money(0).isPositive)
        assertTrue(Money(1) < Money(2))
        assertTrue(Money(-2) < Money(-1))
        assertEquals(listOf(Money(-3), Money(0), Money(9)), listOf(Money(9), Money(-3), Money(0)).sorted())
    }

    @Test
    fun valueSemanticsAndDefaultCurrency() {
        assertEquals(Currency.IRR, Money(1).currency)
        assertEquals(Money(10, Currency.IRR), Money(10))
        assertEquals("IRR", Currency.IRR.code)
    }
}
