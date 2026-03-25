package com.orion.quickutils.feature.main

import android.content.ComponentName
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.orion.quickutils.R
import com.orion.quickutils.feature.networkping.navigateToNetworkPing
import com.orion.quickutils.feature.oledblack.navigateToOledBlack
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
        val isFullScreen by viewModel.isFullScreen.collectAsState()

        MainScreen(
            onOledBlack = navigator::navigateToOledBlack,
            onNetworkPing = navigator::navigateToNetworkPing,
            isFullScreen = isFullScreen,
            onFullScreenChange = viewModel::setFullScreen
        )
    }
}

@Composable
fun MainScreen(
    onOledBlack: (Boolean) -> Unit,
    onNetworkPing: () -> Unit,
    isFullScreen: Boolean,
    onFullScreenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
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
                    ExpandableItem(title = stringResource(R.string.black_screen_button), onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onOledBlack(isFullScreen)
                    }, expandableContent = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.full_screen),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Switch(
                                checked = isFullScreen, onCheckedChange = onFullScreenChange
                            )
                        }
                    })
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
            onOledBlack = {},
            onNetworkPing = {},
            isFullScreen = true,
            onFullScreenChange = {})
    }
}
