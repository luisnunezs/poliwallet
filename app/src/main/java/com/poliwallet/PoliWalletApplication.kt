package com.poliwallet

import android.app.Application
import com.poliwallet.core.network.NetworkSyncObserver
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PoliWalletApplication : Application() {
    @Inject lateinit var networkSyncObserver: NetworkSyncObserver

    override fun onCreate() {
        super.onCreate()
        networkSyncObserver.start()
    }
}