package com.orion.quickutils.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class DebugSettingsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == DebugSettingsService.ACTION_REVERT) {
            val wasDevEnabled = intent.getBooleanExtra("wasDevEnabled", false)
            val wasAdbEnabled = intent.getBooleanExtra("wasAdbEnabled", false)

            try {
                if (wasDevEnabled) {
                    Settings.Global.putInt(
                        context.contentResolver,
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 1
                    )
                }
                if (wasAdbEnabled) {
                    Settings.Global.putInt(
                        context.contentResolver,
                        Settings.Global.ADB_ENABLED, 1
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Stop the service which will remove the notification
            val stopIntent = Intent(context, DebugSettingsService::class.java)
            context.stopService(stopIntent)
        }
    }
}
