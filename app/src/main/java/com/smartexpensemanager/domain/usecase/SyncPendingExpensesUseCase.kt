package com.smartexpensemanager.domain.usecase

import com.smartexpensemanager.domain.repository.ExpenseRepository
import javax.inject.Inject

class SyncPendingExpensesUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {
    suspend operator fun invoke(): Result<Unit> = expenseRepository.syncPendingExpenses()
}
