package com.lifeos.feature.sms

import com.lifeos.core.common.PersianDigits

/**
 * The ONE place that turns raw SMS text into the form every SMS rule matches against (PROGRESS D-39):
 * Persian/Arabic-Indic digits -> ASCII (via [PersianDigits], the project's single digit normaliser) and Arabic
 * kaf/yeh -> Persian kaf/yeh. Case, spacing and line breaks are NOT touched: some rules depend on them.
 *
 * The legacy engine did the same in `normalizeDigits`, once at the start of `parse`. The new rule functions call this
 * themselves so a caller cannot forget it; it is idempotent, so calling it twice is harmless.
 *
 * The letter folds are written as escapes so the two look-alike pairs cannot be mixed up:
 * U+0643 -> U+06A9 (kaf) and U+064A -> U+06CC (yeh).
 */
internal fun normalizeSmsText(text: String): String =
    PersianDigits.normalize(text).replace('\u0643', '\u06A9').replace('\u064A', '\u06CC')
        .replace('٬', ',').replace('،', ',').replace("﷼", "ریال")
