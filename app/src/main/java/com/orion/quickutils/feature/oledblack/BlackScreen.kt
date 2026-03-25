package com.orion.quickutils.feature.oledblack

import android.app.Activity
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.orion.quickutils.ui.navigation.Navigator
import com.orion.quickutils.ui.theme.QuickUtilsTheme
import kotlinx.serialization.Serializable

@Serializable
data class BlackScreenNavKey(val isFullScreen: Boolean) : NavKey

fun Navigator.navigateToOledBlack(
    isFullScreen: Boolean
) {
    navigate(BlackScreenNavKey(isFullScreen))
}

fun EntryProviderScope<NavKey>.oledBlackEntry(navigator: Navigator) {
    entry<BlackScreenNavKey> { key ->
        BlackScreen(
            onBack = { navigator.goBack() },
            isFullScreen = key.isFullScreen
        )
    }
}

@Composable
fun BlackScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    isFullScreen: Boolean = true,
) {
    val view = LocalView.current
    val context = LocalContext.current
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    val window = remember(view) { (view.context as? Activity)?.window }
    val windowInsetsController = remember(window, view) {
        window?.let { WindowInsetsControllerCompat(it, view) }
    }

    DisposableEffect(Unit) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            windowInsetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(isFullScreen) {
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

    BackHandler {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastBackPressTime < 2000) {
            onBack()
        } else {
            lastBackPressTime = currentTime
            Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {}
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
internal fun BlackScreenPreview() {
    QuickUtilsTheme {
        BlackScreen()
    }
}