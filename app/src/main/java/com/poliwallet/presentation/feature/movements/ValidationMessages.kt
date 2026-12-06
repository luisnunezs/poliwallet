package com.poliwallet.presentation.feature.movements

import androidx.annotation.StringRes
import com.poliwallet.R
import com.poliwallet.domain.validation.AmountParseResult
import com.poliwallet.domain.validation.TransactionValidationError

@StringRes
fun AmountParseResult.toErrorStringRes(): Int? = when (this) {
    is AmountParseResult.Valid -> null
    AmountParseResult.Empty -> R.string.error_amount_required
    AmountParseResult.InvalidFormat -> R.string.error_amount_invalid_format
    AmountParseResult.TooLarge -> R.string.error_amount_too_large
}

@StringRes
fun TransactionValidationError.toStringRes(): Int = when (this) {
    TransactionValidationError.AmountMustBePositive -> R.string.error_amount_must_be_positive
    TransactionValidationError.CategoryRequired -> R.string.error_category_required
    TransactionValidationError.CategoryNotFound -> R.string.error_category_not_found
    TransactionValidationError.CategoryTypeMismatch -> R.string.error_category_type_mismatch
    is TransactionValidationError.UnsupportedCurrency -> R.string.error_unsupported_currency
}
