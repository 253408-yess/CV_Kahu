package com.upchiapas.kahu

import android.app.Application
import com.upchiapas.kahu.core.notifications.KahuNotifications
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KahuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        KahuNotifications.createChannel(this)
    }
}
