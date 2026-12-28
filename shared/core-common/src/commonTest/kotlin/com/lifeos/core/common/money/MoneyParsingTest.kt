package com.lifeos.core.common.money

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Parsing is exact: never Double, never silent rounding, never a silent zero for bad input. */
class MoneyParsingTest {

    private fun rials(text: String, unit: MoneyUnit): Long? = Money.parse(text, unit)?.amountMinor

    @Test
    fun parsesPlainIntegersInEachUnit() {
        assertEquals(1_234_567L, rials("1234567", MoneyUnit.RIAL))
        assertEquals(12_345_670L, rials("1234567", MoneyUnit.TOMAN))
        assertEquals(30_000L, rials("3", MoneyUnit.THOUSAND_TOMAN))
        assertEquals(20_000_000L, rials("2", MoneyUnit.MILLION_TOMAN))
        assertEquals(0L, rials("0", MoneyUnit.MILLION_TOMAN))
    }

    @Test
    fun acceptsPersianAndArabicDigitsAndSeparators() {
        assertEquals(12_345_670L, rials("۱۲۳۴۵۶۷", MoneyUnit.TOMAN))
        assertEquals(12_345_670L, rials("١٢٣٤٥٦٧", MoneyUnit.TOMAN))
        assertEquals(25_000_000L, rials("۲,۵۰۰,۰۰۰", MoneyUnit.TOMAN))
        assertEquals(25_000_000L, rials("۲٬۵۰۰٬۰۰۰", MoneyUnit.TOMAN)) // Arabic thousands separator
        assertEquals(25_000_000L, rials("  2 500 000  ", MoneyUnit.TOMAN))
        assertEquals(1_234L, rials("1,234", MoneyUnit.RIAL)) // comma is ALWAYS a thousands separator
    }

    @Test
    fun decimalsAreExactAndAcceptSlashAndArabicDecimalSeparator() {
        assertEquals(25_000_000L, rials("2.5", MoneyUnit.MILLION_TOMAN))
        assertEquals(25_000_000L, rials("2/5", MoneyUnit.MILLION_TOMAN)) // old project accepted '/' as decimal point
        assertEquals(25_000_000L, rials("۲٫۵", MoneyUnit.MILLION_TOMAN))
        assertEquals(25_000_000L, rials("2.50", MoneyUnit.MILLION_TOMAN)) // trailing zeros are fine
        assertEquals(5L, rials("0.5", MoneyUnit.TOMAN))
        assertEquals(1_000L, rials("0.0001", MoneyUnit.MILLION_TOMAN))
        assertEquals(100L, rials("0.00001", MoneyUnit.MILLION_TOMAN))
        assertEquals(15_000L, rials("1.5", MoneyUnit.THOUSAND_TOMAN))
    }

    @Test
    fun anythingFinerThanOneRialIsRejectedNotRounded() {
        assertNull(Money.parse("0.55", MoneyUnit.TOMAN)) // 5.5 rials
        assertNull(Money.parse("1.5", MoneyUnit.RIAL))
        assertEquals(10L, rials("0.000001", MoneyUnit.MILLION_TOMAN)) // one toman
        assertEquals(1L, rials("0.0000001", MoneyUnit.MILLION_TOMAN))
        assertNull(Money.parse("0.00000001", MoneyUnit.MILLION_TOMAN)) // 0.1 rial
        assertNull(Money.parse("1.00000001", MoneyUnit.MILLION_TOMAN)) // too many fraction digits
    }

    @Test
    fun invalidInputIsNullNeverZero() {
        for (bad in listOf("", "   ", "abc", "12abc", "1.2.3", ".5", "5.", "-5", "+5", "1e3", "۱۲ تومان", "--", "٫", "1405/09/27")) {
            assertNull(Money.parse(bad, MoneyUnit.TOMAN), "'$bad' must be null")
        }
    }

    @Test
    fun overflowIsNullNotWrapped() {
        assertEquals(Long.MAX_VALUE, rials("9223372036854775807", MoneyUnit.RIAL))
        assertNull(Money.parse("9223372036854775808", MoneyUnit.RIAL))
        assertEquals(9_223_372_036_854_775_800L, rials("922337203685477580", MoneyUnit.TOMAN))
        assertNull(Money.parse("922337203685477581", MoneyUnit.TOMAN)) // x10 overflows
        assertNull(Money.parse("99999999999999999999999", MoneyUnit.RIAL))
    }

    @Test
    fun parsedValueMatchesConstructedValue() {
        for (unit in MoneyUnit.entries) {
            for (v in listOf(0L, 1L, 25L, 999L, 1_000L, 54_321L)) {
                assertEquals(Money.of(v, unit), Money.parse(v.toString(), unit), "${unit.name} $v")
            }
        }
    }
}
