package com.lifeos.core.common.money

/**
 * Currencies the app can store. Only IRR for v2.0 (ROADMAP D-05); adding one needs an ADR because the
 * minor-unit size and exchange-rate source must be decided first.
 */
enum class Currency(val code: String) { IRR("IRR") }

/**
 * Exact money: [amountMinor] is a signed `Long` in the smallest unit (RIALS for [Currency.IRR]).
 * No `Double`/`Float`/`BigDecimal` anywhere. Arithmetic throws [ArithmeticException] on overflow instead of wrapping.
 *
 * Unit conversion (rial / toman / thousand toman / million toman) goes only through [MoneyUnit]:
 * - to Money: [of] (integers, throws on overflow) or [parse] (user text, null on anything not exactly representable)
 * - from Money: [exactIn] (null unless whole) or [roundedIn] (documented rounding, see [MoneyRounding])
 */
data class Money(val amountMinor: Long, val currency: Currency = Currency.IRR) : Comparable<Money> {

    val isZero: Boolean get() = amountMinor == 0L
    val isNegative: Boolean get() = amountMinor < 0L
    val isPositive: Boolean get() = amountMinor > 0L

    operator fun plus(other: Money): Money {
        requireSameCurrency(other)
        val result = amountMinor + other.amountMinor
        if (((amountMinor xor result) and (other.amountMinor xor result)) < 0L) overflow()
        return Money(result, currency)
    }

    operator fun minus(other: Money): Money {
        requireSameCurrency(other)
        val result = amountMinor - other.amountMinor
        if (((amountMinor xor other.amountMinor) and (amountMinor xor result)) < 0L) overflow()
        return Money(result, currency)
    }

    operator fun unaryMinus(): Money {
        if (amountMinor == Long.MIN_VALUE) overflow()
        return Money(-amountMinor, currency)
    }

    override fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return amountMinor.compareTo(other.amountMinor)
    }

    /** Whole number of [unit]s, or null if this amount is not an exact multiple of the unit. */
    fun exactIn(unit: MoneyUnit): Long? {
        val d = unit.rialsPerUnit
        return if (amountMinor % d == 0L) amountMinor / d else null
    }

    /** Whole number of [unit]s using [rounding] (default HALF_UP, ties away from zero). Display/reporting only. */
    fun roundedIn(unit: MoneyUnit, rounding: MoneyRounding = MoneyRounding.HALF_UP): Long {
        val d = unit.rialsPerUnit
        val quotient = amountMinor / d // truncates toward zero
        val remainder = amountMinor % d // same sign as amountMinor, |remainder| < d <= 10^7 (no overflow below)
        if (rounding == MoneyRounding.HALF_UP) {
            val absRemainder = if (remainder < 0L) -remainder else remainder
            if (absRemainder * 2L >= d) return if (amountMinor > 0L) quotient + 1L else quotient - 1L
        }
        return quotient
    }

    private fun requireSameCurrency(other: Money) {
        require(currency == other.currency) { "Currency mismatch: $currency vs ${other.currency}" }
    }

    companion object {
        fun zero(currency: Currency = Currency.IRR): Money = Money(0L, currency)

        /** [value] units of [unit] as Money. Throws [ArithmeticException] if the rial amount does not fit in a Long. */
        fun of(value: Long, unit: MoneyUnit): Money {
            val m = unit.rialsPerUnit
            if (value > Long.MAX_VALUE / m || value < Long.MIN_VALUE / m) overflow()
            return Money(value * m)
        }

        /**
         * Exact parse of user text in [unit]; null if blank, malformed, negative, not exactly representable in whole
         * rials (never rounds) or overflowing. Persian/Arabic digits, ',' '٬' and whitespace (thousands separators)
         * are accepted; '.' '/' '٫' are the decimal point. A bad input is null, NEVER zero.
         */
        fun parse(text: String, unit: MoneyUnit): Money? = MoneyParsing.parseToRials(text, unit)?.let { Money(it) }
    }
}

private fun overflow(): Nothing = throw ArithmeticException("Money overflow")
