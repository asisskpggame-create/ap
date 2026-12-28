package com.lifeos.feature.sms

/**
 * Banks the SMS engine can recognise (P2-1a). The entries and [defaultSenders] are ported UNCHANGED from the legacy
 * `BankType`; everything meant for the screen (Persian display names, brand colours) is left out on purpose, because
 * domain code carries no UI text (cheat-sheet rule 8). Mapping a bank to its name/colour is the UI layer's job
 * (PROGRESS D-43).
 *
 * [defaultSenders] are well-known sender numbers/names of the bank. They are only a SUGGESTION: the same number can
 * appear for two entries (e.g. BLUBANK and BLUBANK_POL), so a sender never identifies a bank on its own.
 * The legacy `requireSenderMatchByDefault` flag was `false` for every bank and nothing read it, so it was not ported.
 */
enum class BankType(val defaultSenders: List<String> = emptyList()) {
    MELLI(listOf("98300017", "986000", "6000")),
    BLUBANK(listOf("982000", "BLUBANK", "30009601")),
    BLUBANK_POL(listOf("30009601", "982000", "BLUBANK")),
    GARDESHGARI(listOf("98200064", "200064")),
    SADERAT(listOf("98300060", "300060")),
    MELLAT(listOf("98200033", "200033")),
    TEJARAT(listOf("98200070", "200070")),
    KESHAVARZI(listOf("98200077", "200077")),
    SAMAN(listOf("9820000", "20000")),
    PASARGAD(listOf("982000500", "2000500")),
    REFAH(listOf("98300007", "300007")),
    MASKAN(listOf("98300014", "300014")),
    SEPAH(listOf("98300015", "300015")),
    VEPOD(listOf("Wepod", "982000500")),
    TOSEE_TAAVON,
    SANAT_MADAN,
    TOSEE_SADERAT,
    POST_BANK,
    MEHR_IRAN,
    RESALAT,
    PARSIAN,
    AYANDEH,
    SHAHR,
    EGHTESAD_NOVIN,
    SINA,
    DAY,
    KARAFARIN,
    IRAN_ZAMIN,
    SARMAYE,
    KHAVARMIANEH,
    MELAL,
    KOSAR,
    NOOR,
    CUSTOM,
    UNKNOWN;
}

/**
 * What a bank message says happened to the account's money (P2-1a).
 *
 * The legacy enum also had an `isExpense` flag that was `true` for the three TRANSFER_* values. That contradicts the
 * rule "a transfer is neither income nor expense", so the flag is NOT ported: turning a direction into a transaction
 * type is done once, explicitly, by the parse rules (P2-2g). [UNKNOWN] means the text did not say; it must never be
 * treated as an expense or auto-registered.
 */
enum class SmsTransactionDirection {
    WITHDRAWAL,
    PURCHASE,
    DEPOSIT,
    TRANSFER_POL,
    TRANSFER_PAYA,
    TRANSFER_CARD,
    UNKNOWN,
}

/** Unit the message wrote its amount in. [UNKNOWN] must lead to a review by the user, never to a guessed unit. */
enum class DetectedCurrencyUnit {
    RIAL,
    TOMAN,
    UNKNOWN,
}
