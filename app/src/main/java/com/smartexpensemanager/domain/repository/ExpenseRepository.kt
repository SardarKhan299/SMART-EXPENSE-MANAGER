package com.smartexpensemanager.domain.repository

import com.smartexpensemanager.domain.model.AddExpenseCommand
import com.smartexpensemanager.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpenses(): Flow<List<Expense>>
    suspend fun addExpense(command: AddExpenseCommand)
    suspend fun syncPendingExpenses(): Result<Unit>
}
