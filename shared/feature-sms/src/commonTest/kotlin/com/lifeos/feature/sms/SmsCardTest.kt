package com.lifeos.feature.sms

import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SmsCardTest {
    private fun cardLast4(text: String) = extractCardLastFour(text)

    /** The result must be accepted by `Account.cardLastFour` (exactly four ASCII digits); the constructor throws otherwise. */
    private fun assertFitsAccount(text: String) {
        val last4 = assertNotNull(cardLast4(text))
        Account(AccountId("a"), "x", AccountType.BANK_ACCOUNT, cardLastFour = last4)
    }

    @Test
    fun legacyRegressionsGiveOnlyTheLastFour() {
        assertEquals("1234", cardLast4("بانک ملت\nحساب ۶۱۰۴۳۳******۱۲۳۴\nمبلغ: ۸۵۰,۰۰۰ ریال\nمانده: ۹,۱۰۰,۰۰۰ ریال\nتاریخ: ۱۴۰۳/۰۹/۱۸"))
        assertEquals("1234", cardLast4("بانک ملت • برداشت از ۶۱۰۴۳۳******۱۲۳۴ مبلغ ۲۵۰,۰۰۰ ریال مانده: ۱۵,۰۰۰,۰۰۰ ریال کد پیگیری: ۹۸۲۳۴۱"))
    }

    @Test
    fun fullDashedShortAndMaskedNumbers() {
        assertEquals("5678", cardLast4("از کارت 6037997812345678 برداشت شد"))
        assertEquals("5678", cardLast4("به کارت: 6037-9978-1234-5678"))
        assertEquals("1234", cardLast4("کارت 1234"))
        assertEquals("1234", cardLast4("از کارت ****1234"))
        assertEquals("1234", cardLast4("کارت 6104-33**-****-1234 واریز شد"))
    }

    @Test
    fun digitsAreNormalisedAndTrailingPunctuationIsDropped() {
        assertEquals("1234", cardLast4("کارت ****۱۲۳۴"))
        assertEquals("5678", cardLast4("کارت ****٥٦٧٨"))
        assertEquals("1234", cardLast4("واریز به کارت ****1234."))
        assertEquals("1234", cardLast4("به کارت ****1234-"))
    }

    @Test
    fun noVisibleLastFourIsNullNeverTheFirstDigits() {
        assertNull(cardLast4("از کارت 610433******"))
        assertNull(cardLast4("کارت 6104-33**-****"))
        assertNull(cardLast4("حساب ****"))
        assertNull(cardLast4("از ******"))
    }

    @Test
    fun noMentionIsNull() {
        assertNull(cardLast4(""))
        assertNull(cardLast4("سلام"))
        assertNull(cardLast4("واریز: ۲,۵۰۰,۰۰۰ ریال\nمانده: ۱۸,۰۰۰,۰۰۰ ریال\nپیگیری: ۵۵۴۴۳۳"))
    }

    @Test
    fun aBareToOrFromNeedsAMask() { // D-46; the legacy pattern took the number after any "از"/"به"
        assertNull(cardLast4("برداشت از 50000 تومان"))
        assertNull(cardLast4("کسر از 1403-09-18"))
        assertNull(cardLast4("انتقال به 0912-123-4567"))
        assertEquals("1234", cardLast4("برداشت از 50000 تومان از کارت ****1234")) // the amount is skipped, the card is found
    }

    @Test
    fun balancePhrasesAreNotCards() { // D-46
        assertNull(cardLast4("مانده حساب: 9100000 ریال"))
        assertNull(cardLast4("موجودی کارت 5000000"))
        assertEquals("1234", cardLast4("مانده حساب: 9100000 ریال\nاز کارت ****1234"))
    }

    @Test
    fun numbersWithSeparatorsAreAmountsNotCards() { // D-46
        assertNull(cardLast4("به حساب شما 500,000 ریال نشست"))
        assertNull(cardLast4("حساب 1500,000"))
        assertNull(cardLast4("کارت 1234/5678"))
    }

    @Test
    fun theFirstMentionDecides() {
        assertEquals("1111", cardLast4("از کارت ****1111 به کارت ****2222"))
        assertNull(cardLast4("از کارت ******** به کارت ****1234")) // the first shows no last four: no guess from the second
        assertEquals("9210", cardLast4("بانک سپه • ردیف: ۱۲ • مبلغ: ۴۰۰,۰۰۰ ریال به حساب ۵۸۹۲۱۰")) // D-46: this is the OTHER side
    }

    @Test
    fun theResultAlwaysFitsAccountCardLastFour() {
        assertFitsAccount("حساب ۶۱۰۴۳۳******۱۲۳۴")
        assertFitsAccount("از کارت ٦٠٣٧٩٩٧٨١٢٣٤٥٦٧٨")
        assertFitsAccount("به کارت: 6037-9978-1234-5678.")
    }
}
