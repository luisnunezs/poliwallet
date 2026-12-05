package com.poliwallet.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.poliwallet.R
import com.poliwallet.domain.model.SyncStatus

/**
 * Traduce las claves de sistema de los catálogos precargados a recursos de `strings.xml` (Regla 7).
 * Las categorías o métodos personalizados creados por el usuario (`systemKey == null`) usan su nombre.
 */
object CatalogLabels {

    @StringRes
    fun categoryLabelRes(systemKey: String?): Int? = when (systemKey) {
        "food" -> R.string.category_food
        "transport" -> R.string.category_transport
        "school" -> R.string.category_school
        "entertainment" -> R.string.category_entertainment
        "health" -> R.string.category_health
        "other" -> R.string.category_other
        "income" -> R.string.category_income
        else -> null
    }

    @StringRes
    fun paymentMethodLabelRes(systemKey: String?): Int? = when (systemKey) {
        "cash" -> R.string.payment_method_cash
        "debit_card" -> R.string.payment_method_debit_card
        "credit_card" -> R.string.payment_method_credit_card
        "transfer" -> R.string.payment_method_transfer
        else -> null
    }

    @StringRes
    fun syncStatusLabelRes(status: SyncStatus): Int = when (status) {
        SyncStatus.PENDING -> R.string.sync_status_pending
        SyncStatus.SYNCING -> R.string.sync_status_syncing
        SyncStatus.SYNCED -> R.string.sync_status_synced
        SyncStatus.FAILED_RETRYABLE -> R.string.sync_status_retryable
        SyncStatus.FAILED_PERMANENT -> R.string.sync_status_failed
        SyncStatus.CONFLICT -> R.string.sync_status_conflict
    }
}

@Composable
fun resolveCatalogText(@StringRes labelRes: Int?, fallbackName: String): String =
    if (labelRes != null) stringResource(labelRes) else fallbackName
