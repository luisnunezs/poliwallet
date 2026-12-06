package com.poliwallet.presentation.feature.movements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poliwallet.R
import com.poliwallet.core.designsystem.theme.ExpenseRedDark
import com.poliwallet.core.designsystem.theme.ExpenseRedLight
import com.poliwallet.core.designsystem.theme.IncomeGreenDark
import com.poliwallet.core.designsystem.theme.IncomeGreenLight
import com.poliwallet.domain.model.SyncStatus
import com.poliwallet.domain.model.TransactionType
import com.poliwallet.presentation.components.CatalogLabels
import com.poliwallet.presentation.components.resolveCatalogText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementsScreen(
    onNewMovementClick: () -> Unit,
    viewModel: MovementsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingCount by viewModel.pendingCount.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    var selectedItem by remember { mutableStateOf<MovementItemUi?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(message) {
        val current = message ?: return@LaunchedEffect
        val text = when (current) {
            is MovementsMessage.SyncResult -> when {
                current.failed == 0 && current.synced == 0 -> context.getString(R.string.sync_nothing_pending)
                current.failed == 0 -> context.getString(R.string.sync_result_ok, current.synced)
                else -> context.getString(
                    R.string.sync_result_failed,
                    current.synced,
                    current.failed,
                    current.error.orEmpty(),
                )
            }
            is MovementsMessage.SyncError -> context.getString(R.string.sync_result_error, current.error)
            MovementsMessage.Deleted -> context.getString(R.string.movement_deleted)
        }
        snackbarHostState.showSnackbar(text)
        viewModel.onMessageShown()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.movements_title)) },
                actions = {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(24.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        IconButton(onClick = viewModel::onSyncClick) {
                            BadgedBox(
                                badge = {
                                    if (pendingCount > 0) {
                                        Badge { Text(text = pendingCount.toString()) }
                                    }
                                },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sync),
                                    contentDescription = stringResource(R.string.sync_now),
                                )
                            }
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewMovementClick,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                    )
                },
                text = { Text(text = stringResource(R.string.movements_fab_add)) },
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            MovementsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            MovementsUiState.Empty -> {
                MovementsEmptyState(
                    onAddClick = onNewMovementClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }

            is MovementsUiState.Content -> {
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
                        MovementCard(
                            item = item,
                            modifier = Modifier.clickable { selectedItem = item },
                        )
                    }
                }
            }
        }
    }

    // Detalle del movimiento al tocar una tarjeta
    selectedItem?.let { item ->
        MovementDetailDialog(
            item = item,
            onDismiss = { selectedItem = null },
            onDelete = {
                selectedItem = null
                viewModel.onDeleteConfirmed(item.id)
            },
        )
    }
}

@Composable
private fun MovementsEmptyState(
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_receipt_long),
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.movements_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.movements_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onAddClick) {
            Text(text = stringResource(R.string.movements_empty_cta))
        }
    }
}

@Composable
private fun MovementCard(
    item: MovementItemUi,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val amountColor = when (item.type) {
        TransactionType.INCOME -> if (isDark) IncomeGreenDark else IncomeGreenLight
        TransactionType.EXPENSE -> if (isDark) ExpenseRedDark else ExpenseRedLight
    }
    val categoryText = resolveCatalogText(item.categoryLabelRes, item.categoryFallbackName)
    val paymentMethodText = item.paymentMethodFallbackName?.let { fallback ->
        resolveCatalogText(item.paymentMethodLabelRes, fallback)
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = categoryText,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!item.description.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = item.formattedAmount,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = amountColor,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val metadata = listOfNotNull(item.formattedDate, paymentMethodText).joinToString(" · ")
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val chipColor = if (item.syncStatus == SyncStatus.SYNCED) {
                    Color(0xFF2E7D32)
                } else {
                    Color(0xFFEF6C00)
                }

                AssistChip(
                    onClick = {},
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = chipColor,
                        leadingIconContentColor = chipColor,
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_sync),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(CatalogLabels.syncStatusLabelRes(item.syncStatus)),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        }
    }
}