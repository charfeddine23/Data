package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.FormatUtils
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import com.example.update.AppUpdateInfo
import com.example.update.AppUpdateUiState

@Composable
fun AppUpdateDialog(
    state: AppUpdateUiState,
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onStartUpdate: (AppUpdateInfo) -> Unit,
    onInstallNow: (AppUpdateUiState.ReadyToInstall) -> Unit,
    onRequestInstallPermission: () -> Unit
) {
    val activeInfo: AppUpdateInfo? = when (state) {
        is AppUpdateUiState.Available -> state.info
        is AppUpdateUiState.Downloading -> state.info
        is AppUpdateUiState.ReadyToInstall -> state.info
        is AppUpdateUiState.NeedsInstallPermission -> state.info
        is AppUpdateUiState.Error -> state.info
        else -> null
    }

    if (activeInfo == null && state !is AppUpdateUiState.Error) return

    val theme = LocalLuxuryTheme.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val entranceScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "update_dialog_scale"
    )

    Dialog(
        onDismissRequest = {
            if (state !is AppUpdateUiState.Downloading) onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = state !is AppUpdateUiState.Downloading,
            dismissOnClickOutside = state !is AppUpdateUiState.Downloading
        )
    ) {
        LuxuryCard(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 376.dp)
                .graphicsLayer {
                    scaleX = entranceScale
                    scaleY = entranceScale
                },
            cornerRadius = 26.dp,
            elevation = 16.dp,
            contentPadding = PaddingValues(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LuxuryBadgePill(
                    text = if (activeInfo != null) "v${activeInfo.versionName}" else "HyperNet",
                    containerColor = theme.accentSoftPill,
                    contentColor = theme.accentPrimary
                )
                if (state !is AppUpdateUiState.Downloading) {
                    LuxuryCircleButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        onClick = onDismiss,
                        size = 34.dp,
                        iconSize = 16.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LuxuryIconBadge(
                    icon = when (state) {
                        is AppUpdateUiState.ReadyToInstall -> Icons.Default.CheckCircle
                        is AppUpdateUiState.NeedsInstallPermission -> Icons.Default.Security
                        else -> Icons.Default.RocketLaunch
                    },
                    contentDescription = null,
                    size = 56.dp,
                    iconSize = 28.dp,
                    shape = CircleShape,
                    tintColor = theme.accentPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when (state) {
                        is AppUpdateUiState.Downloading -> if (isArabic) "جاري تنزيل التحديث..." else "Downloading Update..."
                        is AppUpdateUiState.ReadyToInstall -> if (isArabic) "التحديث جاهز للتثبيت" else "Ready to Install"
                        is AppUpdateUiState.NeedsInstallPermission -> if (isArabic) "مطلوب إذن التثبيت" else "Install Permission Needed"
                        is AppUpdateUiState.Error -> if (isArabic) "تعذر تنزيل التحديث" else "Update Failed"
                        else -> if (isArabic) "تحديث جديد متاح" else "New Update Available"
                    },
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                when (state) {
                    is AppUpdateUiState.Available -> {
                        Text(
                            text = state.info.releaseNotes.ifBlank {
                                if (isArabic) "تحسينات في الأداء والتصميم الفاخر الجديد." else "Performance improvements & refined luxury design."
                            },
                            color = theme.textSecondary,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        LuxuryPillCtaButton(
                            text = if (isArabic) "تحديث الآن" else "Update Now",
                            leadingIcon = Icons.Default.Download,
                            onClick = {
                                haptics.performConfirm()
                                onStartUpdate(state.info)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "start_app_update_button"
                        )
                    }

                    is AppUpdateUiState.Downloading -> {
                        val pct = (state.progress * 100f).toInt().coerceIn(0, 100)
                        Text(
                            text = "${FormatUtils.formatBytes(state.downloadedBytes)} / ${FormatUtils.formatBytes(state.totalBytes)}",
                            color = theme.textSecondary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(theme.ringTrack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(state.progress.coerceIn(0.04f, 1f))
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(listOf(theme.accentPrimary, theme.accentBright))
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$pct%",
                            color = theme.accentPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    is AppUpdateUiState.ReadyToInstall -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        LuxuryPillCtaButton(
                            text = if (isArabic) "تثبيت التحديث" else "Install Now",
                            leadingIcon = Icons.Default.InstallMobile,
                            onClick = {
                                haptics.performConfirm()
                                onInstallNow(state)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is AppUpdateUiState.NeedsInstallPermission -> {
                        Text(
                            text = if (isArabic) "يرجى السماح لتطبيق HyperNet بتثبيت التحديثات." else "Allow HyperNet to install update packages.",
                            color = theme.textSecondary,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LuxuryPillCtaButton(
                            text = if (isArabic) "منح إذن التثبيت" else "Grant Permission",
                            leadingIcon = Icons.Default.Security,
                            onClick = {
                                haptics.performConfirm()
                                onRequestInstallPermission()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is AppUpdateUiState.Error -> {
                        Text(
                            text = if (isArabic) state.messageAr else state.messageEn,
                            color = theme.statusDanger,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                        if (state.info != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            LuxuryPillCtaButton(
                                text = if (isArabic) "إعادة المحاولة" else "Retry",
                                leadingIcon = Icons.Default.Download,
                                onClick = {
                                    haptics.performConfirm()
                                    onStartUpdate(state.info)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}
