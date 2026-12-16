package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wifi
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.FormatUtils
import com.example.model.NetworkType
import com.example.ui.MainViewModel
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.BentoProgressTrack
import com.example.ui.components.LivePulseDot
import com.example.ui.components.LiveTrafficSparklineCard
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import kotlinx.coroutines.delay

@Composable
fun SpeedMeterScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speedSample by viewModel.speedSample.collectAsStateWithLifecycle()
    val speedHistory by viewModel.speedHistory.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()

    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    var copiedIp by remember { mutableStateOf(false) }
    LaunchedEffect(copiedIp) {
        if (copiedIp) {
            delay(1800)
            copiedIp = false
        }
    }

    val openSpeedTest: () -> Unit = {
        haptics.performConfirm()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://fast.com")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    val isOffline = speedSample.connectionType == NetworkType.OFFLINE
    val pingText = if (speedSample.pingMs >= 0L) {
        "${speedSample.pingMs} ${AppStrings.ms(appLanguage)}"
    } else {
        "--"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = chromePadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Centered Subscreen Header matching Screen 3
        LuxurySubscreenHeader(
            title = if (isArabic) "نظرة عامة على الشبكة" else "Network Overview",
            onLeftClick = {
                haptics.performSegmentSwitch()
                onNavigateBack()
            },
            leftContentDescription = AppStrings.backToPrevious(appLanguage),
            rightAction = {
                LuxuryCircleButton(
                    icon = Icons.Default.Settings,
                    contentDescription = AppStrings.navSettings(appLanguage),
                    onClick = {
                        haptics.performSegmentSwitch()
                        onNavigateToSettings()
                    },
                    tint = theme.textPrimary,
                    testTagName = "speed_settings_button"
                )
            }
        )

        // 2. Top White Link/Hardware Showcase Card + Key:Value Telemetry Table (matching Screen 3)
        StaggeredLuxuryEntrance(index = 0) {
        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                // Sleek Link Visual Banner
                NetworkModuleShowcaseBanner(
                    connectionName = speedSample.connectionName,
                    connectionType = speedSample.connectionType,
                    downloadFormatted = speedSample.downloadFormatted,
                    isOffline = isOffline,
                    onRunSpeedTest = openSpeedTest,
                    appLanguage = appLanguage
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 5 Clean Aligned Key : Value Spec Rows
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SpecKeyValueRow(
                        label = AppStrings.activeInterface(appLanguage),
                        value = speedSample.connectionName,
                        valueColor = theme.textPrimary
                    )
                    SpecKeyValueRow(
                        label = AppStrings.download(appLanguage),
                        value = speedSample.downloadFormatted,
                        isMono = true
                    )
                    SpecKeyValueRow(
                        label = AppStrings.upload(appLanguage),
                        value = speedSample.uploadFormatted,
                        isMono = true
                    )
                    SpecKeyValueRow(
                        label = AppStrings.localIp(appLanguage),
                        value = if (copiedIp) AppStrings.copiedShort(appLanguage) else speedSample.ipAddress,
                        isMono = !copiedIp,
                        valueColor = if (copiedIp) theme.statusSafe else theme.textPrimary,
                        trailingIcon = Icons.Default.ContentCopy,
                        onClick = {
                            if (speedSample.ipAddress.isNotBlank() && speedSample.ipAddress != "Unknown") {
                                haptics.performConfirm()
                                clipboard.setText(AnnotatedString(speedSample.ipAddress))
                                copiedIp = true
                            }
                        }
                    )
                    SpecKeyValueRow(
                        label = AppStrings.connectionState(appLanguage),
                        value = if (isOffline) AppStrings.disconnected(appLanguage)
                        else (if (isArabic) "متصل · $pingText" else "Healthy · $pingText"),
                        valueColor = if (isOffline) theme.statusDanger else theme.statusSafe
                    )
                }
            }
        }
        }

        // 2b. Compact Bento Upload & Peak Download Pair
        StaggeredLuxuryEntrance(index = 1) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensions.screenPaddingHorizontal),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LuxuryCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.ArrowUpward,
                        contentDescription = null,
                        size = 26.dp,
                        iconSize = 14.dp,
                        tintColor = theme.chartSparkline,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.upload(appLanguage),
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedMetricValue(
                    text = speedSample.uploadFormatted,
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            LuxuryCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.TrendingUp,
                        contentDescription = null,
                        size = 26.dp,
                        iconSize = 14.dp,
                        tintColor = theme.accentPrimary,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.peak(appLanguage),
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedMetricValue(
                    text = FormatUtils.formatSpeed(speedSample.peakDownloadBps),
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        }

        // 3. Live Network Traffic Area Sparkline Card (matching Screen 3 middle card)
        StaggeredLuxuryEntrance(index = 2) {
        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
            LiveTrafficSparklineCard(
                cardTitle = if (isArabic) "مراقبة النطاق الترددي" else "Bandwidth Telemetry",
                trafficHeading = if (isArabic) "حركة البيانات المباشرة" else "Network Traffic",
                primarySpeed = speedSample.downloadFormatted,
                secondaryStat1Label = AppStrings.peak(appLanguage),
                secondaryStat1Value = FormatUtils.formatSpeed(speedSample.peakDownloadBps),
                secondaryStat2Label = AppStrings.upload(appLanguage),
                secondaryStat2Value = speedSample.uploadFormatted,
                samples = speedHistory,
                appLanguage = appLanguage
            )
        }
        }

        // 4. Bottom Peak Utilization Bar Card
        StaggeredLuxuryEntrance(index = 3) {
        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
            val peakBps = speedSample.peakDownloadBps.coerceAtLeast(1.0)
            val utilization = (speedSample.downloadBps / peakBps).toFloat().coerceIn(0f, 1f)
            val utilPct = (utilization * 100f).toInt()

            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${FormatUtils.formatSpeed(speedSample.downloadBps)} / ${FormatUtils.formatSpeed(speedSample.peakDownloadBps)}",
                        color = theme.textPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AnimatedMetricValue(
                        text = "$utilPct%",
                        color = theme.accentPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                BentoProgressTrack(
                    fraction = utilization.coerceAtLeast(0.04f),
                    fillColor = theme.accentPrimary,
                    height = 7.dp
                )
            }
        }
        }
    }
}

@Composable
private fun NetworkModuleShowcaseBanner(
    connectionName: String,
    connectionType: NetworkType,
    downloadFormatted: String,
    isOffline: Boolean,
    onRunSpeedTest: () -> Unit,
    appLanguage: AppLanguage
) {
    val theme = LocalLuxuryTheme.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val icon = when (connectionType) {
        NetworkType.WIFI -> Icons.Default.Wifi
        NetworkType.ETHERNET -> Icons.Default.Router
        NetworkType.OFFLINE -> Icons.Default.NetworkCheck
        else -> Icons.Default.CellTower
    }

    val pinTransition = rememberInfiniteTransition(label = "hardware_pins_wave")
    val pinWavePhase by pinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pin_wave"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(98.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0C1222), Color(0xFF172342))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), theme.accentBright.copy(alpha = 0.25f))
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Decorative hardware-like signal pins with live traveling pulse wave when connected
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pinW = 5.dp.toPx()
            val pinH = 4.dp.toPx()
            val count = 16
            val gap = (size.width - count * pinW) / (count + 1)
            for (i in 0 until count) {
                val dist = kotlin.math.abs(i - pinWavePhase).coerceAtMost(kotlin.math.abs(i + count - pinWavePhase))
                val pulseBoost = if (!isOffline && dist < 3f) (1f - dist / 3f) * 0.65f else 0f
                drawRoundRect(
                    color = theme.accentBright.copy(alpha = 0.22f + pulseBoost),
                    topLeft = Offset(gap + i * (pinW + gap), size.height - pinH),
                    size = Size(pinW, pinH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(listOf(theme.accentPrimary, theme.accentBright))
                        )
                        .border(0.75.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = connectionName,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    AnimatedMetricValue(
                        text = downloadFormatted,
                        color = Color.White,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LivePulseDot(
                            color = if (isOffline) theme.statusDanger else Color(0xFF34D399),
                            isActive = !isOffline,
                            size = 6.dp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isOffline) AppStrings.disconnected(appLanguage) else connectionName,
                            color = Color(0xFFCBD5E1),
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                    .tactileSpringPress(onClick = onRunSpeedTest)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("fast_speedtest_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Speed Test",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isArabic) "اختبار" else "Fast.com",
                        color = Color.White,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecKeyValueRow(
    label: String,
    value: String,
    isMono: Boolean = false,
    valueColor: Color? = null,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    val theme = LocalLuxuryTheme.current
    val resolvedValueColor = valueColor ?: theme.textPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .tactileSpringPress(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = theme.accentPrimary,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(122.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = ":",
            color = theme.textTertiary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = value,
            color = resolvedValueColor,
            fontFamily = if (isMono) HyperMonoFontFamily else HyperDisplayFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = theme.accentPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
