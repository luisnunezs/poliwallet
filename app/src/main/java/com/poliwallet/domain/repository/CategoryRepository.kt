package com.poliwallet.domain.repository

import com.poliwallet.domain.model.Category
import com.poliwallet.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {

    /** Categorías activas; si [type] es `null` devuelve todas. */
    fun observeActiveCategories(type: CategoryType? = null): Flow<List<Category>>

    suspend fun getById(id: String): Category?
}
