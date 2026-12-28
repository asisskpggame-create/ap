package com.lifeos.core.common.money

import com.lifeos.core.common.PersianDigits

/**
 * Display-only formatting of [Money] (P3-1c). The result has Persian digits and the Persian thousands separator and
 * NO unit word: the unit label comes from resources (ROADMAP §3 ✅10). Rounding follows [Money.roundedIn] and only
 * happens here, at display time; the stored amount is never changed (P0-5).
 */
object MoneyFormat {
    /** Arabic thousands separator U+066C, the one used in Persian typography. */
    const val GROUP_SEPARATOR: Char = '٬'

    /** Exact tomans, including the last rial if present. Never negate Long.MIN_VALUE. */
    fun tomanInput(money: Money): String {
        val rials = money.amountMinor
        val whole = rials / MoneyUnit.TOMAN.rialsPerUnit
        val tenth = kotlin.math.abs(rials % MoneyUnit.TOMAN.rialsPerUnit)
        if (tenth == 0L) return whole.toString()
        val prefix = if (rials < 0 && whole == 0L) "-0" else whole.toString()
        return "$prefix.$tenth"
    }

    fun tomanDigits(money: Money): String {
        val input = tomanInput(money)
        val sign = if (input.startsWith('-')) "-" else ""
        val integral = groupThousands(input.removePrefix("-").substringBefore('.'))
        val fraction = if ('.' in input) "٫" + input.substringAfter('.') else ""
        return PersianDigits.toPersian(sign + integral + fraction)
    }

    fun digits(
        money: Money,
        unit: MoneyUnit = MoneyUnit.TOMAN,
        rounding: MoneyRounding = MoneyRounding.HALF_UP,
    ): String {
        // Work on the decimal string, not on abs(): Long.MIN_VALUE has no positive counterpart.
        val text = money.roundedIn(unit, rounding).toString()
        val negative = text.startsWith('-')
        val grouped = groupThousands(if (negative) text.substring(1) else text)
        return PersianDigits.toPersian(if (negative) "-$grouped" else grouped)
    }

    private fun groupThousands(ascii: String): String = buildString(ascii.length + ascii.length / 3) {
        ascii.forEachIndexed { index, ch ->
            if (index > 0 && (ascii.length - index) % 3 == 0) append(GROUP_SEPARATOR)
            append(ch)
        }
    }
}
