package com.smartexpensemanager.domain.model

data class Expense(
    val id: Long,
    val title: String,
    val category: ExpenseCategory,
    val amountMinor: Long,
    val currencyCode: String,
    val spentAtEpochMillis: Long,
    val isSynced: Boolean,
)

enum class ExpenseCategory {
    Food,
    Travel,
    Office,
    Utilities,
    Other,
}
