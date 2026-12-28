package com.lifeos.feature.sms

import kotlin.test.Test
import kotlin.test.assertEquals

class SmsBankDetectTest {
    private fun bank(text: String) = detectBankFromText(text)

    @Test
    fun legacyRegression1And12MellatByName() {
        val ambiguous = "بانک ملت\nحساب ۶۱۰۴۳۳******۱۲۳۴\nمبلغ: ۸۵۰,۰۰۰ ریال\nمانده: ۹,۱۰۰,۰۰۰ ریال\nتاریخ: ۱۴۰۳/۰۹/۱۸"
        assertEquals(BankType.MELLAT, bank(ambiguous))
        val real = "بانک ملت • برداشت از ۶۱۰۴۳۳******۱۲۳۴ مبلغ ۲۵۰,۰۰۰ ریال مانده: ۱۵,۰۰۰,۰۰۰ ریال کد پیگیری: ۹۸۲۳۴۱"
        assertEquals(BankType.MELLAT, bank(real))
    }

    @Test
    fun cardPrefixWithPersianDigitsIsNormalisedFirst() {
        assertEquals(BankType.MELLAT, bank("کارت ۶۱۰۴۳۳******۱۲۳۴"))
    }

    @Test
    fun legacyRegression14PolTransferIsBlubankPol() {
        assertEquals(BankType.BLUBANK_POL, bank("بلو • انتقال پل: مبلغ ۱,۵۰۰,۰۰۰ ریال به علیرضا یوسفی"))
    }

    @Test
    fun legacyRegression15SepahByName() {
        assertEquals(BankType.SEPAH, bank("بانک سپه • ردیف: ۱۲ • مبلغ: ۴۰۰,۰۰۰ ریال به حساب ۵۸۹۲۱۰"))
    }

    @Test
    fun legacyRegression9NamelessMessageIsUnknownWithoutAConfiguredSender() { // the sender fallback is D-42
        assertEquals(BankType.UNKNOWN, bank("واریز: ۲,۵۰۰,۰۰۰ ریال\nمانده: ۱۸,۰۰۰,۰۰۰ ریال\nپیگیری: ۵۵۴۴۳۳"))
    }

    @Test
    fun legacyRegression9MelliByName() {
        assertEquals(BankType.MELLI, bank("بانک ملی ایران\nبرداشت: ۹۰۰,۰۰۰ ریال\nمانده: ۱۷,۱۰۰,۰۰۰ ریال"))
    }

    @Test
    fun blubankPhrases() {
        assertEquals(BankType.BLUBANK, bank("۹۰۰,۰۰۰ ریال از حساب شما پرید"))
        assertEquals(BankType.BLUBANK, bank("۹۰۰,۰۰۰ ریال به حساب شما نشست"))
        assertEquals(BankType.BLUBANK, bank("بلوبانک\nواریز ۵۰۰,۰۰۰ ریال"))
        assertEquals(BankType.BLUBANK, bank("بلو\nواریز ۵۰۰,۰۰۰ ریال")) // starts with "بلو" and has several lines
    }

    @Test
    fun refahByNameAndByBalanceMarker() {
        assertEquals(BankType.REFAH, bank("رفاه\nبرداشت1,960,000R"))
        assertEquals(BankType.REFAH, bank("برداشت1,960,000R\nبمانده5,000,000R"))
    }

    @Test
    fun vepodWinsOverPasargadAndSaderatSignedFormatIsDetected() {
        assertEquals(BankType.VEPOD, bank("ویپاد (پاسارگاد)\nواریز ۱۰۰,۰۰۰ ریال"))
        assertEquals(BankType.PASARGAD, bank("بانک پاسارگاد\nبرداشت ۱۰۰,۰۰۰ ریال"))
        assertEquals(BankType.SADERAT, bank("۶۱۰۴۳۳۱۲۳۴۵۶۷۸۹۰\n۱,۶۹۸,۵۰۰+"))
        assertEquals(BankType.SADERAT, bank("بانک صادرات\nبرداشت ۱۰۰,۰۰۰ ریال"))
    }

    @Test
    fun smallerBanksByNameOrCardPrefix() {
        assertEquals(BankType.KOSAR, bank("کارت ۵۰۵۸۰۱******۱۱۱۱"))
        assertEquals(BankType.NOOR, bank("موسسه اعتباری نور\nملی"))
        assertEquals(BankType.TEJARAT, bank("*بانک تجارت*\nبرداشت ۱۰۰,۰۰۰ ریال"))
        assertEquals(BankType.PARSIAN, bank("بانک پارسیان\nواریز ۱۰۰,۰۰۰ ریال"))
    }

    @Test
    fun emptyOrUnrelatedTextIsUnknownNeverCustom() {
        assertEquals(BankType.UNKNOWN, bank(""))
        assertEquals(BankType.UNKNOWN, bank("سلام، حالتون چطوره؟"))
    }
}
