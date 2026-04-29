package com.orion.quickutils.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orion.quickutils.ui.theme.QuickUtilsTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ClockPane(
    time: LocalDateTime,
    modifier: Modifier = Modifier,
    isTablet: Boolean,
    isLandscape: Boolean,
    screenWidth: Dp
) {
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    val text = time.format(formatter)

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = if (isLandscape) Alignment.CenterStart else Alignment.Center
    ) {
        val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }

        var fontSize by remember(text) { mutableFloatStateOf(maxWidth.value * 0.25f) }
        var readyToDraw by remember { mutableStateOf(false) }

        Text(
            text = text,
            color = Color.White,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-3).sp,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { result ->
                if (!readyToDraw) {
                    if (result.didOverflowWidth) {
                        fontSize *= 0.92f
                    } else {
                        readyToDraw = true
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0)
@Composable
internal fun ClockPanePreview() {
    QuickUtilsTheme {
        ClockPane(
            time = LocalDateTime.now(),
            isTablet = false,
            isLandscape = true,
            screenWidth = 320.dp
        )
    }
}