package com.lifeos.feature.sms

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class SmsDirectionTest {
    private fun dir(text: String) = detectDirection(text)

    @Test
    fun legacyRegression1AmbiguousTextIsUnknownNotExpense() {
        val sms = "بانک ملت\nحساب ۶۱۰۴۳۳******۱۲۳۴\nمبلغ: ۸۵۰,۰۰۰ ریال\nمانده: ۹,۱۰۰,۰۰۰ ریال\nتاریخ: ۱۴۰۳/۰۹/۱۸"
        assertEquals(SmsTransactionDirection.UNKNOWN, dir(sms))
    }

    @Test
    fun legacyRegression15BankSepahWithoutVerbIsUnknown() {
        assertEquals(SmsTransactionDirection.UNKNOWN, dir("بانک سپه • ردیف: ۱۲ • مبلغ: ۴۰۰,۰۰۰ ریال به حساب ۵۸۹۲۱۰"))
    }

    @Test
    fun legacyRegression14PolTransferIsTransferNotExpense() {
        val sms = "بلو • انتقال پل: مبلغ ۱,۵۰۰,۰۰۰ ریال به علیرضا یوسفی"
        assertEquals(SmsTransactionDirection.TRANSFER_POL, dir(sms))
    }

    @Test
    fun polMessageThatSaysDepositIsDeposit() {
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("انتقال پل\nواریز: ۲,۰۰۰,۰۰۰ ریال"))
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("۹۰۰,۰۰۰ ریال به حساب شما نشست انتقال پل"))
    }

    @Test
    fun payaAndCardTransfers() {
        assertEquals(SmsTransactionDirection.TRANSFER_PAYA, dir("انتقال پایا\nمبلغ: ۵,۰۰۰,۰۰۰ ریال"))
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("واریز پایا\nمبلغ: ۵,۰۰۰,۰۰۰ ریال"))
        assertEquals(SmsTransactionDirection.TRANSFER_CARD, dir("کارت به کارت\nمبلغ: ۵۰۰,۰۰۰ ریال"))
        assertEquals(SmsTransactionDirection.TRANSFER_CARD, dir("انتقال وجه ۵۰۰,۰۰۰ ریال"))
    }

    @Test
    fun legacyRegression12WithdrawalWordGivesWithdrawal() {
        val sms = "بانک ملت • برداشت از ۶۱۰۴۳۳******۱۲۳۴ مبلغ ۲۵۰,۰۰۰ ریال مانده: ۱۵,۰۰۰,۰۰۰ ریال کد پیگیری: ۹۸۲۳۴۱"
        assertEquals(SmsTransactionDirection.WITHDRAWAL, dir(sms))
    }

    @Test
    fun legacyRegression9DepositAndWithdrawalFromMelliSender() {
        assertEquals(
            SmsTransactionDirection.DEPOSIT,
            dir("واریز: ۲,۵۰۰,۰۰۰ ریال\nمانده: ۱۸,۰۰۰,۰۰۰ ریال\nپیگیری: ۵۵۴۴۳۳"),
        )
        assertEquals(
            SmsTransactionDirection.WITHDRAWAL,
            dir("بانک ملی ایران\nبرداشت: ۹۰۰,۰۰۰ ریال\nمانده: ۱۷,۱۰۰,۰۰۰ ریال"),
        )
    }

    @Test
    fun saderatSignedAmountDecidesDirection() {
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("۶۱۰۴۳۳۱۲۳۴۵۶۷۸۹۰\n۱,۶۹۸,۵۰۰+"))
        assertEquals(SmsTransactionDirection.WITHDRAWAL, dir("۶۱۰۴۳۳۱۲۳۴۵۶۷۸۹۰\n۲,۵۰۰,۰۰۰-"))
    }

    @Test
    fun dashInADateDoesNotTurnADepositIntoAnExpense() { // D-41; the legacy regex answered WITHDRAWAL here
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("واریز: ۵۰۰,۰۰۰ ریال\nتاریخ: 1403-09-18"))
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("واریز: ۵۰۰,۰۰۰ ریال\nتماس: 0912-123-4567"))
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("واریز: ۵۰۰,۰۰۰ ریال ,-"))
    }

    @Test
    fun cardTerminalPurchaseIsPurchaseNotPayaTransfer() { // D-41; "پایانه" contains "پایا"
        assertEquals(SmsTransactionDirection.PURCHASE, dir("خرید از پایانه فروشگاهی\nمبلغ: ۳۲۰,۰۰۰ ریال"))
        assertEquals(SmsTransactionDirection.PURCHASE, dir("پایانه فروشگاهی ۳۲۰,۰۰۰ ریال"))
        assertNotEquals(SmsTransactionDirection.TRANSFER_PAYA, dir("برداشت از پایانه"))
    }

    @Test
    fun depositAndWithdrawWordsTogetherFollowTheFirstHeaderVerb() {
        assertEquals(SmsTransactionDirection.DEPOSIT, dir("واریز مبلغ ۱۰۰,۰۰۰ ریال\nکسر کارمزد ۵,۰۰۰ ریال"))
        assertEquals(SmsTransactionDirection.WITHDRAWAL, dir("برداشت بابت واریز ۱۰۰,۰۰۰ ریال"))
    }

    @Test
    fun conflictWithoutAHeaderVerbIsUnknown() {
        // "افزایش" (deposit word) and "کسر" (withdraw word) but no header verb to break the tie.
        assertEquals(SmsTransactionDirection.UNKNOWN, dir("افزایش ۱۰۰ و کسر ۲۰۰"))
    }

    @Test
    fun arabicLettersAndDigitsAreNormalisedFirst() {
        assertEquals(SmsTransactionDirection.PURCHASE, dir("\u062E\u0631\u064A\u062F ٣٢٠,٠٠٠ ریال")) // خريد with Arabic yeh
    }

    @Test
    fun emptyAndUnrelatedTextAreUnknown() {
        assertEquals(SmsTransactionDirection.UNKNOWN, dir(""))
        assertEquals(SmsTransactionDirection.UNKNOWN, dir("سلام، حالتون چطوره؟"))
    }
}
