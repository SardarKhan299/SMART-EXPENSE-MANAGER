package com.smartexpensemanager.presentation

import com.smartexpensemanager.domain.model.Expense
import com.smartexpensemanager.domain.model.ExpenseCategory

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val title: String = "",
    val amount: String = "",
    val currencyCode: String = "USD",
    val selectedCategory: ExpenseCategory = ExpenseCategory.Food,
    val isSyncing: Boolean = false,
    val message: String? = null,
) {
    val totalMinor: Long = expenses.sumOf { it.amountMinor }
    val pendingSyncCount: Int = expenses.count { !it.isSynced }
}
