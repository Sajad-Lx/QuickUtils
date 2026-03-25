package com.orion.quickutils.feature.networkping

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.orion.quickutils.ui.navigation.Navigator
import com.orion.quickutils.ui.theme.QuickUtilsTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object PingNavKey : NavKey

fun Navigator.navigateToNetworkPing() {
    navigate(PingNavKey)
}

fun EntryProviderScope<NavKey>.networkPingEntry(navigator: Navigator) {
    entry<PingNavKey> {
        PingScreen(
            onBack = { navigator.goBack() })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PingScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    var url by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("4") }
    val logs = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val onSend = {
        if (url.isNotBlank()) {
            val hostInput = url
            val pingCount = count.toIntOrNull() ?: 4
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            scope.launch {
                logs.add("--- Starting Ping: $hostInput (x$pingCount) ---")
                PingUtils.executePing(hostInput, pingCount).collect { logLine ->
                    logs.add(logLine)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Network Ping") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (logs.isNotEmpty()) {
                        IconButton(onClick = { logs.clear() }) {
                            Icon(Icons.Default.ClearAll, contentDescription = "Clear logs")
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = url,
                            onValueChange = { url = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Address (e.g., google.com)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Next,
                                autoCorrectEnabled = false
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        TextField(
                            value = count,
                            onValueChange = { if (it.all { char -> char.isDigit() }) count = it },
                            modifier = Modifier.width(80.dp),
                            label = { Text("Count") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Send
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = { onSend() }
                            )
                        )
                    }
                    Spacer(Modifier.padding(vertical = 4.dp))
                    Button(
                        onClick = { onSend() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Send Ping")
                    }
                }
            }
        }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal,
                    ),
                )
                .padding(horizontal = 16.dp),
            reverseLayout = true
        ) {
            items(logs.toList().reversed()) { log ->
                Text(
                    text = log,
                    style = if (log.startsWith("---")) {
                        MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
                    } else {
                        MaterialTheme.typography.bodySmall
                    },
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
internal fun PingScreenPreview() {
    QuickUtilsTheme {
        PingScreen()
    }
}
