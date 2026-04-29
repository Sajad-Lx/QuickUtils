package com.orion.quickutils.feature.debugsettings

import android.app.Application
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.orion.quickutils.R
import com.orion.quickutils.ui.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object DebugSettingsNavKey : NavKey

fun Navigator.navigateToDebugSettings() {
    navigate(DebugSettingsNavKey)
}

fun EntryProviderScope<NavKey>.debugSettingsEntry(navigator: Navigator) {
    entry<DebugSettingsNavKey> {
        DebugSettingsScreen(navigator)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugSettingsScreen(
    navigator: Navigator,
) {
    val context = LocalContext.current
    val viewModel: DebugSettingsViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return DebugSettingsViewModel(context.applicationContext as Application) as T
            }
        }
    )
    val lifecycleOwner = LocalLifecycleOwner.current

    val isDevEnabled by viewModel.isDevOptionsEnabled.collectAsState()
    val isUsbEnabled by viewModel.isUsbDebuggingEnabled.collectAsState()
    val hasPermission by viewModel.hasPermission.collectAsState()

    val shouldAffectDev by viewModel.shouldAffectDevOptions.collectAsState()
    val shouldAffectUsb by viewModel.shouldAffectUsbDebugging.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.debug_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { navigator.goBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.debug_settings_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (!hasPermission) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.permission_required),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.permission_msg),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.refreshStatus() },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Check Again")
                            }
                        }
                    }
                }
            }

            item {
                StatusCard(
                    title = stringResource(R.string.developer_options),
                    isEnabled = isDevEnabled
                )
            }

            item {
                StatusCard(
                    title = stringResource(R.string.usb_debugging),
                    isEnabled = isUsbEnabled
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Options to affect:",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.developer_options))
                            Switch(
                                checked = shouldAffectDev,
                                onCheckedChange = { viewModel.setShouldAffectDevOptions(it) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.usb_debugging))
                            Switch(
                                checked = shouldAffectUsb,
                                onCheckedChange = { viewModel.setShouldAffectUsbDebugging(it) }
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isAnySelectedEnabled = (shouldAffectDev && isDevEnabled) || (shouldAffectUsb && isUsbEnabled)

                    Button(
                        onClick = {
                            if (isAnySelectedEnabled) {
                                viewModel.disableSelected()
                            } else {
                                viewModel.enableSelected()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = hasPermission && (shouldAffectDev || shouldAffectUsb)
                    ) {
                        Text(
                            if (isAnySelectedEnabled) {
                                stringResource(R.string.disable_options)
                            } else {
                                stringResource(R.string.revert)
                            }
                        )
                    }

                    Button(
                        onClick = { viewModel.openSettings(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.open_settings))
                    }
                }
            }

            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Why disable?",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Some apps (like banking or secure apps) may restrict functionality or refuse to run if Developer Options or USB Debugging are enabled to prevent potential security risks.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun StatusCard(title: String, isEnabled: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, fontWeight = FontWeight.Bold)
            Text(
                text = if (isEnabled) stringResource(R.string.enabled) else stringResource(R.string.disabled),
                color = if (isEnabled) Color.Green else Color.Red,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
