package com.orion.quickutils.tile

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.orion.quickutils.service.DebugSettingsService

class DebugSettingsTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val isDevEnabled = Settings.Global.getInt(
            contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) != 0
        val isUsbEnabled = Settings.Global.getInt(
            contentResolver,
            Settings.Global.ADB_ENABLED, 0
        ) != 0

        val isActive = isDevEnabled || isUsbEnabled
        tile.state = if (isActive) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (isActive) "Debug: ON" else "Debug: OFF"
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        val isDevEnabled = Settings.Global.getInt(
            contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) != 0
        val isUsbEnabled = Settings.Global.getInt(
            contentResolver,
            Settings.Global.ADB_ENABLED, 0
        ) != 0

        if (isDevEnabled || isUsbEnabled) {
            // Disable
            try {
                if (isDevEnabled) {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                        0
                    )
                }
                if (isUsbEnabled) {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.ADB_ENABLED,
                        0
                    )
                }

                // Show notification
                val intent = Intent(this, DebugSettingsService::class.java).apply {
                    putExtra("wasDevEnabled", isDevEnabled)
                    putExtra("wasAdbEnabled", isUsbEnabled)
                }
                startForegroundService(intent)
            } catch (e: Exception) {
                // If no permission, we can't do much from Tile, but we could try to open the app
            }
        } else {
            // Revert (Enable)
            try {
                Settings.Global.putInt(
                    contentResolver,
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                    1
                )
                Settings.Global.putInt(
                    contentResolver,
                    Settings.Global.ADB_ENABLED,
                    1
                )
            } catch (e: Exception) {
                val intent = Intent(this, com.orion.quickutils.MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra("navigate_to", "debug_settings")
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val pendingIntent = PendingIntent.getActivity(
                        this, 0, intent, PendingIntent.FLAG_IMMUTABLE
                    )
                    startActivityAndCollapse(pendingIntent)
                } else {
                    @Suppress("DEPRECATION")
                    startActivityAndCollapse(intent)
                }
            }
        }
        updateTile()
    }
}
