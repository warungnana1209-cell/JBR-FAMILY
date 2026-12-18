package com.langlabs.jbrfamily

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class JbrFamilyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_MESSAGES,
                "Pesan Grup JBR Family",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pesan baru, foto, voice note, dan mention @member"
                enableVibration(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_MESSAGES = "jbr_family_messages"
    }
}
