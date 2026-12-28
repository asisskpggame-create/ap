package com.lifeos.feature.sms

/** Words that make the number after them a card/account mention by themselves. */
private val CARD_LABELS = setOf("کارت", "حساب", "سپرده")

/** Right before a label these make it a BALANCE phrase (`مانده حساب: 9100000`), not a card. */
private val BALANCE_WORDS = listOf("مانده", "موجودی")

// Legacy `extractAccountOrCard` pattern: a label, then a run of digits / `*` / `.` / `-`. The legacy alternation also
// listed "به کارت", "از حساب", ... which only changed where a match started, never the number found, so they are
// dropped. New: the number must not be followed by another digit, `,` or `/` (so `1500,000` is not read as `1500`).
private val CARD_MENTION = Regex("(کارت|حساب|سپرده|به|از)[:\\s]+([0-9.*-]{4,28})(?![0-9,/])")

/** The last four characters of [token] (a trailing sentence dot/dash ignored) if they are all digits, else null. */
private fun visibleLastFourOrNull(token: String): String? {
    val tail = token.trimEnd('.', '-').takeLast(4)
    return tail.takeIf { it.length == 4 && it.all { c -> c in '0'..'9' } }
}

/** True when the 12 characters before [labelStart] end with a balance word (`مانده`, `موجودی`). */
private fun followsBalanceWord(text: String, labelStart: Int): Boolean {
    val before = text.substring(maxOf(0, labelStart - 12), labelStart).trimEnd()
    return BALANCE_WORDS.any { before.endsWith(it) }
}

/**
 * The LAST FOUR digits of the card/account number a bank message mentions (P2-1i), as exactly four ASCII digits (the
 * shape `Account.cardLastFour` accepts), or null. The full number is never returned or kept (ROADMAP §6, rule 9).
 *
 * A "mention" is a number after `کارت` / `حساب` / `سپرده`, or after a bare `به` / `از` ONLY when it is masked with `*`
 * (a bare `از 50000` is an amount, `به 0912-123-4567` is a phone number). The FIRST mention decides: if it shows no
 * last four (`610433******`, `****`) the answer is null, it does not fall to a later mention (that could be another
 * card). The digits are taken from the END of the number only when the number ENDS with four digits, so a masked
 * number never yields its first digits (`6104-33**-****` is not "6104").
 *
 * Differences from the legacy code (PROGRESS D-46): last four instead of the whole string (legacy also returned
 * `****` or `....` as a "card"); the bare `به`/`از` rule above; balance phrases are skipped; digits followed by `,`
 * or `/` are not a card; a trailing `.`/`-` is dropped. NOT solved: the first mention can be the OTHER side of a
 * transfer (`به حساب ۵۸۹۲۱۰`), and an account number is not told apart from a card number.
 */
fun extractCardLastFour(text: String): String? {
    val t = normalizeSmsText(text)
    for (m in CARD_MENTION.findAll(t)) {
        val labelled = m.groupValues[1] in CARD_LABELS
        val token = m.groupValues[2]
        if (labelled && followsBalanceWord(t, m.range.first)) continue
        if (!labelled && '*' !in token) continue
        return visibleLastFourOrNull(token)
    }
    return null
}
