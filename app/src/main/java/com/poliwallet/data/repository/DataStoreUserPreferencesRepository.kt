package com.poliwallet.data.repository

import com.poliwallet.data.local.datastore.UserPreferencesDataSource
import com.poliwallet.domain.model.UserRole
import com.poliwallet.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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

    override val userRole: Flow<UserRole> = dataSource.userRole.map(UserRole::fromStored)

    override suspend fun setUserRole(role: UserRole) {
        dataSource.setUserRole(role.name)
    }
}
