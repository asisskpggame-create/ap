package com.lifeos.core.data.entity

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AccountMapperTest {
    @Test
    fun roundTripFullAccount() {
        val acc = Account(
            AccountId("a1"), "بانک ملی", AccountType.BANK_ACCOUNT,
            openingBalance = Money(12_500_000), bankName = "ملی", cardLastFour = "1234", isArchived = true,
        )
        assertEquals(acc, acc.toEntity().toDomain())
    }

    @Test
    fun roundTripMinimalAccountKeepsNulls() {
        val acc = Account(AccountId("a2"), "نقد", AccountType.CASH)
        val entity = acc.toEntity()
        assertNull(entity.bankName)
        assertNull(entity.cardLastFour)
        assertEquals(0L, entity.openingBalanceMinor)
        assertEquals(acc, entity.toDomain())
    }

    @Test
    fun negativeOpeningBalanceSurvives() {
        val acc = Account(AccountId("a3"), "کارت اعتباری", AccountType.BANK_ACCOUNT, openingBalance = Money(-5_000))
        assertEquals(Money(-5_000), acc.toEntity().toDomain().openingBalance)
    }

    @Test
    fun typeIsStoredByName() {
        assertEquals("WALLET", Account(AccountId("a4"), "x", AccountType.WALLET).toEntity().type)
    }

    @Test
    fun unknownTypeFailsLoudly() {
        val bad = Account(AccountId("a5"), "x", AccountType.CASH).toEntity().copy(type = "SAFE")
        assertFailsWith<IllegalArgumentException> { bad.toDomain() }
    }
}
