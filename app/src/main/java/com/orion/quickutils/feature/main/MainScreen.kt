package com.orion.quickutils.feature.main

import android.content.ComponentName
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.orion.quickutils.R
import com.orion.quickutils.feature.debugsettings.navigateToDebugSettings
import com.orion.quickutils.feature.networkping.navigateToNetworkPing
import com.orion.quickutils.feature.oledblack.navigateToOledBlack
import com.orion.quickutils.ui.components.ExpandableContentSwitch
import com.orion.quickutils.ui.components.ExpandableItem
import com.orion.quickutils.ui.navigation.Navigator
import com.orion.quickutils.ui.theme.QuickUtilsTheme
import com.orion.quickutils.util.startPhoneInfoActivity
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object MainNavKey : NavKey

fun EntryProviderScope<NavKey>.mainEntry(navigator: Navigator) {
    entry<MainNavKey> {
        val viewModel: MainViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        MainScreen(
            uiState = uiState,
            onOledBlack = navigator::navigateToOledBlack,
            onNetworkPing = navigator::navigateToNetworkPing,
            onDebugSettings = navigator::navigateToDebugSettings,
            onFullScreenChange = viewModel::setFullScreen,
            onStandByClockChange = viewModel::setStandByClock,
            onLockOnExitChange = viewModel::setLockOnExit,
        )
    }
}

@Composable
fun MainScreen(
    uiState: MainScreenUiState,
    modifier: Modifier = Modifier,
    onOledBlack: (Boolean, Boolean, Boolean) -> Unit = { _, _, _ -> },
    onNetworkPing: () -> Unit = {},
    onDebugSettings: () -> Unit = {},
    onFullScreenChange: (Boolean) -> Unit = {},
    onStandByClockChange: (Boolean) -> Unit = {},
    onLockOnExitChange: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val phoneInfoIntent = remember {
        Intent(Intent.ACTION_MAIN).setComponent(
            ComponentName(
                "com.android.phone", "com.android.phone.settings.RadioInfo"
            )
        )
    }

    Scaffold(
        modifier = modifier,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal,
                    ),
                ),
        ) {
            when (uiState) {
                MainScreenUiState.Loading -> {
                    Text(
                        text = "Loading",
                        fontSize = MaterialTheme.typography.headlineLarge.fontSize,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                is MainScreenUiState.Success -> {
                    LazyColumn(
                        modifier = modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp),
                    ) {
                        item {
                            ExpandableItem(
                                title = stringResource(R.string.phone_info_button), onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    scope.launch {
                                        startPhoneInfoActivity(context, phoneInfoIntent)
                                    }
                                })
                        }
                        item {
                            ExpandableItem(
                                title = stringResource(R.string.network_ping_button), onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    onNetworkPing()
                                })
                        }
                        item {
                            ExpandableItem(
                                title = stringResource(R.string.debug_settings_title), onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    onDebugSettings()
                                })
                        }

                        item {
                            ExpandableItem(
                                title = stringResource(R.string.black_screen_button),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    onOledBlack(
                                        uiState.fullScreen,
                                        uiState.standByClock,
                                        uiState.lockOnExit
                                    )
                                },
                                expandableContent = {
                                    ExpandableContentSwitch(
                                        title = stringResource(R.string.full_screen),
                                        isChecked = uiState.fullScreen,
                                        onCheckedChange = onFullScreenChange,
                                    )
                                    ExpandableContentSwitch(
                                        title = stringResource(R.string.stand_by_clock_button),
                                        isChecked = uiState.standByClock,
                                        onCheckedChange = onStandByClockChange,
                                    )
                                    ExpandableContentSwitch(
                                        title = stringResource(R.string.lock_on_exit_button),
                                        isChecked = uiState.lockOnExit,
                                        onCheckedChange = onLockOnExitChange,
                                    )
                                })
                        }
                    }
                }
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
internal fun MainScreenPreview() {
    QuickUtilsTheme {
        MainScreen(
            MainScreenUiState.Success(
                fullScreen = false,
                standByClock = false,
                lockOnExit = false,
            )
        )
    }
}
