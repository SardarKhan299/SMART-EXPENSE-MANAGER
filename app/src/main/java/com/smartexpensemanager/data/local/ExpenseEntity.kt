package com.smartexpensemanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartexpensemanager.domain.model.ExpenseCategory

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: ExpenseCategory,
    val amountMinor: Long,
    val currencyCode: String,
    val spentAtEpochMillis: Long,
    val isSynced: Boolean,
    val updatedAtEpochMillis: Long,
)
