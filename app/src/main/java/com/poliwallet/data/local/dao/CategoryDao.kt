package com.poliwallet.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.poliwallet.data.local.entity.CategoryEntity
import com.poliwallet.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Upsert
    suspend fun upsertAll(entities: List<CategoryEntity>)

    @Query(
        """
        SELECT * FROM categories
        WHERE is_active = 1
          AND (:type IS NULL OR type = :type)
        ORDER BY name ASC
        """,
    )
    fun observeActive(type: CategoryType?): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int
}
