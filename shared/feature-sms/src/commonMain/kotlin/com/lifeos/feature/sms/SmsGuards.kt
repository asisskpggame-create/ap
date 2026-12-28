package com.lifeos.feature.sms

/*
 * Guards ported from the owner's "banksms" engine (SmsParser.kt). Only text checks were taken: no forwarding,
 * invoice matching or sender list.
 */

private const val NOT_AFTER = "(?<![0-9A-Za-z_])"
private const val NOT_BEFORE = "(?![0-9A-Za-z_])"

// Digit runs that are never an amount. A mobile number needs its 0 / +98 / 98 prefix here, otherwise a
// 10-digit amount starting with 9 would be hidden.
private val NOISE = listOf(
    Regex("$NOT_AFTER[0-9]{2,4}[/.-][0-9]{1,2}[/.-][0-9]{1,4}$NOT_BEFORE"), // date
    Regex("$NOT_AFTER[0-9]{1,2}:[0-9]{2}(?::[0-9]{2})?$NOT_BEFORE"), // time
    Regex("$NOT_AFTER[0-9]{4}[ -]?[0-9]{4}[ -]?[0-9]{4}[ -]?[0-9]{4}$NOT_BEFORE"), // card
    Regex("[0-9]{4,6} ?[*xX•#]{2,} ?[0-9]{2,4}"), // masked card
    Regex("[*xX•#]{2,} ?[0-9]{2,6}"),
    Regex("$NOT_AFTER(?:\\+98|0098|98|0)9[0-9]{9}$NOT_BEFORE"), // mobile
    Regex("${NOT_AFTER}0[0-9]{8,}$NOT_BEFORE"), // account
)

/** Replaces noise with '#' (not spaces, so a keyword cannot jump over it to a later number). Keeps the length. */
internal fun maskSmsNoise(text: String): String =
    NOISE.fold(text) { current, pattern -> pattern.replace(current) { "#".repeat(it.value.length) } }

private val MOBILE_SENDER = Regex("(?:\\+?98|0098|0)?9[0-9]{9}")

/** A bank never texts from a personal mobile number. */
fun isPersonalSender(sender: String): Boolean =
    MOBILE_SENDER.matches(normalizeSmsText(sender).filterNot { it == ' ' || it == '-' })

private val LINK_MARKS = listOf("http", "www.", "لینک", "قرعه")

internal fun hasSuspiciousLink(text: String): Boolean {
    val lower = normalizeSmsText(text).lowercase()
    return LINK_MARKS.any { lower.contains(it) }
}

private val GROUPED = Regex("(?<![0-9,])[0-9]{1,3}(?:,[0-9]{3})+(?![0-9])")
private val NOT_AMOUNT_MARKERS = listOf("مانده", "موجودی", "کارمزد")

/** True when two different grouped numbers could each be the transaction amount. */
internal fun hasSeveralAmounts(text: String): Boolean {
    val t = maskSmsNoise(normalizeSmsText(text))
    return GROUPED.findAll(t).filter { m ->
        val before = t.substring(maxOf(0, m.range.first - 12), m.range.first)
        NOT_AMOUNT_MARKERS.none { before.contains(it) }
    }.map { it.value }.distinct().count() > 1
}
