package com.poliwallet.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.poliwallet.data.local.dao.SyncOperationDao
import com.poliwallet.data.sync.SyncManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkSyncObserver @Inject constructor(
    @ApplicationContext private val context: Context,
    private val syncManager: SyncManager,
    private val syncOperationDao: SyncOperationDao,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)

    fun start() {
        // Al salir de Modo Avión → despacha la cola
        connectivityManager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                scope.launch { syncManager.syncPending() }
            }
        })
        // Si entra un movimiento nuevo estando en línea → sincroniza
        scope.launch {
            syncOperationDao.observePendingCount().distinctUntilChanged().collect { count ->
                if (count > 0 && isOnline()) syncManager.syncPending()
            }
        }
    }

    private fun isOnline(): Boolean {
        val caps = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
        return caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }
}