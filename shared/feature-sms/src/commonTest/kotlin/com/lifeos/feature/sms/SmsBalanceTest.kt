package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SmsBalanceTest {
    private fun balance(text: String) = extractBalance(text)

    @Test
    fun legacyRegressionsTakeTheBalanceNotTheAmount() {
        assertEquals(Money(9_100_000), balance("بانک ملت\nحساب ۶۱۰۴۳۳******۱۲۳۴\nمبلغ: ۸۵۰,۰۰۰ ریال\nمانده: ۹,۱۰۰,۰۰۰ ریال\nتاریخ: ۱۴۰۳/۰۹/۱۸"))
        assertEquals(Money(15_000_000), balance("بانک ملت • برداشت از ۶۱۰۴۳۳******۱۲۳۴ مبلغ ۲۵۰,۰۰۰ ریال مانده: ۱۵,۰۰۰,۰۰۰ ریال کد پیگیری: ۹۸۲۳۴۱"))
        assertEquals(Money(18_000_000), balance("واریز: ۲,۵۰۰,۰۰۰ ریال\nمانده: ۱۸,۰۰۰,۰۰۰ ریال\nپیگیری: ۵۵۴۴۳۳"))
    }

    @Test
    fun refahFormatIsRialAndNeedsTheR() { // D-45
        assertEquals(Money(5_000_000), balance("برداشت1,960,000R\nبمانده5,000,000R"))
        assertEquals(Money(5_000_000), balance("واریز1,960,000r\nبمانده 5,000,000 r"))
        assertEquals(Money(50_000_000), balance("بمانده 5,000,000 تومان")) // no R: the unit word decides (legacy: rials)
        assertNull(balance("بمانده5,000,000")) // no R and no unit anywhere (legacy guessed rials)
    }

    @Test
    fun unitComesFromTheNumberThenFromTheMessageElseNull() { // D-45
        assertEquals(Money(9_000_000), balance("مانده: ۹۰۰,۰۰۰ تومان"))
        assertEquals(Money(9_000_000), balance("مانده: ۹,۰۰۰,۰۰۰ ریال"))
        assertEquals(Money(90_000_000), balance("برداشت: 50,000 تومان\nمانده: 9,000,000")) // unit from elsewhere
        assertEquals(Money(1_000_000), balance("واریز: 120,000 ریال\nمانده: 1,000,000"))
        assertNull(balance("مانده: 9,000,000")) // no unit anywhere (legacy guessed rials)
    }

    @Test
    fun otherBalanceWordsAndArabicLetters() {
        assertEquals(Money(500_000), balance("موجودی: 500,000 ریال"))
        assertEquals(Money(2_000_000), balance("مانده حساب: ۲,۰۰۰,۰۰۰ ریال"))
        assertEquals(Money(500_000), balance("موجود\u064A: ۵۰۰,۰۰۰ ریال")) // Arabic yeh is folded
        assertEquals(Money(9_100_000), balance("مانده: ٩,١٠٠,٠٠٠ ریال")) // Arabic-Indic digits
    }

    @Test
    fun zeroIsARealBalanceButMissingIsNull() {
        assertEquals(Money(0), balance("مانده: 0 ریال"))
        assertNull(balance(""))
        assertNull(balance("برداشت: ۵۰,۰۰۰ تومان"))
        assertNull(balance("سلام، حالتون چطوره؟"))
    }

    @Test
    fun aDateOrBrokenNumberAfterTheWordIsNotABalance() { // D-45; the legacy pattern read 1403 here
        assertNull(balance("برداشت: 50,000 ریال\nمانده: 1403/09/18"))
        assertNull(balance("برداشت: 50,000 ریال\nمانده: 1403-09-18"))
        assertNull(balance("برداشت: 50,000 ریال\nمانده: 9,100,0000"))
        assertEquals(Money(2_000_000), balance("مانده 1403/09/18\nمانده: 2,000,000 ریال")) // a later clean balance is found
    }

    @Test
    fun slashAndDotThousandsAreAccepted() { // D-45; the legacy pattern read 1 here
        assertEquals(Money(1_250_000), balance("مانده: 1/250/000 ریال"))
        assertEquals(Money(1_250_000), balance("مانده: 1.250.000 ریال"))
    }

    @Test
    fun tooBigForALongIsNullNotAWrongNumber() {
        assertNull(balance("مانده: 99999999999999999999 ریال"))
        assertEquals(Money(Long.MAX_VALUE), balance("مانده: 9223372036854775807 ریال"))
        assertEquals(Money(9_223_372_036_854_775_800), balance("مانده: 922337203685477580 تومان"))
        assertNull(balance("مانده: 922337203685477581 تومان"))
        assertNull(balance("بمانده99999999999999999999R"))
    }
}
