package com.orion.quickutils.feature.oledblack

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.orion.quickutils.ui.navigation.Navigator
import com.orion.quickutils.ui.theme.QuickUtilsTheme
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
data class BlackScreenNavKey(
    val isFullScreen: Boolean,
    val enableStandByClock: Boolean,
    val lockOnExitEnabled: Boolean,
) : NavKey

fun Navigator.navigateToOledBlack(
    isFullScreen: Boolean,
    enableStandByClock: Boolean,
    lockOnExitEnabled: Boolean,
) {
    navigate(
        BlackScreenNavKey(
            isFullScreen,
            enableStandByClock,
            lockOnExitEnabled,
        )
    )
}

fun EntryProviderScope<NavKey>.oledBlackEntry(navigator: Navigator) {
    entry<BlackScreenNavKey> { key ->
        BlackScreen(
            onBack = { navigator.goBack() },
            isFullScreen = key.isFullScreen,
            enableStandByClock = key.enableStandByClock,
            lockOnExitEnabled = key.lockOnExitEnabled,
        )
    }
}

@Composable
fun BlackScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    isFullScreen: Boolean = true,
    enableStandByClock: Boolean = false,
    lockOnExitEnabled: Boolean = true,
) {
    val view = LocalView.current
    val context = LocalContext.current
    var lastBackPressTime by remember { mutableLongStateOf(0L) }
    var backPressMessage by remember { mutableStateOf<String?>(null) }
    var lockOnExitMessage by remember { mutableStateOf<String?>(null) }

    val activity = remember(context) { context as? Activity }
    val window = remember(activity) { activity?.window }
    val windowInsetsController = remember(window, view) {
        window?.let { WindowInsetsControllerCompat(it, view) }
    }

    DisposableEffect(lockOnExitEnabled, activity) {
        if (lockOnExitEnabled && activity != null) {
            activity.setShowWhenLocked(true)
            activity.setTurnScreenOn(true)
        }
        onDispose {
            activity?.setShowWhenLocked(false)
            activity?.setTurnScreenOn(false)
        }
    }

    DisposableEffect(window) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(lockOnExitEnabled) {
        if (lockOnExitEnabled) {
            lockOnExitMessage =
                "Secure Exit enabled. Lock your device manually using power button and turn back on for it to take effect."
            delay(10000)
            lockOnExitMessage = null
        }
    }

    LaunchedEffect(isFullScreen, windowInsetsController) {
        windowInsetsController?.let { controller ->
            if (isFullScreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Ensure system bars are restored when leaving the screen
    DisposableEffect(windowInsetsController) {
        onDispose {
            windowInsetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(backPressMessage) {
        backPressMessage?.let {
            delay(2000)
            backPressMessage = null
        }
    }

    BackHandler {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastBackPressTime < 2000) {
            onBack()
        } else {
            lastBackPressTime = currentTime
            backPressMessage = "Press back again to exit"
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            if (enableStandByClock) {
                StandByClock()
            }

            lockOnExitMessage?.let { message ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = message,
                        color = Color.Gray,
                        modifier = Modifier.padding(24.dp),
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }

            backPressMessage?.let { message ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        color = Color.DarkGray.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(24.dp),
                        tonalElevation = 4.dp
                    ) {
                        Text(
                            text = message,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
internal fun BlackScreenPreview() {
    QuickUtilsTheme {
        BlackScreen(
            lockOnExitEnabled = true
        )
    }
}
