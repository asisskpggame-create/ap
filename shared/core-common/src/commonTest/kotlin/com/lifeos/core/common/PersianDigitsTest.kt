package com.lifeos.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class PersianDigitsTest {
    @Test
    fun normalizesPersianAndArabicIndicDigits() {
        assertEquals("0123456789", PersianDigits.normalize("۰۱۲۳۴۵۶۷۸۹"))
        assertEquals("0123456789", PersianDigits.normalize("٠١٢٣٤٥٦٧٨٩"))
        assertEquals("1405/09/27 ab", PersianDigits.normalize("۱۴۰۵/۰۹/۲۷ ab"))
    }

    @Test
    fun toPersianOnlyTouchesAsciiDigits() {
        assertEquals("۱۴۰۵/۰۹", PersianDigits.toPersian("1405/09"))
        assertEquals("abc ۱", PersianDigits.toPersian("abc 1"))
    }

    @Test
    fun roundTripIsLossless() {
        assertEquals("9876543210", PersianDigits.normalize(PersianDigits.toPersian("9876543210")))
    }
}
