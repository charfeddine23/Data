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
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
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
import com.example.ui.components.LuxuryObsidianHeroCard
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
    val connectionTypeLabel = when (speedSample.connectionType) {
        NetworkType.WIFI -> AppStrings.wifiActive(appLanguage)
        NetworkType.CELLULAR_5G -> AppStrings.cellular5g(appLanguage)
        NetworkType.CELLULAR_4G,
        NetworkType.CELLULAR_3G,
        NetworkType.CELLULAR_GENERIC -> AppStrings.cellularGeneric(appLanguage)
        NetworkType.ETHERNET -> AppStrings.ethernet(appLanguage)
        NetworkType.OFFLINE -> AppStrings.disconnected(appLanguage)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = chromePadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Centered Subscreen Header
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

        // 2. Obsidian Link & Diagnostics Hero Card (Connection, Latency, Local IP, Fast.com Test)
        StaggeredLuxuryEntrance(index = 0) {
            Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                NetworkLinkHeroCard(
                    connectionName = speedSample.localizedConnectionName(appLanguage),
                    connectionType = speedSample.connectionType,
                    connectionTypeLabel = connectionTypeLabel,
                    pingText = pingText,
                    ipAddress = speedSample.localizedIpAddress(appLanguage),
                    copiedIp = copiedIp,
                    isOffline = isOffline,
                    onCopyIp = {
                        if (speedSample.ipAddress.isNotBlank() && speedSample.ipAddress != "Unknown") {
                            haptics.performConfirm()
                            clipboard.setText(AnnotatedString(speedSample.ipAddress))
                            copiedIp = true
                        }
                    },
                    onRunSpeedTest = openSpeedTest,
                    appLanguage = appLanguage
                )
            }
        }

        // 3. Live Network Traffic Area Sparkline Card (Download, Peak, Upload & Interactive Graph)
        StaggeredLuxuryEntrance(index = 1) {
            Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                LiveTrafficSparklineCard(
                    cardTitle = if (isArabic) "مراقبة النطاق الترددي" else "Bandwidth Telemetry",
                    trafficHeading = if (isArabic) "سرعة التنزيل المباشرة" else "Live Throughput",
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

        // 4. Compact Peak Utilization Ratio Card
        StaggeredLuxuryEntrance(index = 2) {
            Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                val peakBps = speedSample.peakDownloadBps.coerceAtLeast(1.0)
                val utilization = (speedSample.downloadBps / peakBps).toFloat().coerceIn(0f, 1f)
                val utilPct = (utilization * 100f).toInt()

                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "نسبة استغلال الذروة" else "Peak Utilization",
                            color = theme.textSecondary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        AnimatedMetricValue(
                            text = "$utilPct%",
                            color = theme.accentPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    BentoProgressTrack(
                        fraction = utilization.coerceAtLeast(0.04f),
                        fillColor = theme.accentPrimary,
                        height = 6.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkLinkHeroCard(
    connectionName: String,
    connectionType: NetworkType,
    connectionTypeLabel: String,
    pingText: String,
    ipAddress: String,
    copiedIp: Boolean,
    isOffline: Boolean,
    onCopyIp: () -> Unit,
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
    val statusGlow = if (isOffline) theme.statusDanger else theme.statusSafe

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

    LuxuryObsidianHeroCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        accentGlow = if (isOffline) theme.statusDanger else theme.accentBright,
        contentPadding = PaddingValues(18.dp)
    ) {
        // Top Row: Interface Badge + Connection Name + Fast.com Speed Test CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(listOf(theme.accentPrimary, theme.accentBright))
                        )
                        .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = connectionName,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOffline) AppStrings.disconnected(appLanguage) else connectionName,
                        color = Color.White,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LivePulseDot(
                            color = statusGlow,
                            isActive = !isOffline,
                            size = 6.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isOffline) AppStrings.disconnected(appLanguage)
                            else "$connectionTypeLabel · $pingText",
                            color = Color.White.copy(alpha = 0.72f),
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.24f), CircleShape)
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

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Telemetry Pill Row: Local IP (tap to copy) + Health Status Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                    .tactileSpringPress(onClick = onCopyIp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${AppStrings.localIp(appLanguage)}: ",
                    color = Color.White.copy(alpha = 0.62f),
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.5.sp,
                    maxLines = 1
                )
                Text(
                    text = if (copiedIp) AppStrings.copiedShort(appLanguage) else ipAddress,
                    color = if (copiedIp) theme.statusSafe else Color.White,
                    fontFamily = if (copiedIp) HyperDisplayFontFamily else HyperMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = AppStrings.localIp(appLanguage),
                    tint = Color.White.copy(alpha = 0.68f),
                    modifier = Modifier.size(13.dp)
                )
            }

            LuxuryBadgePill(
                text = if (isOffline) AppStrings.disconnected(appLanguage)
                else (if (isArabic) "مستقر" else "Healthy"),
                containerColor = statusGlow.copy(alpha = 0.18f),
                contentColor = statusGlow
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Animated Hardware Signal Telemetry Pins
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        ) {
            val pinW = 5.dp.toPx()
            val pinH = size.height
            val count = 16
            val gap = (size.width - count * pinW) / (count + 1)
            for (i in 0 until count) {
                val dist = kotlin.math.abs(i - pinWavePhase).coerceAtMost(kotlin.math.abs(i + count - pinWavePhase))
                val pulseBoost = if (!isOffline && dist < 3f) (1f - dist / 3f) * 0.65f else 0f
                drawRoundRect(
                    color = theme.accentBright.copy(alpha = 0.22f + pulseBoost),
                    topLeft = Offset(gap + i * (pinW + gap), 0f),
                    size = Size(pinW, pinH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }
    }
}
