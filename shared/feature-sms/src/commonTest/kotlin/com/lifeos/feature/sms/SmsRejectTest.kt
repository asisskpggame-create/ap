package com.lifeos.feature.sms

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SmsRejectTest {
    // The legacy lists are repeated here ON PURPOSE: editing the rules must also mean editing this test.
    private val otpPhrases = listOf(
        "رمز پویا",
        "رمز یکبار مصرف",
        "کد فعالسازی",
        "کد ورود",
        "کد تایید",
        "otp",
        "رمز اینترنتی",
        "رمز دوم",
        "جشنواره",
        "برنده شدید",
        "تسهیلات ویژه",
        "افتتاح حساب شما با موفقیت",
        "رمز ایستا",
        "رمز عبور"
    )
    private val failedPhrases = listOf(
        "ناموفق",
        "تراکنش ناموفق",
        "عدم موفقیت",
        "لغو شد",
        "با خطا مواجه"
    )

    @Test
    fun everyOtpOrServicePhraseIsRejected() {
        for (phrase in otpPhrases) assertTrue(isOtpOrServiceSms("بانک ملت\n$phrase: ۱۲۳۴۵۶"), phrase)
    }

    @Test
    fun everyFailedPhraseIsRejected() {
        for (phrase in failedPhrases) assertTrue(isFailedTransactionSms("بانک ملی\n$phrase\nمبلغ: ۹۰۰,۰۰۰ ریال"), phrase)
    }

    @Test
    fun legacyRegression6Otp() { // from BankSmsEngineAuditTest "regression 6"
        assertTrue(isOtpOrServiceSms("بانک ملت\nرمز پویا: ۱۲۳۴۵۶\nمبلغ: ۵۰۰,۰۰۰ ریال"))
    }

    @Test
    fun legacyRegression6FailedTransaction() {
        val failed = "بانک ملی\nتراکنش ناموفق\nمبلغ: ۹۰۰,۰۰۰ ریال از حساب کسر نشد."
        assertTrue(isFailedTransactionSms(failed))
        assertFalse(isOtpOrServiceSms(failed)) // the two checks are independent
    }

    @Test
    fun otpMatchingIgnoresLetterCase() {
        for (text in listOf("Your OTP is 1234", "otp 1234", "Otp: 1234")) assertTrue(isOtpOrServiceSms(text), text)
    }

    @Test
    fun arabicKafAndYehAreFoldedBeforeMatching() {
        val arabicVariant = "\u0643\u062F \u062A\u0627\u064A\u064A\u062F: 1234" // kaf + "d tayid" written with Arabic kaf/yeh
        assertTrue(isOtpOrServiceSms(arabicVariant))
    }

    @Test
    fun ordinaryTransactionMessagesAreNotRejected() {
        val withdrawal = "بانک ملی\nبرداشت: ۵۰۰,۰۰۰ ریال\nمانده: ۲,۰۰۰,۰۰۰ ریال"
        val deposit = "واریز ۱,۲۰۰,۰۰۰ ریال به حساب شما"
        for (text in listOf(withdrawal, deposit)) {
            assertFalse(isOtpOrServiceSms(text), text)
            assertFalse(isFailedTransactionSms(text), text)
        }
    }

    @Test
    fun blankTextIsNotAMatch() {
        for (text in listOf("", "   ", "\n")) {
            assertFalse(isOtpOrServiceSms(text))
            assertFalse(isFailedTransactionSms(text))
        }
    }
}
