package com.orion.quickutils

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.orion.quickutils.feature.debugsettings.navigateToDebugSettings
import com.orion.quickutils.ui.AppHandler
import com.orion.quickutils.ui.navigation.Navigator
import com.orion.quickutils.ui.rememberAppState
import com.orion.quickutils.ui.theme.QuickUtilsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appState = rememberAppState()
            val navigator = remember { Navigator(appState.navigationState) }

            QuickUtilsTheme {
                AppHandler(appState, navigator = navigator)
            }

            LaunchedEffect(intent) {
                if (intent?.getStringExtra("navigate_to") == "debug_settings") {
                    navigator.navigateToDebugSettings()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
