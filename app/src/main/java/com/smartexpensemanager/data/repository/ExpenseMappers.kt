package com.smartexpensemanager.data.repository

import com.smartexpensemanager.data.local.ExpenseEntity
import com.smartexpensemanager.data.remote.ExpenseSyncRequest
import com.smartexpensemanager.domain.model.AddExpenseCommand
import com.smartexpensemanager.domain.model.Expense

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    title = title,
    category = category,
    amountMinor = amountMinor,
    currencyCode = currencyCode,
    spentAtEpochMillis = spentAtEpochMillis,
    isSynced = isSynced,
)

fun AddExpenseCommand.toEntity(nowEpochMillis: Long) = ExpenseEntity(
    title = title,
    category = category,
    amountMinor = amountMinor,
    currencyCode = currencyCode.uppercase(),
    spentAtEpochMillis = spentAtEpochMillis,
    isSynced = false,
    updatedAtEpochMillis = nowEpochMillis,
)

fun ExpenseEntity.toSyncRequest() = ExpenseSyncRequest(
    localId = id,
    title = title,
    category = category.name,
    amountMinor = amountMinor,
    currencyCode = currencyCode,
    spentAtEpochMillis = spentAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)
