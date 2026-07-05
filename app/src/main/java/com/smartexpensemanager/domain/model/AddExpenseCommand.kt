package com.smartexpensemanager.domain.model

data class AddExpenseCommand(
    val title: String,
    val category: ExpenseCategory,
    val amountMinor: Long,
    val currencyCode: String,
    val spentAtEpochMillis: Long,
)
