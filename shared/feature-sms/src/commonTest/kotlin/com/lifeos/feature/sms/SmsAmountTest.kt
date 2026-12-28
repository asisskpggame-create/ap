package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SmsAmountTest {
    private val rial = DetectedCurrencyUnit.RIAL
    private val toman = DetectedCurrencyUnit.TOMAN
    private val unknown = DetectedCurrencyUnit.UNKNOWN

    private fun amount(text: String) = extractAmount(text)

    @Test
    fun legacyRegression1AmountIsTheTransactionNotTheBalance() {
        val sms = "بانک ملت\nحساب ۶۱۰۴۳۳******۱۲۳۴\nمبلغ: ۸۵۰,۰۰۰ ریال\nمانده: ۹,۱۰۰,۰۰۰ ریال\nتاریخ: ۱۴۰۳/۰۹/۱۸"
        assertEquals(RawAmount(850_000, rial), amount(sms))
    }

    @Test
    fun legacyRegression12KeywordFollowedByPlainWordIsSkipped() {
        val sms = "بانک ملت • برداشت از ۶۱۰۴۳۳******۱۲۳۴ مبلغ ۲۵۰,۰۰۰ ریال مانده: ۱۵,۰۰۰,۰۰۰ ریال کد پیگیری: ۹۸۲۳۴۱"
        assertEquals(RawAmount(250_000, rial), amount(sms))
    }

    @Test
    fun legacyRegression9DepositAndRegression14And15() {
        assertEquals(
            RawAmount(2_500_000, rial),
            amount("واریز: ۲,۵۰۰,۰۰۰ ریال\nمانده: ۱۸,۰۰۰,۰۰۰ ریال\nپیگیری: ۵۵۴۴۳۳"),
        )
        assertEquals(RawAmount(1_500_000, rial), amount("بلو • انتقال پل: مبلغ ۱,۵۰۰,۰۰۰ ریال به علیرضا یوسفی"))
        assertEquals(RawAmount(400_000, rial), amount("بانک سپه • ردیف: ۱۲ • مبلغ: ۴۰۰,۰۰۰ ریال به حساب ۵۸۹۲۱۰"))
    }

    @Test
    fun saderatSignedFormatIsRial() {
        assertEquals(RawAmount(1_698_500, rial), amount("۶۱۰۴۳۳۱۲۳۴۵۶۷۸۹۰\n۱,۶۹۸,۵۰۰+"))
        assertEquals(RawAmount(2_500_000, rial), amount("۶۱۰۴۳۳۱۲۳۴۵۶۷۸۹۰\n۲,۵۰۰,۰۰۰-"))
    }

    @Test
    fun refahFormatIsRial() {
        assertEquals(RawAmount(1_960_000, rial), amount("برداشت1,960,000R\nبمانده5,000,000R"))
        assertEquals(RawAmount(1_960_000, rial), amount("واریز1,960,000r"))
    }

    @Test
    fun bluFormatKeepsTheUnitTheMessageWrote() {
        assertEquals(RawAmount(900_000, rial), amount("۹۰۰,۰۰۰ ریال از حساب شما پرید"))
        assertEquals(RawAmount(900_000, toman), amount("900,000 تومان به حساب شما نشست"))
        assertEquals(RawAmount(900_000, unknown), amount("900,000 از حساب شما پرید"))
    }

    @Test
    fun standardFormatUnitFromWordFromElsewhereOrUnknown() {
        assertEquals(RawAmount(50_000, toman), amount("برداشت: ۵۰,۰۰۰ تومان"))
        assertEquals(RawAmount(120_000, rial), amount("واریز: 120,000\nمانده: 1,000,000 ریال")) // unit from elsewhere
        assertEquals(RawAmount(120_000, unknown), amount("واریز: 120,000")) // no unit anywhere
        assertEquals(RawAmount(1_250_000, rial), amount("مبلغ: 1/250/000 ریال"))
    }

    @Test
    fun arabicIndicDigitsAreNormalised() {
        assertEquals(RawAmount(500_000, rial), amount("برداشت: ٥٠٠,٠٠٠ ریال"))
    }

    @Test
    fun lastResortSkipsTheBalanceAndFindsTheTransaction() {
        assertEquals(RawAmount(2_000_000, rial), amount("تراکنش ۲,۰۰۰,۰۰۰ ریال"))
        assertEquals(RawAmount(2_000_000, rial), amount("مانده: ۹,۰۰۰,۰۰۰ ریال\nتراکنش ۲,۰۰۰,۰۰۰ ریال"))
        assertNull(amount("مانده: ۹,۰۰۰,۰۰۰ ریال")) // the only number is a balance
    }

    @Test
    fun amountEqualToTheBalanceIsStillFoundByItsOwnPosition() { // D-41; the legacy search returned 0 here
        assertEquals(RawAmount(1_000_000, rial), amount("مانده: 1,000,000 ریال\nتراکنش 1,000,000 ریال"))
    }

    @Test
    fun dashInADateIsNotTakenForASignedAmount() { // D-41; the legacy pattern answered 1403 rials here
        assertEquals(RawAmount(500_000, rial), amount("برداشت: ۵۰۰,۰۰۰ ریال\nتاریخ: 1403-09-18"))
        assertEquals(RawAmount(120_000, toman), amount("واریز: 120,000 تومان\nتلفن 0912-123-4567"))
    }

    @Test
    fun notFoundZeroAndTooBigAreNullNeverZero() {
        assertNull(amount(""))
        assertNull(amount("سلام، حالتون چطوره؟"))
        assertNull(amount("مبلغ: 0 ریال"))
        assertNull(amount("برداشت: 99999999999999999999 ریال"))
    }

    @Test
    fun rawAmountRejectsZeroAndNegative() {
        assertFailsWith<IllegalArgumentException> { RawAmount(0, rial) }
        assertFailsWith<IllegalArgumentException> { RawAmount(-5, toman) }
    }

    @Test
    fun toMoneyConvertsRialAndTomanToRials() { // P2-1g
        assertEquals(Money(850_000), RawAmount(850_000, rial).toMoney())
        assertEquals(Money(850_000), RawAmount(85_000, toman).toMoney())
        assertEquals(Money(10), RawAmount(1, toman).toMoney())
    }

    @Test
    fun toMoneyOfAnUnknownUnitIsNullNeverAGuess() {
        assertNull(RawAmount(900_000, unknown).toMoney())
        assertNull(RawAmount(1, unknown).toMoney())
    }

    @Test
    fun toMoneyIsNullWhenTheRialAmountDoesNotFitInALong() {
        assertEquals(Money(Long.MAX_VALUE), RawAmount(Long.MAX_VALUE, rial).toMoney())
        assertEquals(Money(9_223_372_036_854_775_800), RawAmount(922_337_203_685_477_580, toman).toMoney())
        assertNull(RawAmount(922_337_203_685_477_581, toman).toMoney())
        assertNull(RawAmount(Long.MAX_VALUE, toman).toMoney())
    }

    @Test
    fun textToRawAmountToMoneyEndToEnd() {
        assertEquals(Money(500_000), extractAmount("برداشت: ۵۰,۰۰۰ تومان")?.toMoney())
        assertEquals(Money(850_000), extractAmount("مبلغ: ۸۵۰,۰۰۰ ریال\nمانده: ۹,۱۰۰,۰۰۰ ریال")?.toMoney())
        assertNull(extractAmount("واریز: 120,000")?.toMoney()) // no unit anywhere: needs review, not a guess
    }
}
