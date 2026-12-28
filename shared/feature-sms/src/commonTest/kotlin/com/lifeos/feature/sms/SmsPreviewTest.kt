package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyFormat
import com.lifeos.core.common.money.MoneyUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SmsPreviewTest {
    @Test fun rialAndTomanMessagesShowTheSameFigures() {
        val rial = previewBankSms("برداشت: ۱٬۲۵۰٬۰۰۰ ریال\nمانده: ۹٬۰۰۰٬۰۰۰ ریال")!!
        assertEquals(rial, previewBankSms("برداشت: ۱۲۵,۰۰۰ تومان\nمانده: ۹۰۰,۰۰۰ تومان"))
        assertEquals("۱۲۵٬۰۰۰", MoneyFormat.tomanDigits(rial.amount!!))
        assertEquals("۹۰۰٬۰۰۰", MoneyFormat.tomanDigits(rial.balance!!))
    }

    @Test fun unitsAreReadIndependently() {
        val result = previewBankSms("واریز: ۱۲۰٬۰۰۵ ﷼\nمانده: ۴۲٬۰۰۰ تومان")!!
        assertEquals("۱۲٬۰۰۰٫۵", MoneyFormat.tomanDigits(result.amount!!))
        assertEquals(Money(420_000), result.balance)
        assertEquals(Money(120_005), Money.parse(MoneyFormat.tomanDigits(result.amount), MoneyUnit.TOMAN))
    }

    @Test fun maskedAndZeroBalancesDoNotCreateAnAmount() {
        assertEquals(SmsPreview(null, Money(0)), previewBankSms("مانده: ۰ ریال"))
        assertNull(previewBankSms("مانده: *****"))
    }

    @Test fun ambiguousAndFailedMessagesDoNotProduceAnAmount() {
        assertNull(previewBankSms("رمز پویا برداشت ۱۰۰۰ ریال"))
        assertNull(previewBankSms("خرید ناموفق مبلغ ۱۰۰۰ تومان"))
        assertNull(previewBankSms("واریز: ۴۰۰٬۰۰۰"))
        assertNull(previewBankSms("واریز: ۴۰۰٬۰۰۰\nکارمزد ۱۰۰ ریال\nمانده ۴۵۰ تومان"))
        assertNull(previewBankSms("برداشت ۱,۲۳۴۵ ریال"))
    }

    @Test fun bankNamesTakePrecedenceOverSubstrings() {
        assertEquals(BankType.TOSEE_SADERAT, detectBankFromText("بانک توسعه صادرات"))
        assertEquals(BankType.UNKNOWN, detectBankFromText("سامانه پیامکی"))
    }
}
