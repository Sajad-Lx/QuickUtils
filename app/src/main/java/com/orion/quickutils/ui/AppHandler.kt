package com.orion.quickutils.ui

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.orion.quickutils.feature.debugsettings.debugSettingsEntry
import com.orion.quickutils.feature.main.mainEntry
import com.orion.quickutils.feature.networkping.networkPingEntry
import com.orion.quickutils.feature.oledblack.oledBlackEntry
import com.orion.quickutils.ui.navigation.Navigator
import com.orion.quickutils.ui.navigation.toEntries

@Composable
fun AppHandler(
    appState: AppState,
    modifier: Modifier = Modifier,
    navigator: Navigator = remember { Navigator(appState.navigationState) },
) {
    val entryProvider = entryProvider {
        mainEntry(navigator)
        oledBlackEntry(navigator)
        networkPingEntry(navigator)
        debugSettingsEntry(navigator)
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