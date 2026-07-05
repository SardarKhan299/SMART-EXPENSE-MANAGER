package com.smartexpensemanager.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartexpensemanager.domain.model.Expense
import com.smartexpensemanager.domain.model.ExpenseCategory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExpenseManagerRoute(
    viewModel: ExpenseManagerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExpenseManagerScreen(
        uiState = uiState,
        onTitleChanged = viewModel::onTitleChanged,
        onAmountChanged = viewModel::onAmountChanged,
        onCurrencyChanged = viewModel::onCurrencyChanged,
        onCategorySelected = viewModel::onCategorySelected,
        onAddExpense = viewModel::addExpense,
        onSync = viewModel::syncPendingExpenses,
    )
}

@Composable
fun ExpenseManagerScreen(
    uiState: ExpenseUiState,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onCurrencyChanged: (String) -> Unit,
    onCategorySelected: (ExpenseCategory) -> Unit,
    onAddExpense: () -> Unit,
    onSync: () -> Unit,
) {
    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Header(
                    totalMinor = uiState.totalMinor,
                    currencyCode = uiState.currencyCode,
                    pendingSyncCount = uiState.pendingSyncCount,
                    isSyncing = uiState.isSyncing,
                    onSync = onSync,
                )
            }
            item {
                ExpenseForm(
                    uiState = uiState,
                    onTitleChanged = onTitleChanged,
                    onAmountChanged = onAmountChanged,
                    onCurrencyChanged = onCurrencyChanged,
                    onCategorySelected = onCategorySelected,
                    onAddExpense = onAddExpense,
                )
            }
            uiState.message?.let { message ->
                item {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (uiState.expenses.isEmpty()) {
                item {
                    EmptyState()
                }
            } else {
                items(uiState.expenses, key = { it.id }) { expense ->
                    ExpenseRow(expense = expense)
                }
            }
        }
    }
}

@Composable
private fun Header(
    totalMinor: Long,
    currencyCode: String,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    onSync: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "Smart Expense Manager",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Total spend: ${formatMoney(totalMinor, currencyCode)}",
                style = MaterialTheme.typography.titleMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = onSync,
                    label = { Text("$pendingSyncCount pending sync") },
                )
                TextButton(
                    enabled = !isSyncing,
                    onClick = onSync,
                ) {
                    Text(if (isSyncing) "Syncing" else "Sync now")
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ExpenseForm(
    uiState: ExpenseUiState,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onCurrencyChanged: (String) -> Unit,
    onCategorySelected: (ExpenseCategory) -> Unit,
    onAddExpense: () -> Unit,
) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Add expense",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChanged,
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = uiState.amount,
                    onValueChange = onAmountChanged,
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = uiState.currencyCode,
                    onValueChange = onCurrencyChanged,
                    label = { Text("Currency") },
                    modifier = Modifier.weight(0.7f),
                    singleLine = true,
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpenseCategory.entries.forEach { category ->
                    FilterChip(
                        selected = uiState.selectedCategory == category,
                        onClick = { onCategorySelected(category) },
                        label = { Text(category.name) },
                    )
                }
            }
            Button(
                onClick = onAddExpense,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save expense")
            }
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = formatMoney(expense.amountMinor, expense.currencyCode),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(text = "${expense.category.name} · ${formatDate(expense.spentAtEpochMillis)}")
            Text(
                text = if (expense.isSynced) "Synced" else "Saved offline",
                color = if (expense.isSynced) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.tertiary
                },
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "No expenses yet. Add the first one to verify local persistence.",
            modifier = Modifier.padding(20.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

private fun formatMoney(amountMinor: Long, currencyCode: String): String {
    return runCatching {
        NumberFormat.getCurrencyInstance().apply {
            currency = java.util.Currency.getInstance(currencyCode)
        }.format(amountMinor / 100.0)
    }.getOrElse {
        "%.2f %s".format(Locale.US, amountMinor / 100.0, currencyCode)
    }
}

private fun formatDate(epochMillis: Long): String {
    return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(epochMillis))
}
