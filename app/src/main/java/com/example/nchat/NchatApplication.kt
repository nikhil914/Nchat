package com.example.nchat

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.example.nchat.utils.Constants
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NchatApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        val messageChannel = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_MESSAGES,
            "Messages",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Chat message notifications"
            enableVibration(true)
            enableLights(true)
        }

        val groupChannel = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_GROUP_MESSAGES,
            "Group Messages",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Group chat message notifications"
            enableVibration(true)
            enableLights(true)
        }

        val callChannel = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_CALLS,
            "Calls",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Incoming call notifications"
            enableVibration(true)
        }

        val serviceChannel = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_SERVICE,
            "Background Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "NChat connection service"
        }

        manager.createNotificationChannels(
            listOf(messageChannel, groupChannel, callChannel, serviceChannel)
        )
    }
}
