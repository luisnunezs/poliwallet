package com.poliwallet.data.repository

import com.poliwallet.core.common.IoDispatcher
import com.poliwallet.data.local.dao.CategoryDao
import com.poliwallet.data.mapper.toDomain
import com.poliwallet.domain.model.Category
import com.poliwallet.domain.model.CategoryType
import com.poliwallet.domain.repository.CategoryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalCategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CategoryRepository {

    override fun observeActiveCategories(type: CategoryType?): Flow<List<Category>> =
        categoryDao.observeActive(type).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): Category? = withContext(ioDispatcher) {
        categoryDao.getById(id)?.toDomain()
    }
}
