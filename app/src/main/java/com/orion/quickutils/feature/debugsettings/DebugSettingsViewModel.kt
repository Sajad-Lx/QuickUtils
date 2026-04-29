package com.orion.quickutils.feature.debugsettings

import android.app.Application
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orion.quickutils.service.DebugSettingsService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DebugSettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val contentResolver: ContentResolver = application.contentResolver

    private val _isDevOptionsEnabled = MutableStateFlow(false)
    val isDevOptionsEnabled: StateFlow<Boolean> = _isDevOptionsEnabled.asStateFlow()

    private val _isUsbDebuggingEnabled = MutableStateFlow(false)
    val isUsbDebuggingEnabled: StateFlow<Boolean> = _isUsbDebuggingEnabled.asStateFlow()

    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _shouldAffectDevOptions = MutableStateFlow(true)
    val shouldAffectDevOptions: StateFlow<Boolean> = _shouldAffectDevOptions.asStateFlow()

    private val _shouldAffectUsbDebugging = MutableStateFlow(true)
    val shouldAffectUsbDebugging: StateFlow<Boolean> = _shouldAffectUsbDebugging.asStateFlow()

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            refreshStatus()
        }
    }

    init {
        refreshStatus()
        contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED),
            false,
            observer
        )
        contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ADB_ENABLED),
            false,
            observer
        )
    }

    override fun onCleared() {
        super.onCleared()
        contentResolver.unregisterContentObserver(observer)
    }

    fun refreshStatus() {
        viewModelScope.launch {
            _isDevOptionsEnabled.value = Settings.Global.getInt(
                contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
            ) != 0

            _isUsbDebuggingEnabled.value = Settings.Global.getInt(
                contentResolver,
                Settings.Global.ADB_ENABLED, 0
            ) != 0

            _hasPermission.value = checkWriteSecureSettingsPermission()
        }
    }

    private fun checkWriteSecureSettingsPermission(): Boolean {
        return getApplication<Application>().checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    fun setShouldAffectDevOptions(value: Boolean) {
        _shouldAffectDevOptions.value = value
    }

    fun setShouldAffectUsbDebugging(value: Boolean) {
        _shouldAffectUsbDebugging.value = value
    }

    fun disableSelected() {
        if (!checkWriteSecureSettingsPermission()) return

        val wasDevEnabled = _isDevOptionsEnabled.value
        val wasAdbEnabled = _isUsbDebuggingEnabled.value

        val affectDev = _shouldAffectDevOptions.value
        val affectUsb = _shouldAffectUsbDebugging.value

        try {
            if (affectDev && wasDevEnabled) {
                Settings.Global.putInt(
                    contentResolver,
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
                )
            }
            if (affectUsb && wasAdbEnabled) {
                Settings.Global.putInt(
                    contentResolver,
                    Settings.Global.ADB_ENABLED, 0
                )
            }

            // Start service to show notification if we actually disabled something
            if ((affectDev && wasDevEnabled) || (affectUsb && wasAdbEnabled)) {
                val app = getApplication<Application>()
                val intent = Intent(app, DebugSettingsService::class.java).apply {
                    putExtra("wasDevEnabled", wasDevEnabled && affectDev)
                    putExtra("wasAdbEnabled", wasAdbEnabled && affectUsb)
                }
                app.startForegroundService(intent)
            }

            refreshStatus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun enableSelected() {
        if (!checkWriteSecureSettingsPermission()) return

        val affectDev = _shouldAffectDevOptions.value
        val affectUsb = _shouldAffectUsbDebugging.value

        try {
            if (affectDev) {
                Settings.Global.putInt(
                    contentResolver,
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 1
                )
            }
            if (affectUsb) {
                Settings.Global.putInt(
                    contentResolver,
                    Settings.Global.ADB_ENABLED, 1
                )
            }

            // Stop service
            val app = getApplication<Application>()
            val intent = Intent(app, DebugSettingsService::class.java)
            app.stopService(intent)

            refreshStatus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
