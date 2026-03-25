package com.orion.quickutils.ui

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.orion.quickutils.feature.main.mainEntry
import com.orion.quickutils.feature.networkping.networkPingEntry
import com.orion.quickutils.feature.oledblack.oledBlackEntry
import com.orion.quickutils.ui.navigation.Navigator
import com.orion.quickutils.ui.navigation.toEntries

@Composable
fun AppHandler(
    appState: AppState,
    modifier: Modifier = Modifier,
) {
    val navigator = remember { Navigator(appState.navigationState) }

    val entryProvider = entryProvider {
        mainEntry(navigator)
        oledBlackEntry(navigator)
        networkPingEntry(navigator)
    }

    NavDisplay(
        entries = appState.navigationState.toEntries(entryProvider),
        onBack = { navigator.goBack() },
        transitionSpec = {
            slideInHorizontally(initialOffsetX = { it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { -it / 4 })
        },
        popTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it / 4 }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        }
    )
}