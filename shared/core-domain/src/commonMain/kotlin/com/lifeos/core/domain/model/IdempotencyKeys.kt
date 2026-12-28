package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money
import okio.ByteString.Companion.encodeUtf8

/** Builds [IdempotencyKey]s. Pure and deterministic: the same input always gives the same key (no clock/randomness). */
object IdempotencyKeys {
    /** Lower-case hex SHA-256 of the UTF-8 bytes of [text] (64 chars). Uses okio; no hand-written crypto. */
    fun sha256Hex(text: String): String = text.encodeUtf8().sha256().hex()

    /**
     * Key for an SMS-derived transaction. Same payload rule as the old project:
     * `bank_direction_amount_accountOrCard_reference`, where the CALLER picks [reference] as the tracking code, else the
     * date-time text, else the first 40 chars of the cleaned message. Any difference in bank, direction, amount,
     * card/account or reference gives a different key. [amount] is in rials (amountMinor).
     *
     * The message text itself is never stored or logged here; only its hash leaves this function.
     */
    fun forSms(
        bank: String,
        direction: String,
        amount: Money,
        accountOrCard: String?,
        reference: String,
    ): IdempotencyKey {
        requireNotBlank(bank, "bank")
        requireNotBlank(direction, "direction")
        requireNotBlank(reference, "reference")
        val payload = "${bank}_${direction}_${amount.amountMinor}_${accountOrCard.orEmpty()}_$reference"
        return IdempotencyKey(sha256Hex(payload))
    }
}
