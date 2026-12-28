package com.lifeos.feature.sms

/**
 * Phrases of one-time-password, activation, promotional and other non-financial bank messages (P2-1b). Copied
 * UNCHANGED from the legacy engine (`IranianBankSmsEngine.isOtpOrServiceSms`, ROADMAP "port first"). Some are broad
 * (PROGRESS D-40). Must stay lowercase: the text is lowercased before matching.
 */
private val OTP_OR_SERVICE_PHRASES = listOf(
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
    "رمز عبور",
)

/** Phrases of failed/cancelled transaction messages (P2-1c). Copied UNCHANGED from `isFailedTransactionSms`. */
private val FAILED_TRANSACTION_PHRASES = listOf(
    "ناموفق",
    "تراکنش ناموفق",
    "عدم موفقیت",
    "لغو شد",
    "با خطا مواجه",
)

/**
 * True for an OTP, activation, promotional or other non-financial message: it must never become a transaction.
 * Pure; the answer depends on the text only. Blank text is NOT a match (deciding what to do with it is `parse`'s job).
 */
fun isOtpOrServiceSms(text: String): Boolean {
    val folded = normalizeSmsText(text).lowercase()
    return OTP_OR_SERVICE_PHRASES.any { folded.contains(it) }
}

/** True when the message says the transaction failed or was cancelled: money did not move, so it is not recorded. */
fun isFailedTransactionSms(text: String): Boolean {
    val folded = normalizeSmsText(text).lowercase()
    return FAILED_TRANSACTION_PHRASES.any { folded.contains(it) }
}
