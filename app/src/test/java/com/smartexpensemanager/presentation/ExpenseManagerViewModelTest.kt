package com.smartexpensemanager.presentation

import com.smartexpensemanager.domain.model.AddExpenseCommand
import com.smartexpensemanager.domain.model.Expense
import com.smartexpensemanager.domain.model.ExpenseCategory
import com.smartexpensemanager.domain.repository.ExpenseRepository
import com.smartexpensemanager.domain.usecase.AddExpenseUseCase
import com.smartexpensemanager.domain.usecase.ObserveExpensesUseCase
import com.smartexpensemanager.domain.usecase.SyncPendingExpensesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseManagerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeExpenseRepository()

    @Test
    fun `saving valid expense clears form and updates expense list`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onTitleChanged("Taxi")
        viewModel.onAmountChanged("18.50")
        viewModel.onCategorySelected(ExpenseCategory.Travel)
        viewModel.addExpense()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("", state.title)
        assertEquals("", state.amount)
        assertEquals(1, state.expenses.size)
        assertEquals(1850, state.expenses.single().amountMinor)
        assertEquals(1, state.pendingSyncCount)
    }

    @Test
    fun `sync marks pending expenses as synced`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        repository.seedPendingExpense()

        viewModel.syncPendingExpenses()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.expenses.all { it.isSynced })
    }

    private fun createViewModel() = ExpenseManagerViewModel(
        observeExpensesUseCase = ObserveExpensesUseCase(repository),
        addExpenseUseCase = AddExpenseUseCase(repository),
        syncPendingExpensesUseCase = SyncPendingExpensesUseCase(repository),
    )
}

private class FakeExpenseRepository : ExpenseRepository {
    private val expenses = MutableStateFlow<List<Expense>>(emptyList())
    private var nextId = 1L

    override fun observeExpenses(): Flow<List<Expense>> = expenses

    override suspend fun addExpense(command: AddExpenseCommand) {
        expenses.value = expenses.value + Expense(
            id = nextId++,
            title = command.title.trim(),
            category = command.category,
            amountMinor = command.amountMinor,
            currencyCode = command.currencyCode,
            spentAtEpochMillis = command.spentAtEpochMillis,
            isSynced = false,
        )
    }

    override suspend fun syncPendingExpenses(): Result<Unit> {
        expenses.value = expenses.value.map { it.copy(isSynced = true) }
        return Result.success(Unit)
    }

    fun seedPendingExpense() {
        expenses.value = listOf(
            Expense(
                id = nextId++,
                title = "Hotel",
                category = ExpenseCategory.Travel,
                amountMinor = 12_000,
                currencyCode = "USD",
                spentAtEpochMillis = 1_725_000_000_000,
                isSynced = false,
            ),
        )
    }
}
