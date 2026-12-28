package com.lifeos.core.common

/** Single place for digit normalisation (Persian ۰-۹ and Arabic-Indic ٠-٩ <-> ASCII). Pure commonMain. */
object PersianDigits {

    /** Persian and Arabic-Indic digits -> ASCII; all other characters untouched. */
    fun normalize(input: String): String = buildString(input.length) {
        for (ch in input) {
            append(
                when (ch) {
                    in '۰'..'۹' -> '0' + (ch - '۰')
                    in '٠'..'٩' -> '0' + (ch - '٠')
                    else -> ch
                },
            )
        }
    }

    /** ASCII digits -> Persian digits; all other characters untouched. */
    fun toPersian(input: String): String = buildString(input.length) {
        for (ch in input) append(if (ch in '0'..'9') '۰' + (ch - '0') else ch)
    }
}
