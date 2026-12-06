package com.poliwallet.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.poliwallet.domain.model.CategoryType
import java.time.Instant

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["type", "is_active"]),
        Index(value = ["system_key"], unique = true),
    ],
)
data class CategoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "owner_id")
    val ownerId: String?,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "system_key")
    val systemKey: String?,
    @ColumnInfo(name = "type")
    val type: CategoryType,
    @ColumnInfo(name = "icon")
    val icon: String,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean,
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,
)
