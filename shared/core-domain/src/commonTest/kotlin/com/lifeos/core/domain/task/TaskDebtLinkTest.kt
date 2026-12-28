package com.lifeos.core.domain.task

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.repository.DebtRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** P4-4b (ROADMAP P4-4): ticking a task that is linked to a debt must NEVER record a payment. */
class TaskDebtLinkTest {
    /** Counts every write; any write at all is a failure of this rule. */
    private class SpyDebts(private val debt: Debt) : DebtRepository {
        var writes = 0
        override suspend fun getAll(): AppResult<List<Debt>> = AppResult.Success(listOf(debt))
        override suspend fun getById(id: DebtId): AppResult<Debt> = AppResult.Success(debt)
        override suspend fun upsert(debt: Debt): AppResult<Unit> { writes++; return AppResult.Success(Unit) }
        override suspend fun addPayment(debtId: DebtId, payment: DebtPayment): AppResult<Unit> { writes++; return AppResult.Success(Unit) }
        override suspend fun delete(id: DebtId): AppResult<Unit> { writes++; return AppResult.Failure(AppError.Storage("unused")) }
    }

    @Test
    fun completingALinkedTaskWritesNothingToTheDebt() = runTest {
        val debtId = DebtId("d1")
        val debt = Debt(debtId, "وام", DebtKind.OWED_BY_ME, "علی", Money(1_000_000L))
        val task = Task(TaskId("t1"), "پرداخت قسط", TaskCategory.FINANCE, TaskPriority.HIGH, linkedDebtId = debtId)
        val debts = SpyDebts(debt)
        val tasks = FakeTasks(task)

        val result = TaskCompletion(tasks, FakeReminders(), FakeScheduler())
            .complete(task.id, LocalDate(2026, 12, 20), 1L)

        assertTrue(result.isSuccess)
        assertEquals(task.linkedDebtId, tasks.rows.getValue(task.id).linkedDebtId)
        assertEquals(0, debts.writes)
        assertTrue(debt.payments.isEmpty())
    }
}
