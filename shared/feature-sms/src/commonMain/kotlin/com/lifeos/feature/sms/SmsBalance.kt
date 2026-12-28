package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money

// 1. Refah style `بمانده5,000,000R` (always rials). The `R` is REQUIRED here; the legacy pattern made it optional and
//    then always answered "rials", which is wrong for `بمانده 5,000 تومان` (PROGRESS D-45).
private val REFAH_BALANCE = Regex(
    "بمانده\\s*([0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)\\s*R",
    RegexOption.IGNORE_CASE,
)

// 2. Standard: a balance word, then the number, then an optional unit. Two differences from the legacy pattern
//    (PROGRESS D-45): thousands may be written with `, / .` like the amount pattern (legacy read `1/250/000` as 1), and
//    the number must not be followed by another digit or by `, / . -` plus a digit, so a date such as `1403/09/18`
//    or a malformed number is never read as a balance.
private val STANDARD_BALANCE = Regex(
    "(?:مانده حساب|مانده|موجودی|بمانده)[:\\s]*" +
        "([0-9]{1,3}(?:[,/.][0-9]{3})+|[0-9]+)(?![0-9]|[,/.-][0-9])\\s*(ریال|تومان)?",
)

/** Digits (separators removed) -> Money. Too big for Long, or an unknown unit -> null. Zero is a real balance. */
private fun balanceOrNull(written: String, unit: DetectedCurrencyUnit): Money? =
    written.filter { it in '0'..'9' }.toLongOrNull()?.let { moneyOrNull(it, unit) }

/**
 * Finds the account balance a bank message prints (P2-1h) and returns it as exact [Money] in rials. Ported from the
 * legacy `extractBalance`; pure, depends on the text only.
 *
 * Null means "no balance I can trust": no balance word, a number that is not a clean amount, a number too big for a
 * Long, or a unit that cannot be determined. It is NEVER zero by default; a message that really says `مانده: 0 ریال`
 * gives `Money(0)`. As in [extractAmount], the FIRST pattern that matches decides and a bad number does not fall
 * through to the next pattern.
 *
 * Prefer the number's own unit. Only inherit a unit when the message is unambiguous.
 * The legacy code answered "rials" when no unit was written; for a message whose amount is in tomans that is exactly
 * the x10 error (PROGRESS D-45).
 */
fun extractBalance(text: String): Money? {
    val t = normalizeSmsText(text)

    REFAH_BALANCE.find(t)?.let { return balanceOrNull(it.groupValues[1], DetectedCurrencyUnit.RIAL) }
    STANDARD_BALANCE.find(t)?.let { m ->
        val unit = unitOfWord(m.groupValues[2]).takeIf { it != DetectedCurrencyUnit.UNKNOWN } ?: unitMentionedIn(t)
        return balanceOrNull(m.groupValues[1], unit)
    }
    return null
}
