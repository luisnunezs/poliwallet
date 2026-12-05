package com.poliwallet.presentation.feature.budgets

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poliwallet.R
import com.poliwallet.domain.model.BudgetPeriodType
import com.poliwallet.presentation.components.resolveCatalogText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    viewModel: BudgetsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val categoryOptions by viewModel.categoryOptions.collectAsStateWithLifecycle()
    val form by viewModel.formState.collectAsStateWithLifecycle()

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var budgetIdToDelete by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(form.saved) {
        if (form.saved) {
            showCreateDialog = false
            viewModel.onFormHandled()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.budgets_title)) })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                    )
                },
                text = { Text(text = stringResource(R.string.budgets_fab_add)) },
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            BudgetsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            BudgetsUiState.Empty -> {
                BudgetsEmptyState(
                    onCreateClick = { showCreateDialog = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }

            is BudgetsUiState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 8.dp,
                        end = 16.dp,
                        bottom = 88.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.items, key = { it.id }) { item ->
                        BudgetCard(
                            item = item,
                            onDeleteClick = { budgetIdToDelete = item.id },
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        NewBudgetDialog(
            categories = categoryOptions,
            amountErrorRes = form.amountErrorRes,
            generalErrorRes = form.generalErrorRes,
            isSaving = form.isSaving,
            onDismiss = {
                showCreateDialog = false
                viewModel.onFormHandled()
            },
            onConfirm = viewModel::onCreateClick,
        )
    }

    budgetIdToDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { budgetIdToDelete = null },
            title = { Text(text = stringResource(R.string.budgets_delete_title)) },
            text = { Text(text = stringResource(R.string.budgets_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onDeleteConfirmed(id)
                        budgetIdToDelete = null
                    },
                ) {
                    Text(text = stringResource(R.string.budgets_action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { budgetIdToDelete = null }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun BudgetsEmptyState(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_savings),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.budgets_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.budgets_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onCreateClick) {
            Text(text = stringResource(R.string.budgets_empty_cta))
        }
    }
}

@Composable
private fun BudgetCard(
    item: BudgetItemUi,
    onDeleteClick: () -> Unit,
) {
    val title = when {
        item.isGeneral -> stringResource(R.string.budgets_general_label)
        item.categoryLabelRes != null || item.categoryFallbackName.isNotBlank() ->
            resolveCatalogText(item.categoryLabelRes, item.categoryFallbackName)
        else -> stringResource(R.string.budgets_category_unavailable)
    }
    val periodLabel = stringResource(
        when (item.periodType) {
            BudgetPeriodType.WEEKLY -> R.string.budgets_period_weekly
            BudgetPeriodType.MONTHLY -> R.string.budgets_period_monthly
            BudgetPeriodType.CUSTOM -> R.string.budgets_period_custom
        },
    )
    val statusColor = if (item.isExceeded) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = periodLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = item.periodRange,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
                progress = { item.progress },
                modifier = Modifier.fillMaxWidth(),
                color = statusColor,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.budgets_spent_of, item.formattedSpent, item.formattedLimit),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(R.string.budgets_used_percent, item.usedPercent),
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = if (item.isExceeded) {
                    stringResource(R.string.budgets_exceeded_by, item.formattedRemaining)
                } else {
                    stringResource(R.string.budgets_remaining, item.formattedRemaining)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = statusColor,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDeleteClick) {
                    Text(text = stringResource(R.string.budgets_action_delete))
                }
            }
        }
    }
}

@Composable
private fun NewBudgetDialog(
    categories: List<BudgetCategoryOptionUi>,
    amountErrorRes: Int?,
    generalErrorRes: Int?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (amountText: String, categoryId: String?, periodType: BudgetPeriodType) -> Unit,
) {
    // rememberSaveable: el contenido del formulario sobrevive a la rotación (CP-04).
    var amountText by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var periodType by rememberSaveable { mutableStateOf(BudgetPeriodType.WEEKLY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.budgets_new_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.budgets_field_limit_label)) },
                    placeholder = { Text(text = stringResource(R.string.field_amount_placeholder)) },
                    prefix = { Text(text = stringResource(R.string.field_amount_prefix)) },
                    suffix = { Text(text = stringResource(R.string.field_amount_suffix)) },
                    singleLine = true,
                    isError = amountErrorRes != null,
                    supportingText = amountErrorRes?.let { res -> { Text(text = stringResource(res)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )

                Text(
                    text = stringResource(R.string.budgets_field_category_label),
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = categoryId == null,
                        onClick = { categoryId = null },
                        label = { Text(text = stringResource(R.string.budgets_general_label)) },
                    )
                    categories.forEach { option ->
                        FilterChip(
                            selected = categoryId == option.id,
                            onClick = { categoryId = option.id },
                            label = { Text(text = resolveCatalogText(option.labelRes, option.fallbackName)) },
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.budgets_field_period_label),
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = periodType == BudgetPeriodType.WEEKLY,
                        onClick = { periodType = BudgetPeriodType.WEEKLY },
                        label = { Text(text = stringResource(R.string.budgets_period_weekly)) },
                    )
                    FilterChip(
                        selected = periodType == BudgetPeriodType.MONTHLY,
                        onClick = { periodType = BudgetPeriodType.MONTHLY },
                        label = { Text(text = stringResource(R.string.budgets_period_monthly)) },
                    )
                }

                if (generalErrorRes != null) {
                    Text(
                        text = stringResource(generalErrorRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(amountText, categoryId, periodType) },
                enabled = !isSaving,
            ) {
                Text(text = stringResource(R.string.budgets_action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}