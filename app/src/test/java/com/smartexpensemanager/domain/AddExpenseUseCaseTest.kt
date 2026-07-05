package com.smartexpensemanager.domain

import com.smartexpensemanager.domain.model.AddExpenseCommand
import com.smartexpensemanager.domain.model.Expense
import com.smartexpensemanager.domain.model.ExpenseCategory
import com.smartexpensemanager.domain.repository.ExpenseRepository
import com.smartexpensemanager.domain.usecase.AddExpenseUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddExpenseUseCaseTest {
    private val repository = FakeExpenseRepository()
    private val useCase = AddExpenseUseCase(repository)

    @Test
    fun `adds trimmed valid expense`() = runTest {
        val result = useCase(validCommand(title = "  Coffee  "))

        assertTrue(result.isSuccess)
        assertEquals("Coffee", repository.commands.single().title)
    }

    @Test
    fun `rejects blank title`() = runTest {
        val result = useCase(validCommand(title = " "))

        assertTrue(result.isFailure)
        assertEquals(0, repository.commands.size)
    }

    @Test
    fun `rejects zero amount`() = runTest {
        val result = useCase(validCommand(amountMinor = 0))

        assertTrue(result.isFailure)
        assertEquals(0, repository.commands.size)
    }

    private fun validCommand(
        title: String = "Lunch",
        amountMinor: Long = 1299,
    ) = AddExpenseCommand(
        title = title,
        category = ExpenseCategory.Food,
        amountMinor = amountMinor,
        currencyCode = "USD",
        spentAtEpochMillis = 1_725_000_000_000,
    )
}

private class FakeExpenseRepository : ExpenseRepository {
    val commands = mutableListOf<AddExpenseCommand>()
    private val expenses = MutableStateFlow<List<Expense>>(emptyList())

    override fun observeExpenses(): Flow<List<Expense>> = expenses

    override suspend fun addExpense(command: AddExpenseCommand) {
        commands += command
    }

    override suspend fun syncPendingExpenses(): Result<Unit> = Result.success(Unit)
}
