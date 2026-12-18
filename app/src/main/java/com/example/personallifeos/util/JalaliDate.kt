package com.example.personallifeos.util

import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/** Date-only conversion for the modern Solar Hijri calendar used by the app. */
data class JalaliDate(val year: Int, val month: Int, val day: Int) {
    fun ascii(): String = String.format(Locale.ROOT, "%04d/%02d/%02d", year, month, day)
    fun persian(): String = ascii().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
    fun toGregorian(): LocalDate? {
        var date = LocalDate.of(year + 621, 3, 19)
        repeat(370) {
            if (fromGregorian(date) == this) return date
            date = date.plusDays(1)
        }
        return null
    }
    fun nextMonth(delta: Int): JalaliDate {
        val n = year * 12 + month - 1 + delta
        return JalaliDate(n / 12, n % 12 + 1, 1)
    }
    fun monthLength(): Int = if (month <= 6) 31 else if (month < 12) 30 else if (copy(day = 30).toGregorian() != null) 30 else 29
    companion object {
        fun daysFromNow(days: Long) = fromGregorian(LocalDate.now().plusDays(days)).persian()
        fun isBeforeToday(value: String): Boolean = parse(value)?.ascii()?.let { it < today().ascii() } ?: false
        fun reminderEpoch(value: String): Long? {
            val text = value.map { when (it) {
                in '۰'..'۹' -> '0' + (it - '۰')
                in '٠'..'٩' -> '0' + (it - '٠')
                else -> it
            }}.joinToString("")
            val date = parse(text)?.toGregorian() ?: LocalDate.now().takeIf { !Regex("""\d{4}/""").containsMatchIn(text) } ?: return null
            val match = Regex("""(\d{1,2}):(\d{2})""").find(text)
            val h = match?.groupValues?.get(1)?.toIntOrNull() ?: 9
            val m = match?.groupValues?.get(2)?.toIntOrNull() ?: 0
            if (h !in 0..23 || m !in 0..59) return null
            return date.atTime(h,m).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }

        fun today() = fromGregorian(LocalDate.now())
        fun fromMillis(millis: Long) = fromGregorian(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate())
        fun fromGregorian(date: LocalDate): JalaliDate {
            var gy = date.year
            val gm = date.monthValue
            val gd = date.dayOfMonth
            val gdm = intArrayOf(0,31,59,90,120,151,181,212,243,273,304,334)
            val jyBase: Int
            if (gy > 1600) { jyBase = 979; gy -= 1600 } else { jyBase = 0; gy -= 621 }
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 - 80 + gd + gdm[gm-1]
            var jy = jyBase + 33 * (days / 12053)
            days %= 12053
            jy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365 }
            return if (days < 186) JalaliDate(jy, 1 + days / 31, 1 + days % 31)
                else JalaliDate(jy, 7 + (days - 186) / 30, 1 + (days - 186) % 30)
        }
        fun parse(text: String): JalaliDate? {
            val ascii = text.map { when (it) {
                in '۰'..'۹' -> '0' + (it - '۰')
                in '٠'..'٩' -> '0' + (it - '٠')
                else -> it
            }}.joinToString("")
            val parts = Regex("""^(\d{4})/(\d{1,2})/(\d{1,2})(?:\D|$)""").find(ascii.trim())?.groupValues ?: return null
            val y=parts[1].toInt(); val m=parts[2].toInt(); val d=parts[3].toInt()
            return if (y in 1200..1600 && m in 1..12 && d in 1..(if (m <= 6) 31 else 30)) JalaliDate(y,m,d) else null
        }
    }
}
