package com.smartexpensemanager.domain.usecase

import com.smartexpensemanager.domain.model.AddExpenseCommand
import com.smartexpensemanager.domain.repository.ExpenseRepository
import javax.inject.Inject

class AddExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {
    suspend operator fun invoke(command: AddExpenseCommand): Result<Unit> {
        return when {
            command.title.isBlank() -> Result.failure(IllegalArgumentException("Title is required"))
            command.amountMinor <= 0 -> Result.failure(IllegalArgumentException("Amount must be greater than zero"))
            command.currencyCode.length != 3 -> Result.failure(IllegalArgumentException("Currency must be ISO 4217"))
            else -> runCatching { expenseRepository.addExpense(command.copy(title = command.title.trim())) }
        }
    }
}
