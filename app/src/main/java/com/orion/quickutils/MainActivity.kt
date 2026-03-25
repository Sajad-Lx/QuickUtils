package com.orion.quickutils

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.orion.quickutils.ui.AppHandler
import com.orion.quickutils.ui.rememberAppState
import com.orion.quickutils.ui.theme.QuickUtilsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appState = rememberAppState()
            QuickUtilsTheme {
                AppHandler(appState)
            }
        }
    }
}
