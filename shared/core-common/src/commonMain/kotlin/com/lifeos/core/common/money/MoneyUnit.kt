package com.lifeos.core.common.money

/**
 * Input/display units for Iranian amounts. The stored value is ALWAYS rials ([Money.amountMinor], ROADMAP D-05).
 *
 * This table is the single source of conversion factors: no other file may hard-code 10 / 1000 / 10_000 / 10_000_000.
 *
 * Deliberately absent (old project had them): USD/EUR/AED with hard-coded exchange rates. Made-up rates are
 * fake numbers (ROADMAP §3 ❌4); foreign currencies need a real rate source + ADR.
 */
enum class MoneyUnit(val labelFa: String, val rialsPerUnit: Long) {
    RIAL("ریال", 1L),
    TOMAN("تومان", 10L),
    THOUSAND_TOMAN("هزار تومان", 10_000L),
    MILLION_TOMAN("میلیون تومان", 10_000_000L),
}

/**
 * Rounding used ONLY when converting to a coarser unit ([Money.roundedIn]); stored amounts are never rounded.
 *
 * - [DOWN]: toward zero (truncate). 19 rial -> 1 toman, -19 -> -1.
 * - [HALF_UP]: nearest; exact ties go AWAY from zero (symmetric). 15 rial -> 2 toman, -15 -> -2, 5 -> 1, 4 -> 0.
 *   This matches `BigDecimal.setScale(0, RoundingMode.HALF_UP)` used by the old project.
 */
enum class MoneyRounding { DOWN, HALF_UP }
