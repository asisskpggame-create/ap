package com.lifeos.core.common.money

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MoneyFormatTest {
    private fun toman(value: Long) = Money.of(value, MoneyUnit.TOMAN)

    @Test
    fun exactTomanFormattingKeepsFractionAndSign() {
        assertEquals("-۰٫۱", MoneyFormat.tomanDigits(Money(-1)))
        assertEquals("۰", MoneyFormat.tomanDigits(Money.zero()))
        assertEquals("۱۲۳٬۴۵۶٫۷", MoneyFormat.tomanDigits(Money(1_234_567)))
        assertEquals("-۹۲۲٬۳۳۷٬۲۰۳٬۶۸۵٬۴۷۷٬۵۸۰٫۸", MoneyFormat.tomanDigits(Money(Long.MIN_VALUE)))
    }

    @Test
    fun exactTomanEntryRoundTripsEvenAtTheLimit() {
        for (value in listOf(1L, 10L, 123_405L, Long.MAX_VALUE)) {
            val amount = Money(value)
            assertEquals(amount, Money.parse(MoneyFormat.tomanInput(amount), MoneyUnit.TOMAN))
            assertEquals(amount, Money.parse(MoneyFormat.tomanDigits(amount), MoneyUnit.TOMAN))
        }
    }

    @Test
    fun groupsThousandsWithPersianDigitsAndSeparator() {
        assertEquals("۱٬۲۳۴٬۵۶۷", MoneyFormat.digits(toman(1_234_567)))
    }

    @Test
    fun zeroAndSmallNumbersHaveNoSeparator() {
        assertEquals("۰", MoneyFormat.digits(Money.zero()))
        assertEquals("۹۹۹", MoneyFormat.digits(toman(999)))
    }

    @Test
    fun exactlyOneThousandGetsOneSeparator() {
        assertEquals("۱٬۰۰۰", MoneyFormat.digits(toman(1_000)))
    }

    @Test
    fun negativeKeepsItsSignInFrontAndIsNeverClampedToZero() {
        assertEquals("-۱٬۲۳۴٬۵۶۷", MoneyFormat.digits(Money(-12_345_670)))
    }

    @Test
    fun defaultUnitIsTomanAndRoundsHalfAwayFromZero() {
        assertEquals("۲", MoneyFormat.digits(Money(15)))
        assertEquals("-۲", MoneyFormat.digits(Money(-15)))
        assertEquals("۰", MoneyFormat.digits(Money(-4)))
    }

    @Test
    fun roundingModeAndUnitAreRespected() {
        assertEquals("۱", MoneyFormat.digits(Money(15), rounding = MoneyRounding.DOWN))
        assertEquals("۱٬۲۳۴", MoneyFormat.digits(Money(1_234), unit = MoneyUnit.RIAL))
        assertEquals("۱٬۰۰۰٬۰۰۰", MoneyFormat.digits(Money.of(1_000_000, MoneyUnit.MILLION_TOMAN), unit = MoneyUnit.MILLION_TOMAN))
    }

    @Test
    fun longMinValueDoesNotOverflow() {
        assertEquals("-۹٬۲۲۳٬۳۷۲٬۰۳۶٬۸۵۴٬۷۷۵٬۸۰۸", MoneyFormat.digits(Money(Long.MIN_VALUE), unit = MoneyUnit.RIAL))
    }

    @Test
    fun outputContainsNoAsciiDigits() {
        val text = MoneyFormat.digits(toman(9_876_543_210))
        assertTrue(text.none { it in '0'..'9' })
    }
}
