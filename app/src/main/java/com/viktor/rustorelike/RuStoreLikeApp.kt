package com.viktor.rustorelike

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.viktor.rustorelike.presentation.services.ApkInstallationService
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RuStoreLikeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            ApkInstallationService.CHANNEL_ID,
            "App Installation",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Shows progress of app downloading and installation"
            setShowBadge(false)
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager?.createNotificationChannel(channel)
    }
}