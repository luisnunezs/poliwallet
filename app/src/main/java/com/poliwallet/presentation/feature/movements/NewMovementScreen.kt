package com.poliwallet.presentation.feature.movements

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poliwallet.R
import com.poliwallet.core.util.DateFormatter
import com.poliwallet.domain.model.TransactionType
import com.poliwallet.presentation.components.resolveCatalogText
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewMovementScreen(
    onNavigateBack: () -> Unit,
    viewModel: NewMovementViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) {
            // Asocia la foto del ticket (si se tomó) al movimiento recién guardado
            viewModel.lastSavedTransactionId?.let { id ->
                ReceiptPhotoStore.attachDraftTo(context, id)
            }
            viewModel.onNavigationHandled()
            onNavigateBack()
        }
    }

    var categoryExpanded by rememberSaveable { mutableStateOf(false) }
    var paymentMethodExpanded by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.new_movement_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.nav_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Selector Gasto / Ingreso
            val typeOptions = listOf(
                TransactionType.EXPENSE to R.string.movement_type_expense,
                TransactionType.INCOME to R.string.movement_type_income,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                typeOptions.forEachIndexed { index, (type, labelRes) ->
                    SegmentedButton(
                        selected = uiState.type == type,
                        onClick = { viewModel.onTypeChange(type) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = typeOptions.size,
                        ),
                    ) {
                        Text(text = stringResource(labelRes))
                    }
                }
            }

            // Importe en MXN (convertido a centavos Long al guardar)
            OutlinedTextField(
                value = uiState.amountText,
                onValueChange = viewModel::onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.field_amount_label)) },
                placeholder = { Text(text = stringResource(R.string.field_amount_placeholder)) },
                prefix = { Text(text = stringResource(R.string.field_amount_prefix)) },
                suffix = { Text(text = stringResource(R.string.field_amount_suffix)) },
                isError = uiState.amountErrorRes != null,
                supportingText = uiState.amountErrorRes?.let { errorRes ->
                    { Text(text = stringResource(errorRes)) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
            )

            // Categoría (obligatoria, CP-01)
            val selectedCategoryText = uiState.selectedCategory?.let { option ->
                resolveCatalogText(option.labelRes, option.fallbackName)
            }.orEmpty()

            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = selectedCategoryText,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    label = { Text(text = stringResource(R.string.field_category_label)) },
                    placeholder = { Text(text = stringResource(R.string.field_category_placeholder)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    isError = uiState.categoryErrorRes != null,
                    supportingText = uiState.categoryErrorRes?.let { errorRes ->
                        { Text(text = stringResource(errorRes)) }
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                ) {
                    uiState.categories.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(text = resolveCatalogText(option.labelRes, option.fallbackName))
                            },
                            onClick = {
                                viewModel.onCategorySelected(option.id)
                                categoryExpanded = false
                            },
                        )
                    }
                }
            }

            // Método de pago (opcional)
            val selectedPaymentMethodText = uiState.selectedPaymentMethod?.let { option ->
                resolveCatalogText(option.labelRes, option.fallbackName)
            } ?: stringResource(R.string.field_payment_method_none)

            ExposedDropdownMenuBox(
                expanded = paymentMethodExpanded,
                onExpandedChange = { paymentMethodExpanded = it },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = selectedPaymentMethodText,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    label = { Text(text = stringResource(R.string.field_payment_method_label)) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = paymentMethodExpanded)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = paymentMethodExpanded,
                    onDismissRequest = { paymentMethodExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.field_payment_method_none)) },
                        onClick = {
                            viewModel.onPaymentMethodSelected(null)
                            paymentMethodExpanded = false
                        },
                    )
                    uiState.paymentMethods.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(text = resolveCatalogText(option.labelRes, option.fallbackName))
                            },
                            onClick = {
                                viewModel.onPaymentMethodSelected(option.id)
                                paymentMethodExpanded = false
                            },
                        )
                    }
                }
            }

            // Fecha
            val dateInteractionSource = remember { MutableInteractionSource() }
            LaunchedEffect(dateInteractionSource) {
                dateInteractionSource.interactions.collect { interaction ->
                    if (interaction is PressInteraction.Release) {
                        showDatePicker = true
                    }
                }
            }
            OutlinedTextField(
                value = DateFormatter.formatDate(uiState.date),
                onValueChange = {},
                readOnly = true,
                interactionSource = dateInteractionSource,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.field_date_label)) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_calendar_today),
                            contentDescription = stringResource(R.string.field_date_select_cd),
                        )
                    }
                },
            )

            // Descripción (opcional)
            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.field_description_label)) },
                placeholder = { Text(text = stringResource(R.string.field_description_placeholder)) },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )

            // Hardware: foto del ticket con la cámara (permiso en tiempo de ejecución)
            ReceiptPhotoSection()

            uiState.generalErrorRes?.let { errorRes ->
                Text(
                    text = stringResource(errorRes),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = viewModel::onSaveClick,
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(text = stringResource(R.string.action_save_movement))
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = uiState.date
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.onDateSelected(picked)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(text = stringResource(R.string.action_accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}