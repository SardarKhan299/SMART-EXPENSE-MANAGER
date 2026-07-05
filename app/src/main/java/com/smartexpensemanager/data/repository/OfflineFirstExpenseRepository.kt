package com.smartexpensemanager.data.repository

import com.smartexpensemanager.data.local.ExpenseDao
import com.smartexpensemanager.data.remote.ExpenseApi
import com.smartexpensemanager.domain.model.AddExpenseCommand
import com.smartexpensemanager.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineFirstExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val expenseApi: ExpenseApi,
) : ExpenseRepository {
    override fun observeExpenses() = expenseDao.observeExpenses()
        .map { expenses -> expenses.map { it.toDomain() } }

    override suspend fun addExpense(command: AddExpenseCommand) {
        expenseDao.insertExpense(command.toEntity(nowEpochMillis = System.currentTimeMillis()))
    }

    override suspend fun syncPendingExpenses(): Result<Unit> = runCatching {
        expenseDao.getPendingExpenses().forEach { expense ->
            expenseApi.uploadExpense(expense.toSyncRequest())
            expenseDao.markSynced(expense.id)
        }
    }
}
