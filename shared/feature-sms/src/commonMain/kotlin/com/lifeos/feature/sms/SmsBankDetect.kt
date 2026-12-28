package com.lifeos.feature.sms

/**
 * Names the bank a message is from, by its TEXT only (P2-1e). Ported from the legacy `detectBank`; the order of the
 * checks is the legacy order (earlier checks win, e.g. "ویپاد (پاسارگاد)" is VEPOD) and the phrases are unchanged.
 * Returns [BankType.UNKNOWN] when the text names no bank; it never returns [BankType.CUSTOM].
 *
 * What is NOT here (PROGRESS D-42): the legacy function also read the user's configured sender numbers, to
 * (a) pick BLUBANK_POL instead of BLUBANK, and (b) name the bank of a message whose text has no bank name. That needs
 * the immutable `SmsEngineConfig` (P2-1n/o) and moves into `parse` (P2-1q). Here a Blu message gives BLUBANK and a
 * nameless message gives UNKNOWN. A sender alone must never decide a bank (see [BankType]).
 *
 * Many phrases are broad (PROGRESS D-44), so a text that merely mentions another bank can be attributed wrongly;
 * the sender policy (P2-1o) is the safeguard.
 */
fun detectBankFromText(text: String): BankType {
    val t = normalizeSmsText(text)
    if (t.contains("رفاه") || (t.contains("بمانده") && t.contains("R"))) return BankType.REFAH
    if (t.contains("انتقال پل") || (t.contains("بلو") && t.contains("پل"))) return BankType.BLUBANK_POL
    if (t.contains("بلوبانک") || t.contains("از حساب شما پرید") || t.contains("به حساب شما نشست") ||
        (t.startsWith("بلو") && t.lines().size > 1)
    ) {
        return BankType.BLUBANK
    }
    if (t.contains("ویپاد") || t.contains("wepod") || t.contains("311.8000")) return BankType.VEPOD
    if (t.contains("پاسارگاد")) return BankType.PASARGAD

    if (t.contains("توسعه صادرات")) return BankType.TOSEE_SADERAT
    val saderatAlgebraic = Regex("^[0-9]{10,16}\\s*\\n\\s*([0-9,]+)[+-]", RegexOption.MULTILINE)
    if (saderatAlgebraic.containsMatchIn(t) || t.contains("صادرات") || t.contains("سامانه سپهر")) return BankType.SADERAT

    if (t.contains("کوثر") || t.contains("505801")) return BankType.KOSAR
    if (t.contains("ملل") || t.contains("عسکریه") || t.contains("606256")) return BankType.MELAL
    if (t.contains("نور") && t.contains("ملی")) return BankType.NOOR

    if (t.contains("ملی ایران") || t.contains("بانک ملی") || t.contains("سداد")) return BankType.MELLI
    if (t.contains("ملت") || t.contains("بهسازان") || t.contains("610433")) return BankType.MELLAT
    if (t.contains("تجارت") || t.contains("*بانک تجارت*")) return BankType.TEJARAT
    if (t.contains("سپه") || t.contains("589210") || t.contains("ردیف:")) return BankType.SEPAH
    if (t.contains("مسکن") || t.contains("ناواکو")) return BankType.MASKAN
    if (t.contains("کشاورزی") || t.contains("مهرگستر") || t.contains("603770") || t.contains("639217")) return BankType.KESHAVARZI
    if (t.contains("توسعه تعاون") || t.contains("502908")) return BankType.TOSEE_TAAVON
    if (t.contains("صنعت و معدن")) return BankType.SANAT_MADAN
    if (t.contains("پست بانک") || t.contains("627760")) return BankType.POST_BANK
    if (t.contains("مهر ایران")) return BankType.MEHR_IRAN
    if (t.contains("رسالت")) return BankType.RESALAT
    if (t.replace("سامانه", "").contains("سامان") || t.contains("کد ارجاع:") || t.contains("621986")) return BankType.SAMAN
    if (t.contains("پارسیان") || t.contains("لوتوس")) return BankType.PARSIAN
    if (t.contains("آینده") || t.contains("توسن")) return BankType.AYANDEH
    if (t.contains("شهر") || t.contains("shahr") || t.contains("504706") || t.contains("کد رهگیری:")) return BankType.SHAHR
    if (t.contains("گردشگری") || t.contains("کد مرجع:")) return BankType.GARDESHGARI
    if (t.contains("اقتصاد نوین") || t.contains("627412")) return BankType.EGHTESAD_NOVIN
    if (t.contains("سینا") || t.contains("شماره ارجاع:")) return BankType.SINA
    if (t.contains("بانک دی") || t.contains("دی\n") || t.contains("502938")) return BankType.DAY
    if (t.contains("کارآفرین") || t.contains("مانده حساب:")) return BankType.KARAFARIN
    if (t.contains("ایران زمین") || t.contains("505785")) return BankType.IRAN_ZAMIN
    if (t.contains("سرمایه") || t.contains("639607")) return BankType.SARMAYE
    if (t.contains("خاورمیانه") || t.contains("شناسه پیگیری:")) return BankType.KHAVARMIANEH

    return BankType.UNKNOWN
}
