package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money

enum class SmsRejectReason { EMPTY, PERSONAL_SENDER, OTP_OR_SERVICE, FAILED_TRANSACTION, NOT_A_TRANSACTION }

enum class SmsReviewReason { NO_AMOUNT, UNKNOWN_UNIT, UNKNOWN_DIRECTION, SEVERAL_AMOUNTS, SUSPICIOUS_LINK }

sealed interface SmsParseResult {
    data class Rejected(val reason: SmsRejectReason) : SmsParseResult

    data class NeedsReview(val reason: SmsReviewReason) : SmsParseResult

    /** All fields were read. The user still confirms before anything is written to the ledger. */
    data class Recognized(
        val amount: Money,
        val direction: SmsTransactionDirection,
        val balance: Money?,
        val bank: BankType,
        val cardLastFour: String?,
    ) : SmsParseResult
}

/** The single entry point of the SMS engine (P2-1q). Pure; never guesses. [sender] is null for pasted text. */
fun parseBankSms(text: String, sender: String? = null): SmsParseResult {
    fun rejected(reason: SmsRejectReason) = SmsParseResult.Rejected(reason)
    fun review(reason: SmsReviewReason) = SmsParseResult.NeedsReview(reason)

    if (text.isBlank()) return rejected(SmsRejectReason.EMPTY)
    if (sender != null && isPersonalSender(sender)) return rejected(SmsRejectReason.PERSONAL_SENDER)
    if (isOtpOrServiceSms(text)) return rejected(SmsRejectReason.OTP_OR_SERVICE)
    if (isFailedTransactionSms(text)) return rejected(SmsRejectReason.FAILED_TRANSACTION)

    val raw = extractAmount(text)
    val balance = extractBalance(text)
    if (raw == null) {
        return if (balance == null) rejected(SmsRejectReason.NOT_A_TRANSACTION) else review(SmsReviewReason.NO_AMOUNT)
    }
    if (hasSuspiciousLink(text)) return review(SmsReviewReason.SUSPICIOUS_LINK)
    if (hasSeveralAmounts(text)) return review(SmsReviewReason.SEVERAL_AMOUNTS)
    val amount = raw.toMoney() ?: return review(SmsReviewReason.UNKNOWN_UNIT)
    val direction = detectDirection(text)
    if (direction == SmsTransactionDirection.UNKNOWN) return review(SmsReviewReason.UNKNOWN_DIRECTION)

    return SmsParseResult.Recognized(amount, direction, balance, detectBankFromText(text), extractCardLastFour(text))
}
