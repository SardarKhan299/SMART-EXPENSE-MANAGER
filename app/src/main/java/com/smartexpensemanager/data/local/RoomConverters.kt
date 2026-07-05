package com.smartexpensemanager.data.local

import androidx.room.TypeConverter
import com.smartexpensemanager.domain.model.ExpenseCategory

class RoomConverters {
    @TypeConverter
    fun expenseCategoryToString(category: ExpenseCategory): String = category.name

    @TypeConverter
    fun stringToExpenseCategory(value: String): ExpenseCategory = ExpenseCategory.valueOf(value)
}
