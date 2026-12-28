package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money

/** Labels for UI live in resources (ROADMAP §3 ✅10), not here. */
enum class AccountType { CASH, BANK_ACCOUNT, WALLET, OTHER }

/**
 * A place money lives. The CURRENT balance is derived (openingBalance + transactions, P1-2) and never stored.
 * [cardLastFour] is the only card identifier we keep: never a full card/account number (ROADMAP §6).
 */
data class Account(
    val id: AccountId,
    val name: String,
    val type: AccountType,
    val openingBalance: Money = Money.zero(),
    val bankName: String? = null,
    val cardLastFour: String? = null,
    val isArchived: Boolean = false,
) {
    init {
        requireNotBlank(name, "Account name")
        require(cardLastFour == null || LAST_FOUR.matches(cardLastFour)) { "cardLastFour must be exactly 4 ASCII digits" }
    }

    private companion object {
        val LAST_FOUR = Regex("^[0-9]{4}$")
    }
}
