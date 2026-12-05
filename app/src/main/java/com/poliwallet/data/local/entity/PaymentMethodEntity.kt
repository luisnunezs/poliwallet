package com.poliwallet.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.poliwallet.domain.model.PaymentMethodType
import java.time.Instant

@Entity(
    tableName = "payment_methods",
    indices = [
        Index(value = ["is_active"]),
        Index(value = ["system_key"], unique = true),
    ],
)
data class PaymentMethodEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "user_id")
    val userId: String?,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "system_key")
    val systemKey: String?,
    @ColumnInfo(name = "method_type")
    val methodType: PaymentMethodType,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean,
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,
)
