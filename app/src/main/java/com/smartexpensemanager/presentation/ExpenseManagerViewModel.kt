package com.smartexpensemanager.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpensemanager.domain.model.AddExpenseCommand
import com.smartexpensemanager.domain.model.ExpenseCategory
import com.smartexpensemanager.domain.usecase.AddExpenseUseCase
import com.smartexpensemanager.domain.usecase.ObserveExpensesUseCase
import com.smartexpensemanager.domain.usecase.SyncPendingExpensesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class ExpenseManagerViewModel @Inject constructor(
    observeExpensesUseCase: ObserveExpensesUseCase,
    private val addExpenseUseCase: AddExpenseUseCase,
    private val syncPendingExpensesUseCase: SyncPendingExpensesUseCase,
) : ViewModel() {
    private val formState = MutableStateFlow(ExpenseUiState())

    val uiState = combine(
        observeExpensesUseCase(),
        formState,
    ) { expenses, form ->
        form.copy(expenses = expenses)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseUiState(),
    )

    fun onTitleChanged(value: String) {
        formState.update { it.copy(title = value, message = null) }
    }

    fun onAmountChanged(value: String) {
        formState.update { it.copy(amount = value.filter { char -> char.isDigit() || char == '.' }, message = null) }
    }

    fun onCurrencyChanged(value: String) {
        formState.update { it.copy(currencyCode = value.take(3).uppercase(), message = null) }
    }

    fun onCategorySelected(category: ExpenseCategory) {
        formState.update { it.copy(selectedCategory = category, message = null) }
    }

    fun addExpense() {
        val current = formState.value
        val amountMinor = current.amount.toMinorUnits()
        viewModelScope.launch {
            val result = addExpenseUseCase(
                AddExpenseCommand(
                    title = current.title,
                    category = current.selectedCategory,
                    amountMinor = amountMinor,
                    currencyCode = current.currencyCode,
                    spentAtEpochMillis = System.currentTimeMillis(),
                ),
            )
            formState.update {
                if (result.isSuccess) {
                    it.copy(title = "", amount = "", message = "Expense saved locally")
                } else {
                    it.copy(message = result.exceptionOrNull()?.message ?: "Unable to save expense")
                }
            }
        }
    }

    fun syncPendingExpenses() {
        viewModelScope.launch {
            formState.update { it.copy(isSyncing = true, message = null) }
            val result = syncPendingExpensesUseCase()
            formState.update {
                it.copy(
                    isSyncing = false,
                    message = if (result.isSuccess) "Pending expenses synced" else "Sync failed. Will retry later.",
                )
            }
        }
    }
}

private fun String.toMinorUnits(): Long {
    return runCatching {
        BigDecimal(this)
            .setScale(2, RoundingMode.HALF_UP)
            .movePointRight(2)
            .longValueExact()
    }.getOrDefault(0)
}
