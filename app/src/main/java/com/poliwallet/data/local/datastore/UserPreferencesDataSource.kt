package com.poliwallet.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private val lastUsedPaymentMethodKey = stringPreferencesKey("last_used_payment_method_id")
    private val userRoleKey = stringPreferencesKey("user_role")

    val lastUsedPaymentMethodId: Flow<String?> = dataStore.data.map { prefs ->
        prefs[lastUsedPaymentMethodKey]
    }

    suspend fun setLastUsedPaymentMethodId(id: String?) {
        dataStore.edit { prefs ->
            if (id.isNullOrBlank()) {
                prefs.remove(lastUsedPaymentMethodKey)
            } else {
                prefs[lastUsedPaymentMethodKey] = id
            }
        }
    }

    val userRole: Flow<String?> = dataStore.data.map { prefs ->
        prefs[userRoleKey]
    }

    suspend fun setUserRole(role: String) {
        dataStore.edit { prefs ->
            prefs[userRoleKey] = role
        }
    }
}
