package com.lifeos.core.common.calendar

data class HijriDate(val year: Int, val month: Int, val day: Int)

/** Named public holidays are independent of the weekly Friday closure. */
data class PublishedDay(
    val hijri: HijriDate,
    val holiday: Boolean,
    val occasions: List<String>,
)

/** Tehran University calendar editions. No estimated lunar dates or recurrence beyond the source years. */
object IranCalendar {
    val publishedYears = 1405..1406
    const val LAST_PLANNER_YEAR = 1408

    // Zero-based offsets of the first day of each lunar month from 1 Farvardin 1405 (1 Shawwal 1447).
    private val starts = intArrayOf(
        0, 29, 58, 87, 117, 146, 176, 205, 235, 265, 295, 324,
        354, 383, 413, 442, 472, 501, 530, 560, 589, 619, 649, 678, 708,
    )

    // A single date may have multiple holiday reasons. Keys are month * 100 + day.
    private val holidays = mapOf(
        1405 to setOf(101, 102, 103, 104, 112, 113, 125, 306, 314, 315, 403, 404, 513,
            521, 522, 530, 608, 822, 1002, 1016, 1104, 1122, 1209, 1219, 1220, 1229),
        1406 to setOf(101, 102, 103, 104, 112, 113, 114, 227, 304, 314, 315, 324, 325,
            503, 511, 512, 520, 529, 811, 921, 1005, 1023, 1122, 1128, 1208, 1209, 1229),
    )

    /** Null means unpublished here, distinct from a published date with no occasions. */
    fun lookup(date: JalaliDate): PublishedDay? {
        val (year, month, day) = date
        if (year !in publishedYears || month !in 1..12) return null
        // Both published editions have 365 days.
        val length = when (month) {
            in 1..6 -> 31
            12 -> 29
            else -> 30
        }
        if (day !in 1..length) return null
        val index = (year - publishedYears.first) * 365 + (month - 1) * 30 + minOf(month - 1, 6) + day - 1
        val offset = starts.indexOfLast { it <= index }
        val lunarMonth = 9 + offset
        val hijri = HijriDate(1447 + lunarMonth / 12, lunarMonth % 12 + 1, index - starts[offset] + 1)
        val key = month * 100 + day
        val occasions = buildList {
            addAll(lunarOccasions[hijri.month * 100 + hijri.day].orEmpty())
            addAll(solarOccasions[key].orEmpty())
            addAll(annualOccasions[year * 10000 + key].orEmpty())
        }
        return PublishedDay(hijri, key in holidays.getValue(year), occasions)
    }
}
