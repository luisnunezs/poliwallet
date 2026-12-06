package com.poliwallet.domain.usecase

import com.poliwallet.domain.model.Category
import com.poliwallet.domain.model.CategoryType
import com.poliwallet.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observa las categorías activas, opcionalmente filtradas por tipo (gasto o ingreso). */
class GetActiveCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    operator fun invoke(type: CategoryType? = null): Flow<List<Category>> =
        categoryRepository.observeActiveCategories(type)
}
