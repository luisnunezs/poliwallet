package com.poliwallet.data.repository

import com.poliwallet.data.local.datastore.UserPreferencesDataSource
import com.poliwallet.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreUserPreferencesRepository @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserPreferencesRepository {

    override val lastUsedPaymentMethodId: Flow<String?> = dataSource.lastUsedPaymentMethodId

    override suspend fun setLastUsedPaymentMethodId(id: String?) {
        dataSource.setLastUsedPaymentMethodId(id)
    }
}
