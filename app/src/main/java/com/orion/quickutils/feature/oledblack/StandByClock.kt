package com.orion.quickutils.feature.oledblack

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orion.quickutils.ui.components.CalendarPane
import com.orion.quickutils.ui.components.ClockPane
import com.orion.quickutils.ui.theme.QuickUtilsTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime

@Composable
fun StandByClock() {
    val configuration = LocalConfiguration.current

    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isTablet = configuration.smallestScreenWidthDp >= 600

    var time by remember { mutableStateOf(LocalDateTime.now()) }

    // Tick every second
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalDateTime.now()
            delay(1000)
        }
    }

    StandByClockContent(
        time = time,
        isLandscape = isLandscape,
        isTablet = isTablet
    )
}

@Composable
fun StandByClockContent(
    time: LocalDateTime,
    isLandscape: Boolean,
    isTablet: Boolean
) {
    val windowInfo = LocalWindowInfo.current
    val screenWidth = windowInfo.containerDpSize.width

    val horizontalPadding = if (isTablet) 64.dp else 24.dp
    val verticalPadding = if (isTablet) 48.dp else 16.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        if (isLandscape) {
            // 🌄 LANDSCAPE (Primary iOS StandBy style)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                ClockPane(
                    time = time,
                    modifier = Modifier.weight(1.2f),
                    isTablet = isTablet,
                    isLandscape = true,
                    screenWidth = screenWidth
                )

                Spacer(modifier = Modifier.width(24.dp))

                CalendarPane(
                    time = time,
                    modifier = Modifier.weight(0.8f),
                    isTablet = isTablet,
                    alignStart = true
                )
            }
        } else {
            // 📱 PORTRAIT (fallback mode)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ClockPane(
                    time = time,
                    modifier = Modifier.weight(1f),
                    isTablet = isTablet,
                    isLandscape = false,
                    screenWidth = screenWidth
                )

                Spacer(modifier = Modifier.height(if (isTablet) 32.dp else 16.dp))

                CalendarPane(
                    time = time,
                    modifier = Modifier.weight(1f),
                    isTablet = isTablet,
                    alignStart = false
                )
            }
        }
    }
}

@Preview(
    name = "landscape",
    device = "spec:width=640dp,height=360dp,dpi=480",
    showBackground = true,
    showSystemUi = true
)
@Composable
internal fun StandByClockPreview() {
    QuickUtilsTheme {
        StandByClock()
    }
}