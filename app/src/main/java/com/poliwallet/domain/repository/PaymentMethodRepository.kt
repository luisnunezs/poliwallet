package com.poliwallet.domain.repository

import com.poliwallet.domain.model.PaymentMethod
import kotlinx.coroutines.flow.Flow

interface PaymentMethodRepository {
    fun observeActivePaymentMethods(): Flow<List<PaymentMethod>>
}
