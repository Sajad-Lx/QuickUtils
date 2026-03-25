package com.orion.quickutils.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.orion.quickutils.feature.main.MainNavKey
import com.orion.quickutils.ui.navigation.NavigationState
import com.orion.quickutils.ui.navigation.TOP_LEVEL_NAV_ITEMS
import com.orion.quickutils.ui.navigation.rememberNavigationState
import kotlinx.coroutines.CoroutineScope

@Composable
fun rememberAppState(
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
): AppState {
    val navigationState = rememberNavigationState(MainNavKey, TOP_LEVEL_NAV_ITEMS.keys)

    return remember(navigationState, coroutineScope) { AppState(navigationState, coroutineScope) }
}

@Stable
class AppState(
    val navigationState: NavigationState,
    coroutineScope: CoroutineScope,
)