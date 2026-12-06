package com.poliwallet

import android.app.Application
import com.poliwallet.core.notifications.NotificationChannels
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PoliWalletApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureChannels(this)
    }
}