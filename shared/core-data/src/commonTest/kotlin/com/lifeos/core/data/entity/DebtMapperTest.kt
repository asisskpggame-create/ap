package com.lifeos.core.data.entity

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DebtMapperTest {
    private val d = LocalDate(2026, 12, 19)

    private fun debt(vararg payments: Long, due: LocalDate? = null) = Debt(
        DebtId("d1"), "وام", DebtKind.OWED_BY_ME, "علی", Money(1_000), due,
        payments.mapIndexed { i, p -> DebtPayment(DebtPaymentId("p$i"), d.plus(i), Money(p)) },
    )

    private fun LocalDate.plus(days: Int) = LocalDate.fromEpochDays(toEpochDays() + days)

    private fun roundTrip(x: Debt) = x.toEntity().toDomain(x.toPaymentEntities())

    @Test
    fun roundTripWithPaymentsAndDueDate() {
        val x = debt(100, 250, due = LocalDate(2027, 1, 10))
        assertEquals(x, roundTrip(x))
        assertEquals(Money(650), roundTrip(x).remaining)
    }

    @Test
    fun roundTripWithoutPaymentsKeepsNullDueDate() {
        val x = debt()
        assertNull(x.toEntity().dueDate)
        assertTrue(x.toPaymentEntities().isEmpty())
        assertEquals(x, roundTrip(x))
    }

    @Test
    fun paymentOrderSurvivesShuffledRows() {
        val x = debt(100, 200, 300)
        val shuffled = x.toPaymentEntities().reversed()
        assertEquals(x, x.toEntity().toDomain(shuffled))
    }

    @Test
    fun settledIsDerivedNotStored() {
        val x = debt(1_000)
        assertTrue(roundTrip(x).isSettled)
        assertEquals(DebtKind.OWED_BY_ME.name, x.toEntity().kind)
    }

    @Test
    fun corruptDataFailsLoudly() {
        val x = debt(100)
        val header = x.toEntity()
        assertFailsWith<IllegalArgumentException> { header.copy(kind = "GIFT").toDomain(x.toPaymentEntities()) }
        assertFailsWith<IllegalArgumentException> {
            header.toDomain(x.toPaymentEntities().map { it.copy(debtId = "other") })
        }
        assertFailsWith<IllegalArgumentException> { header.copy(totalMinor = 50).toDomain(x.toPaymentEntities()) }
    }
}
