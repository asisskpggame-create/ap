package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SmsParseTest {
    @Test
    fun readsADeposit() {
        val result = assertIs<SmsParseResult.Recognized>(parseBankSms(
            "بانک ملت\nواریز به حساب 0123456789\nمبلغ: 2,500,000 ریال\nمانده: 18,400,000 ریال\n1405/08/20-15:30",
        ))
        assertEquals(Money.of(2_500_000, MoneyUnit.RIAL), result.amount)
        assertEquals(SmsTransactionDirection.DEPOSIT, result.direction)
    }

    @Test
    fun reviewsInsteadOfGuessing() {
        fun reason(text: String) = assertIs<SmsParseResult.NeedsReview>(parseBankSms(text)).reason
        assertEquals(SmsReviewReason.UNKNOWN_UNIT, reason("واریز مبلغ 250,000"))
        assertEquals(SmsReviewReason.SEVERAL_AMOUNTS, reason("واریز 100,000 ریال و واریز 200,000 ریال"))
        assertEquals(SmsReviewReason.SUSPICIOUS_LINK, reason("واریز مبلغ 250,000 ریال http://x.ir"))
    }

    @Test
    fun rejectsPersonalSenders() {
        assertEquals(
            SmsParseResult.Rejected(SmsRejectReason.PERSONAL_SENDER),
            parseBankSms("واریز مبلغ 250,000 ریال", "+989123456789"),
        )
        assertFalse(isPersonalSender("98200033"))
        assertTrue(isPersonalSender("0912 345 6789"))
    }

    @Test
    fun maskKeepsLargeAmounts() {
        assertEquals("مبلغ 9000000000", maskSmsNoise("مبلغ 9000000000"))
        assertEquals("###########", maskSmsNoise("09123456789"))
    }
}
