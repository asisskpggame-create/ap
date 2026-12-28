package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AddTransactionStateTest {
    private val id = TransactionId("t1")
    private val day = LocalDate(2026, 12, 19)
    private val a = AccountId("a")
    private val b = AccountId("b")

    private fun expense(text: String = "1000", account: AccountId? = a) =
        AddTransactionInput(TransactionKind.EXPENSE, amountText = text, accountId = account, date = day)

    private fun invalid(input: AddTransactionInput) =
        assertIs<AddTransactionValidation.Invalid>(validateAddTransaction(input, id)).errors

    @Test fun validExpenseIsBuiltInRials() {
        val result = assertIs<AddTransactionValidation.Valid>(validateAddTransaction(expense("1,000"), id))
        val tx = assertIs<Expense>(result.transaction)
        assertEquals(Money.of(1_000, MoneyUnit.TOMAN), tx.amount)
        assertEquals(10_000L, tx.amount.amountMinor) // toman -> rial x10
        assertEquals(a, tx.accountId)
        assertEquals(day, tx.date)
    }

    @Test fun persianDigitsAndSeparatorAreAccepted() {
        val result = assertIs<AddTransactionValidation.Valid>(validateAddTransaction(expense("۱٬۵۰۰"), id))
        assertEquals(15_000L, result.transaction.amount.amountMinor)
    }

    @Test fun incomeBuildsIncome() {
        val input = expense().copy(kind = TransactionKind.INCOME)
        assertIs<Income>(assertIs<AddTransactionValidation.Valid>(validateAddTransaction(input, id)).transaction)
    }

    @Test fun blankAmountIsRequiredNotZero() {
        assertEquals(mapOf(TransactionField.AMOUNT to FieldError.REQUIRED), invalid(expense("   ")))
    }

    @Test fun garbageNegativeAndZeroAmountsAreInvalidNeverZero() {
        for (text in listOf("abc", "-5", "0", "۰", "1.2.3", "12x")) {
            assertEquals(mapOf(TransactionField.AMOUNT to FieldError.INVALID_AMOUNT), invalid(expense(text)), "text=$text")
        }
    }

    @Test fun subRialFractionIsInvalid() {
        // 0.05 toman = 0.5 rial: not representable, must be refused rather than rounded.
        assertEquals(FieldError.INVALID_AMOUNT, invalid(expense("0.05"))[TransactionField.AMOUNT])
    }

    @Test fun overflowIsInvalid() {
        assertEquals(FieldError.INVALID_AMOUNT, invalid(expense("99999999999999999999"))[TransactionField.AMOUNT])
    }

    @Test fun missingAccountIsRequired() {
        assertEquals(mapOf(TransactionField.ACCOUNT to FieldError.REQUIRED), invalid(expense(account = null)))
    }

    @Test fun allBadFieldsAreReportedTogether() {
        val errors = invalid(expense("x", account = null))
        assertEquals(setOf(TransactionField.AMOUNT, TransactionField.ACCOUNT), errors.keys)
    }

    @Test fun transferBuildsOnlyTransfer() {
        val input = AddTransactionInput(TransactionKind.TRANSFER, "500", a, b, day, category = "غذا")
        val tx = assertIs<AddTransactionValidation.Valid>(validateAddTransaction(input, id)).transaction
        val transfer = assertIs<Transfer>(tx)
        assertEquals(a, transfer.fromAccountId)
        assertEquals(b, transfer.toAccountId)
        assertEquals(null, transfer.category) // category is dropped for transfers
    }

    @Test fun transferToSameAccountIsRejected() {
        val input = AddTransactionInput(TransactionKind.TRANSFER, "500", a, a, day)
        assertEquals(mapOf(TransactionField.TO_ACCOUNT to FieldError.SAME_ACCOUNT), invalid(input))
    }

    @Test fun transferNeedsBothAccounts() {
        val input = AddTransactionInput(TransactionKind.TRANSFER, "500", null, null, day)
        assertEquals(
            mapOf(TransactionField.FROM_ACCOUNT to FieldError.REQUIRED, TransactionField.TO_ACCOUNT to FieldError.REQUIRED),
            invalid(input),
        )
    }

    @Test fun blankCategoryBecomesNullAndTextIsTrimmed() {
        val input = expense().copy(category = "  ", title = " قهوه ", note = " n ")
        val tx = assertIs<AddTransactionValidation.Valid>(validateAddTransaction(input, id)).transaction
        assertEquals(null, tx.category)
        assertEquals("قهوه", tx.title)
        assertEquals("n", tx.note)
    }
}
