package com.lifeos.core.data

import com.lifeos.core.common.money.Money
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AppDatabaseSmokeTest {
    @Test
    fun insertAndReadOneAccount() = runTest {
        val db = newInMemoryDatabase()
        try {
            val acc = Account(AccountId("a1"), "بانک ملی", AccountType.BANK_ACCOUNT, Money(5_000), "ملی", "1234")
            db.accountDao().insert(acc.toEntity())
            assertEquals(acc, db.accountDao().getById("a1")?.toDomain())
            assertEquals(listOf(acc), db.accountDao().getAll().map { it.toDomain() })
        } finally {
            db.close()
        }
    }

    @Test
    fun archiveFlipsFlag() = runTest {
        val db = newInMemoryDatabase()
        try {
            val acc = Account(AccountId("a2"), "نقد", AccountType.CASH)
            db.accountDao().insert(acc.toEntity())
            db.accountDao().archive("a2")
            assertEquals(true, db.accountDao().getById("a2")?.isArchived)
        } finally {
            db.close()
        }
    }
}
