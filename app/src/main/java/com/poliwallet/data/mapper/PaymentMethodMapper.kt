package com.poliwallet.data.mapper

import com.poliwallet.data.local.entity.PaymentMethodEntity
import com.poliwallet.domain.model.PaymentMethod

fun PaymentMethodEntity.toDomain(): PaymentMethod = PaymentMethod(
    id = id,
    userId = userId,
    name = name,
    systemKey = systemKey,
    methodType = methodType,
    isActive = isActive,
)
