package com.smartexpensemanager.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface ExpenseApi {
    @POST("v1/expenses")
    suspend fun uploadExpense(@Body request: ExpenseSyncRequest): ExpenseSyncResponse
}
