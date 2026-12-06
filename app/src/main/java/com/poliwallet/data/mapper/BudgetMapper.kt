package com.poliwallet.data.mapper

import com.poliwallet.data.local.entity.BudgetEntity
import com.poliwallet.domain.model.Budget

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    userId = userId,
    categoryId = categoryId,
    amountMinor = amountMinor,
    periodType = periodType,
    startDate = startDate,
    endDate = endDate,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    userId = userId,
    categoryId = categoryId,
    amountMinor = amountMinor,
    periodType = periodType,
    startDate = startDate,
    endDate = endDate,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)
