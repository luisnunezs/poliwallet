package com.poliwallet.data.mapper

import com.poliwallet.data.local.entity.CategoryEntity
import com.poliwallet.domain.model.Category

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    ownerId = ownerId,
    name = name,
    systemKey = systemKey,
    type = type,
    icon = icon,
    isActive = isActive,
)
