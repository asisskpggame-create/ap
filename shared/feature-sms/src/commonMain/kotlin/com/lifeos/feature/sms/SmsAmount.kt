package com.lifeos.feature.sms

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit

/**
 * An amount EXACTLY as the message wrote it: [value] is the number on the screen, [unit] says whether the message
 * called it rials or tomans ([DetectedCurrencyUnit.UNKNOWN] when it did not say). No conversion happens in this class;
 * turning it into `Money` is [toMoney] (P2-1g), which sends an UNKNOWN unit to review instead of guessing.
 *
 * The legacy code returned `Triple(rial, toman, unit)` and, in its last fallback, put a toman number in the "rial"
 * slot. Keeping only "number + unit" removes that class of mistake.
 */
data class RawAmount(val value: Long, val unit: DetectedCurrencyUnit) {
    init {
        require(value > 0) { "amount must be positive" }
    }

    /**
     * The amount as exact `Money` in rials (P2-1g): rial x1, toman x10 (the factors come from [MoneyUnit], not from
     * this file). Null when the unit is [DetectedCurrencyUnit.UNKNOWN] (guessing it is the classic x10 error: the caller
     * sends the message to review) or when the rial amount does not fit in a Long. Never zero, never rounded.
     */
    fun toMoney(): Money? = moneyOrNull(value, unit)
}

/**
 * [value] written in [unit] as `Money` (rials). Null for an UNKNOWN unit or when the rial amount overflows a Long.
 * Shared by [RawAmount.toMoney] and [extractBalance]; zero is allowed here (a balance can really be 0), the
 * "amount must be positive" rule belongs to [RawAmount].
 */
internal fun moneyOrNull(value: Long, unit: DetectedCurrencyUnit): Money? {
    val moneyUnit = when (unit) {
        DetectedCurrencyUnit.RIAL -> MoneyUnit.RIAL
        DetectedCurrencyUnit.TOMAN -> MoneyUnit.TOMAN
        DetectedCurrencyUnit.UNKNOWN -> return null
    }
    return try {
        Money.of(value, moneyUnit)
    } catch (e: ArithmeticException) {
        null
    }
}

// Patterns are the legacy ones, in the legacy order. Only the first has a guard that legacy lacked (PROGRESS D-41).
// 1. Saderat style `1,698,500+` / `2,500,000-`. The sign must not be followed by a digit, otherwise the start of a
//    date such as `1403-09-18` would be read as an amount of 1403 rials.
private val SIGNED = Regex("([0-9]{1,3}(?:,[0-9]{3})+|[0-9]{4,})[+-](?![0-9])")

// 2. Refah style `برداشت1,960,000R` (always rials).
private val REFAH = Regex(
    "(?:برداشت|واریز|مبلغ|خرید)\\s*([0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)\\s*R",
    RegexOption.IGNORE_CASE,
)

// 3. Blu style `900,000 ریال از حساب شما پرید`.
private val BLU = Regex(
    "([0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)\\s*(ریال|تومان)?\\s*(?:از حساب شما پرید|به حساب شما نشست)",
)

// 4. Standard: a keyword, then the number, then an optional unit. The Arabic-yeh twin "خريد" is not repeated here
//    because `normalizeSmsText` already folds it.
private val STANDARD = Regex(
    "(?:واریز|برداشت|مبلغ|خرید|انتقال وجه|انتقال پل|انتقال|کسر|نشست|بستانکار|بدهکار)" +
        "\\s*(?:مبلغ|وجه)?[:\\s]*([0-9]{1,3}(?:[,/.][0-9]{3})+|[0-9]+)(?![0-9]|[,/.-][0-9]|٫[0-9])\\s*(ریال|تومان)?",
)

// 5. Last resort: any number written with thousands commas.
private val ANY_GROUPED = Regex("(?<![0-9,])[0-9]{1,3}(?:,[0-9]{3})+(?![0-9]|[,/.٫-][0-9])\\s*(ریال|تومان)?")

/** A number in the last-resort search is skipped when one of these appears in the 12 characters before it. */
private val BALANCE_MARKERS = listOf("مانده", "موجودی", "کارمزد") // also covers the legacy "بمانده"

internal fun unitOfWord(word: String): DetectedCurrencyUnit = when (word) {
    "تومان" -> DetectedCurrencyUnit.TOMAN
    "ریال" -> DetectedCurrencyUnit.RIAL
    else -> DetectedCurrencyUnit.UNKNOWN
}

/** Only inherit the unit when the message mentions exactly one currency unit. */
internal fun unitMentionedIn(text: String): DetectedCurrencyUnit {
    val toman = text.contains("تومان")
    val rial = text.contains("ریال")
    return when {
        toman == rial -> DetectedCurrencyUnit.UNKNOWN
        toman -> DetectedCurrencyUnit.TOMAN
        else -> DetectedCurrencyUnit.RIAL
    }
}

/** Digits (separators `, / .` removed) -> a [RawAmount]; too big for Long or not above zero -> null, NEVER zero. */
private fun rawAmountOrNull(written: String, unit: DetectedCurrencyUnit): RawAmount? =
    written.filter { it in '0'..'9' }.toLongOrNull()?.takeIf { it > 0 }?.let { RawAmount(it, unit) }

/**
 * Finds the transaction amount in a bank message (P2-1f). Ported from the legacy `extractAmountWithCurrency`; pure.
 * Returns null when no amount is found, or when the first one found is zero or too big for a Long. The FIRST
 * pattern that matches decides: a bad number never falls through to a later pattern (that would be a guess), it
 * gives null so the message goes to review.
 *
 * Differences from the legacy code (PROGRESS D-41): the date guard on pattern 1; the last-resort search looks at the
 * text before EACH number (legacy looked at the first copy of the same digits, so a transaction amount equal to the
 * balance was lost); no amount gives null instead of `0`.
 *
 * NOT ported (by design): `PersianUtils.normalizeColloquialTomanAmount` ("۵۰۰ تومن" = 500 thousand). It is a guess and
 * is the classic x1000 error; for typed input it belongs to its own task with a review step.
 */
fun extractAmount(text: String): RawAmount? {
    val t = maskSmsNoise(normalizeSmsText(text))

    SIGNED.find(t)?.let { return rawAmountOrNull(it.groupValues[1], DetectedCurrencyUnit.RIAL) }
    REFAH.find(t)?.let { return rawAmountOrNull(it.groupValues[1], DetectedCurrencyUnit.RIAL) }
    BLU.find(t)?.let { return rawAmountOrNull(it.groupValues[1], unitOfWord(it.groupValues[2])) }
    STANDARD.find(t)?.let { m ->
        val unit = unitOfWord(m.groupValues[2]).takeIf { it != DetectedCurrencyUnit.UNKNOWN } ?: unitMentionedIn(t)
        return rawAmountOrNull(m.groupValues[1], unit)
    }
    for (m in ANY_GROUPED.findAll(t)) {
        val start = m.range.first
        val before = t.substring(maxOf(0, start - 12), start)
        if (BALANCE_MARKERS.none { before.contains(it) }) {
            val unit = unitOfWord(m.groupValues[1]).takeIf { it != DetectedCurrencyUnit.UNKNOWN } ?: unitMentionedIn(t)
            return rawAmountOrNull(m.value, unit)
        }
    }
    return null
}
