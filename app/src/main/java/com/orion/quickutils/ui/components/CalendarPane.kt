package com.orion.quickutils.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orion.quickutils.ui.theme.QuickUtilsTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun CalendarPane(
    time: LocalDateTime,
    modifier: Modifier = Modifier,
    isTablet: Boolean,
    alignStart: Boolean
) {
    val dayFormatter = DateTimeFormatter.ofPattern("EEEE")
    val dateFormatter = DateTimeFormatter.ofPattern("MMMM d")

    val accent = Color(0xFFFF3B30) // iOS red vibe

    val daySize = if (isTablet) 28.sp else 16.sp
    val dateSize = if (isTablet) 52.sp else 28.sp

    Column(
        modifier = modifier,
        horizontalAlignment = if (alignStart) Alignment.Start else Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = time.format(dayFormatter).uppercase(),
            color = accent,
            fontSize = daySize,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = time.format(dateFormatter),
            color = Color.White,
            fontSize = dateSize,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .width(48.dp)
                .height(4.dp)
                .background(Color.DarkGray, RoundedCornerShape(50))
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0)
@Composable
internal fun CalendarPanePreview() {
    QuickUtilsTheme {
        CalendarPane(
            time = LocalDateTime.now(),
            isTablet = false,
            alignStart = true,
        )
    }
}