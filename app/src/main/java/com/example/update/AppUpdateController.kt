package com.example.update

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class AppUpdateController(
    private val application: Application,
    private val scope: CoroutineScope
) {
    private val appUpdateManager = AppUpdateManager(application)
    private val _appUpdateState = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Hidden)
    val appUpdateState: StateFlow<AppUpdateUiState> = _appUpdateState.asStateFlow()

    fun checkForAppUpdate(manual: Boolean = true) {
        scope.launch {
            if (manual) {
                _appUpdateState.value = AppUpdateUiState.Checking
            }
            when (val result = appUpdateManager.checkLatestRelease()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _appUpdateState.value = AppUpdateUiState.Available(result.info)
                }
                is UpdateCheckResult.UpToDate -> {
                    if (manual) {
                        _appUpdateState.value = AppUpdateUiState.UpToDate
                    }
                }
                is UpdateCheckResult.Failed -> {
                    if (manual) {
                        _appUpdateState.value = AppUpdateUiState.Error(
                            messageAr = result.messageAr,
                            messageEn = result.messageEn,
                            info = null
                        )
                    }
                }
            }
        }
    }

    fun startInAppUpdateDownload(info: AppUpdateInfo) {
        if (_appUpdateState.value is AppUpdateUiState.Downloading) return
        scope.launch {
            _appUpdateState.value = AppUpdateUiState.Downloading(
                info = info,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = info.apkSizeBytes
            )
            try {
                val apkFile = appUpdateManager.downloadApk(info) { progress, downloaded, total ->
                    _appUpdateState.value = AppUpdateUiState.Downloading(
                        info = info,
                        progress = progress,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                }
                if (appUpdateManager.canInstallPackages()) {
                    _appUpdateState.value = AppUpdateUiState.ReadyToInstall(info, apkFile)
                    val launched = appUpdateManager.triggerSystemApkInstaller(application, apkFile)
                    if (!launched) {
                        _appUpdateState.value = AppUpdateUiState.Error(
                            messageAr = "تعذر فتح مثبت النظام لتثبيت التحديث.",
                            messageEn = "Could not launch the system installer for this update.",
                            info = info
                        )
                    }
                } else {
                    _appUpdateState.value = AppUpdateUiState.NeedsInstallPermission(info, apkFile)
                }
            } catch (_: Exception) {
                _appUpdateState.value = AppUpdateUiState.Error(
                    messageAr = "تعذر تنزيل التحديث. تحقق من اتصالك بالإنترنت وحاول مرة أخرى.",
                    messageEn = "Unable to download update. Check your connection and retry.",
                    info = info
                )
            }
        }
    }

    fun installDownloadedUpdate(readyState: AppUpdateUiState.ReadyToInstall) {
        if (!appUpdateManager.canInstallPackages()) {
            _appUpdateState.value = AppUpdateUiState.NeedsInstallPermission(
                info = readyState.info,
                apkFile = readyState.apkFile
            )
            return
        }
        val launched = appUpdateManager.triggerSystemApkInstaller(application, readyState.apkFile)
        if (!launched) {
            _appUpdateState.value = AppUpdateUiState.Error(
                messageAr = "تعذر فتح مثبت النظام لتثبيت التحديث.",
                messageEn = "Could not launch the system installer for this update.",
                info = readyState.info
            )
        }
    }

    fun requestInstallPermission() {
        appUpdateManager.launchInstallPermissionSettings(application)
    }

    fun resumePendingInstallIfPermitted() {
        val current = _appUpdateState.value
        if (current is AppUpdateUiState.NeedsInstallPermission &&
            appUpdateManager.canInstallPackages()
        ) {
            val ready = AppUpdateUiState.ReadyToInstall(current.info, current.apkFile)
            _appUpdateState.value = ready
            val launched = appUpdateManager.triggerSystemApkInstaller(application, current.apkFile)
            if (!launched) {
                _appUpdateState.value = AppUpdateUiState.Error(
                    messageAr = "تعذر فتح مثبت النظام لتثبيت التحديث.",
                    messageEn = "Could not launch the system installer for this update.",
                    info = current.info
                )
            }
        }
    }

    fun dismissUpdateDialog() {
        _appUpdateState.value = AppUpdateUiState.Hidden
    }
}
