package com.orion.quickutils.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.orion.quickutils.MainActivity
import com.orion.quickutils.R

class DebugSettingsService : Service() {

    companion object {
        const val CHANNEL_ID = "debug_settings_reminder"
        const val NOTIFICATION_ID = 1001
        const val ACTION_REVERT = "com.orion.quickutils.ACTION_REVERT"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val wasDevEnabled = intent?.getBooleanExtra("wasDevEnabled", false) ?: false
        val wasAdbEnabled = intent?.getBooleanExtra("wasAdbEnabled", false) ?: false

        createNotificationChannel()
        val notification = createNotification(wasDevEnabled, wasAdbEnabled)
        startForeground(NOTIFICATION_ID, notification)

        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        val name = getString(R.string.notification_channel_name)
        val importance = NotificationManager.IMPORTANCE_LOW
        val channel = NotificationChannel(CHANNEL_ID, name, importance)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(wasDevEnabled: Boolean, wasAdbEnabled: Boolean): Notification {
        val contentIntent = Intent(this, MainActivity::class.java).apply {
            // Add extra to highlight the button if needed
            putExtra("navigate_to", "debug_settings")
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, contentIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val revertIntent = Intent(this, DebugSettingsReceiver::class.java).apply {
            action = ACTION_REVERT
            putExtra("wasDevEnabled", wasDevEnabled)
            putExtra("wasAdbEnabled", wasAdbEnabled)
        }
        val revertPendingIntent = PendingIntent.getBroadcast(
            this, 1, revertIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_dialog_alert) // Use a better icon if available
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .addAction(
                android.R.drawable.ic_menu_revert,
                getString(R.string.revert),
                revertPendingIntent
            )
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
