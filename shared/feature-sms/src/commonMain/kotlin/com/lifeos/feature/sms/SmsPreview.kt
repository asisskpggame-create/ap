package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money

/** One message only. Do not retain the body or assign an account from a card hint. */
data class SmsPreview(val amount: Money?, val balance: Money?)

/** A preview never writes to the ledger. Null means the message needs manual review. */
fun previewBankSms(text: String): SmsPreview? {
    if (text.isBlank() || isOtpOrServiceSms(text) || isFailedTransactionSms(text)) return null
    val raw = extractAmount(text)
    val amount = raw?.toMoney()
    if (raw != null && amount == null) return null
    val balance = extractBalance(text)
    if (amount == null && balance == null) return null
    return SmsPreview(amount, balance)
}
