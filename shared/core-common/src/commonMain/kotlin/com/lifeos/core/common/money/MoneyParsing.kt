package com.lifeos.core.common.money

import com.lifeos.core.common.PersianDigits

/** Exact decimal-text -> rials, integer arithmetic only (old project used Double for "X میلیون"; that is banned). */
internal object MoneyParsing {

    private val PLAIN_NUMBER = Regex("""^(\d+)(?:\.(\d+))?$""")

    /** Largest unit is 10^7 rials, so a fraction needing more than 7 digits can never be a whole number of rials. */
    private const val MAX_FRACTION_DIGITS = 7
    private val POW10 = longArrayOf(1L, 10L, 100L, 1_000L, 10_000L, 100_000L, 1_000_000L, 10_000_000L)

    fun parseToRials(text: String, unit: MoneyUnit): Long? {
        val cleaned = PersianDigits.normalize(text)
            .filterNot { it.isWhitespace() || it == ',' || it == '٬' }
            .replace('٫', '.')
            .replace('/', '.')
        val match = PLAIN_NUMBER.find(cleaned) ?: return null
        val integerPart = match.groupValues[1].toLongOrNull() ?: return null // null on Long overflow
        val fraction = match.groupValues[2].trimEnd('0')
        val perUnit = unit.rialsPerUnit

        if (integerPart > Long.MAX_VALUE / perUnit) return null
        var rials = integerPart * perUnit

        if (fraction.isNotEmpty()) {
            if (fraction.length > MAX_FRACTION_DIGITS) return null
            val scale = POW10[fraction.length]
            val product = fraction.toLong() * perUnit // <= 10^7 * 10^7, fits in Long
            if (product % scale != 0L) return null // would be a fraction of a rial: refuse, never round user input
            val add = product / scale
            if (rials > Long.MAX_VALUE - add) return null
            rials += add
        }
        return rials
    }
}
