package com.poliwallet.data.mapper

import com.poliwallet.data.local.dao.TransactionDetailRow
import com.poliwallet.data.local.entity.FinancialTransactionEntity
import com.poliwallet.domain.model.Currency
import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.model.TransactionDetail

fun FinancialTransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    userId = userId,
    type = type,
    amountMinor = amountMinor,
    currency = Currency.fromCode(currency) ?: Currency.DEFAULT,
    categoryId = categoryId,
    paymentMethodId = paymentMethodId,
    universityPlaceId = universityPlaceId,
    occurredAt = occurredAt,
    description = description,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncStatus = syncStatus,
)

fun Transaction.toEntity(): FinancialTransactionEntity = FinancialTransactionEntity(
    id = id,
    userId = userId,
    type = type,
    amountMinor = amountMinor,
    currency = currency.code,
    categoryId = categoryId,
    paymentMethodId = paymentMethodId,
    universityPlaceId = universityPlaceId,
    occurredAt = occurredAt,
    description = description,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncStatus = syncStatus,
)

fun TransactionDetailRow.toDomain(): TransactionDetail = TransactionDetail(
    transaction = transaction.toDomain(),
    categoryName = categoryName,
    categorySystemKey = categorySystemKey,
    categoryIcon = categoryIcon,
    paymentMethodName = paymentMethodName,
    paymentMethodSystemKey = paymentMethodSystemKey,
)
