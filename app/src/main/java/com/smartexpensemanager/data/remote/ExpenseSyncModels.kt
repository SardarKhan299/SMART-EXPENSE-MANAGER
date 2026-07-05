package com.smartexpensemanager.data.remote

data class ExpenseSyncRequest(
    val localId: Long,
    val title: String,
    val category: String,
    val amountMinor: Long,
    val currencyCode: String,
    val spentAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

data class ExpenseSyncResponse(
    val serverId: String,
    val syncedAtEpochMillis: Long,
)
