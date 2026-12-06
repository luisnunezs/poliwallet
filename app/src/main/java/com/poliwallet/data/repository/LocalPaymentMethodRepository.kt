package com.poliwallet.data.repository

import com.poliwallet.data.local.dao.PaymentMethodDao
import com.poliwallet.data.mapper.toDomain
import com.poliwallet.domain.model.PaymentMethod
import com.poliwallet.domain.repository.PaymentMethodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalPaymentMethodRepository @Inject constructor(
    private val paymentMethodDao: PaymentMethodDao,
) : PaymentMethodRepository {

    override fun observeActivePaymentMethods(): Flow<List<PaymentMethod>> =
        paymentMethodDao.observeActive().map { list -> list.map { it.toDomain() } }
}
