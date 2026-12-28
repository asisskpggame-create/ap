package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType

/**
 * Room row for [Account] (table `accounts`). Money is stored as rials (`Long`); the enum is stored by NAME,
 * never by ordinal, so reordering the enum can't corrupt data. Current balance is derived, never stored (P1-2c).
 */
@Entity(tableName = "accounts")
@kotlinx.serialization.Serializable
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val openingBalanceMinor: Long,
    val bankName: String?,
    val cardLastFour: String?,
    val isArchived: Boolean,
)

fun Account.toEntity(): AccountEntity = AccountEntity(
    id = id.value,
    name = name,
    type = type.name,
    openingBalanceMinor = openingBalance.amountMinor,
    bankName = bankName,
    cardLastFour = cardLastFour,
    isArchived = isArchived,
)

/** Throws [IllegalArgumentException] for an unknown [AccountEntity.type] (corrupt row) instead of guessing. */
fun AccountEntity.toDomain(): Account = Account(
    id = AccountId(id),
    name = name,
    type = AccountType.valueOf(type),
    openingBalance = Money(openingBalanceMinor),
    bankName = bankName,
    cardLastFour = cardLastFour,
    isArchived = isArchived,
)
