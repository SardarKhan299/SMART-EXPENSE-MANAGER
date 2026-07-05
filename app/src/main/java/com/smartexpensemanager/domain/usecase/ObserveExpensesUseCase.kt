package com.smartexpensemanager.domain.usecase

import com.smartexpensemanager.domain.repository.ExpenseRepository
import javax.inject.Inject

class ObserveExpensesUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {
    operator fun invoke() = expenseRepository.observeExpenses()
}
