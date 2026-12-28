package com.lifeos.feature.sms

/**
 * "Signed" amount as some banks write it: `1,698,500+` (money in) or `2,500,000-` (money out). Legacy used
 * `([0-9,]+)([+-])`. Two guards were added (PROGRESS D-41): the number must contain a digit, and the sign must NOT be
 * followed by another digit, otherwise the `-` of a date like `1403-09-18` or of a phone number would be read as
 * "money out" and could turn a deposit into an expense.
 */
private val SIGNED_AMOUNT = Regex("[0-9][0-9,]*([+-])(?![0-9])")

// Words copied from legacy `detectDirection` (PROGRESS D-44: several are broad). The Arabic-yeh twin "خريد" is not
// repeated here because `normalizeSmsText` already folds it to "خرید".
private val DEPOSIT_WORDS = listOf(
    "واریز", "واریزمبلغ", "افزایش موجودی", "افزایش", "بستانکار", "نشست", "واریز مبلغ", "واریز سود", "مبلغ واریزی",
)
private val WITHDRAW_WORDS = listOf(
    "برداشت", "برداشت پول", "پرید", "کسر", "بدهکار", "خرید", "پایانه", "پرداخت قبض", "مبلغ برداشتی",
)

// When BOTH kinds of word occur, whichever of these "header verbs" comes first decides (legacy rule).
private val DEPOSIT_VERBS = listOf("واریز", "بستانکار", "نشست")
private val WITHDRAW_VERBS = listOf("برداشت", "بدهکار", "پرید", "خرید")

private fun firstIndexOfAny(text: String, words: List<String>): Int =
    words.map { text.indexOf(it) }.filter { it >= 0 }.minOrNull() ?: Int.MAX_VALUE

/**
 * Says whether a bank message is money in, money out, or a transfer (P2-1d). Ported from the legacy
 * `IranianBankSmsEngine.detectDirection`; pure, depends on the text only.
 *
 * NEVER guesses: when the text does not decide, the answer is [SmsTransactionDirection.UNKNOWN] (not an expense).
 * Order: signed amount -> Pol / Paya / card transfer phrases -> deposit/withdraw words -> first header verb.
 *
 * Differences from the legacy code (PROGRESS D-41): the signed-amount guards above, and "پایانه" (POS terminal) is
 * hidden before the Paya check because it contains "پایا" and made every card purchase look like a Paya transfer.
 */
fun detectDirection(text: String): SmsTransactionDirection {
    val t = normalizeSmsText(text)

    SIGNED_AMOUNT.find(t)?.let { sign ->
        return if (sign.groupValues[1] == "+") SmsTransactionDirection.DEPOSIT else SmsTransactionDirection.WITHDRAWAL
    }

    if (t.contains("انتقال پل") || t.contains("سامانه پل")) {
        return if (t.contains("واریز") || t.contains("به حساب شما نشست")) {
            SmsTransactionDirection.DEPOSIT
        } else {
            SmsTransactionDirection.TRANSFER_POL
        }
    }
    if (t.replace("پایانه", "").contains("پایا")) { // also covers "انتقال پایا"
        return if (t.contains("واریز پایا") || t.contains("واریز به")) {
            SmsTransactionDirection.DEPOSIT
        } else {
            SmsTransactionDirection.TRANSFER_PAYA
        }
    }
    if (listOf("انتقال به کارت", "انتقال کارت", "کارت به کارت", "انتقال وجه").any { t.contains(it) }) {
        return SmsTransactionDirection.TRANSFER_CARD
    }

    val hasDeposit = DEPOSIT_WORDS.any { t.contains(it) }
    val hasWithdraw = WITHDRAW_WORDS.any { t.contains(it) }

    if (hasDeposit && !hasWithdraw) return SmsTransactionDirection.DEPOSIT
    if (hasWithdraw && !hasDeposit) {
        return if (t.contains("خرید") || t.contains("پایانه")) {
            SmsTransactionDirection.PURCHASE
        } else {
            SmsTransactionDirection.WITHDRAWAL
        }
    }
    if (hasDeposit && hasWithdraw) {
        val depositAt = firstIndexOfAny(t, DEPOSIT_VERBS)
        val withdrawAt = firstIndexOfAny(t, WITHDRAW_VERBS)
        if (depositAt < withdrawAt) return SmsTransactionDirection.DEPOSIT
        if (withdrawAt < depositAt) return SmsTransactionDirection.WITHDRAWAL
    }
    return SmsTransactionDirection.UNKNOWN
}
