package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.navigation.DataPulseApp
import com.example.ui.theme.DataPulseTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        setContent {
            val appThemeMode by viewModel.appThemeMode.collectAsStateWithLifecycle()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()

            DataPulseTheme(
                appThemeMode = appThemeMode,
                themeMode = themeMode,
                appLanguage = appLanguage
            ) {
                // Request Phone State (for Dual SIM carrier resolution) & Notification permissions
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    viewModel.loadSimCards()
                }

                LaunchedEffect(Unit) {
                    val permissionsToRequest = buildList {
                        if (ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.READ_PHONE_STATE
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            add(Manifest.permission.READ_PHONE_STATE)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    if (permissionsToRequest.isNotEmpty()) {
                        permissionLauncher.launch(permissionsToRequest.toTypedArray())
                    }
                }

                DataPulseApp(
                    viewModel = viewModel,
                    onRequestUsagePermission = { openUsageAccessSettings() },
                    onOpenAppInfo = { openAppInfoSettings() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val dest = intent?.getStringExtra(com.example.util.SmartAlertNotifier.EXTRA_NAV_DESTINATION)
        if (!dest.isNullOrBlank()) {
            viewModel.setTargetNavDestination(dest)
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.setForegroundMonitoringActive(true)
    }

    override fun onResume() {
        super.onResume()
        // Refresh stats automatically when returning from Settings or background
        viewModel.refreshAll()
        viewModel.resumePendingInstallIfPermitted()
    }

    override fun onStop() {
        super.onStop()
        viewModel.setForegroundMonitoringActive(false)
    }

    private fun openUsageAccessSettings() {
        // Many Android versions and custom ROMs (MIUI, HyperOS, ColorOS, Samsung) crash or ignore package: URI on ACTION_USAGE_ACCESS_SETTINGS
        try {
            val generalIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(generalIntent)
        } catch (_: Exception) {
            try {
                val packageIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(packageIntent)
            } catch (_: Exception) {
                openAppInfoSettings()
            }
        }
    }

    private fun openAppInfoSettings() {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            startActivity(intent)
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
                // Ignore fallback
            }
        }
    }
}
