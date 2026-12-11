package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.FormatUtils
import com.example.model.LiveSpeedSample
import com.example.model.NetworkType
import com.example.ui.MainViewModel
import com.example.ui.components.ContinuousThroughputGraph
import com.example.ui.components.GlassContainer
import com.example.ui.components.IosLiquidGlassIconBadge
import com.example.ui.components.IosLiquidGlassInsetDivider
import com.example.ui.components.RoyalBlueHeroHeader
import com.example.ui.components.RoyalTopBarRow
import com.example.ui.components.TelecomBadgePill
import com.example.ui.components.TelecomCard
import com.example.ui.components.TelecomSectionTitleRow
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.components.telecomCardBackground
import com.example.ui.components.telecomHairlineBorder
import com.example.ui.components.telecomSoftPillBackground
import com.example.ui.components.telecomWellBackground
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpeedMeterScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val speedSample by viewModel.speedSample.collectAsStateWithLifecycle()
    val speedHistory by viewModel.speedHistory.collectAsStateWithLifecycle()
    val uploadSpeedHistory by viewModel.uploadSpeedHistory.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val context = LocalContext.current
    val haptics = rememberAppHaptics()

    val openSpeedTest: () -> Unit = {
        haptics.performConfirm()
        val speedTestUrl = "https://fast.com"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(speedTestUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=speedtest")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {}
        }
    }

    val isOffline = (speedSample.connectionType == NetworkType.OFFLINE)
    val peakPrefix = if (appLanguage == AppLanguage.ARABIC) "الذروة: " else "Peak: "
    val primaryBlue = glassStyle.accentPrimary
    val pingText = if (speedSample.pingMs >= 0L) {
        "${speedSample.pingMs} ${AppStrings.ms(appLanguage)}"
    } else {
        "--"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Royal Cobalt Hero Header + Overlapping Pure-White Speedometer Dial Card
        RoyalBlueHeroHeader(
            overlapDp = 52.dp,
            bottomPaddingAfterHero = 12.dp,
            headerContent = {
                RoyalTopBarRow(
                    title = AppStrings.speedMeterTitle(appLanguage),
                    subtitle = "${speedSample.connectionName} • $pingText",
                    appLanguage = appLanguage
                )
            },
            heroCardContent = {
                val pulseTransition = rememberInfiniteTransition(label = "cockpit_pulse")
                val pulseAlpha by pulseTransition.animateFloat(
                    initialValue = 0.35f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1100),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "live_dot_alpha"
                )
                val statusColor = if (isOffline) glassStyle.statusDanger else glassStyle.statusSafe

                TelecomCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    elevation = 6.dp,
                    contentPadding = PaddingValues(vertical = 16.dp, horizontal = 14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Cockpit Live Link Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(telecomSoftPillBackground(glassStyle, statusColor))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(statusColor.copy(alpha = if (isOffline) 1f else pulseAlpha))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isOffline) {
                                        if (appLanguage == AppLanguage.ARABIC) "غير متصل" else "OFFLINE"
                                    } else {
                                        if (appLanguage == AppLanguage.ARABIC) "بث مباشر" else "LIVE LINK"
                                    },
                                    color = statusColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            TelecomBadgePill(
                                text = "${speedSample.connectionName} • $pingText",
                                containerColor = telecomSoftPillBackground(glassStyle, primaryBlue),
                                contentColor = primaryBlue
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(dimensions.speedometerDialSize * 0.92f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                primaryBlue.copy(alpha = if (isOffline) 0.04f else 0.14f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            SpeedometerDial(
                                currentSpeedBps = speedSample.downloadBps,
                                formattedSpeed = speedSample.downloadFormatted,
                                appLanguage = appLanguage,
                                onOpenSpeedTest = openSpeedTest,
                                modifier = Modifier.size(dimensions.speedometerDialSize)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Cockpit Telemetry Strip: Download | Upload | Latency
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(telecomWellBackground(glassStyle))
                                .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CockpitMiniStat(
                                label = if (appLanguage == AppLanguage.ARABIC) "التحميل" else "DOWN",
                                value = speedSample.downloadFormatted,
                                accentColor = primaryBlue,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(telecomHairlineBorder(glassStyle))
                            )
                            CockpitMiniStat(
                                label = if (appLanguage == AppLanguage.ARABIC) "الرفع" else "UP",
                                value = speedSample.uploadFormatted,
                                accentColor = glassStyle.accentSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(telecomHairlineBorder(glassStyle))
                            )
                            CockpitMiniStat(
                                label = if (appLanguage == AppLanguage.ARABIC) "الاستجابة" else "PING",
                                value = pingText,
                                accentColor = glassStyle.statusWarning,
                                modifier = Modifier.weight(0.75f)
                            )
                        }
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensions.screenPaddingHorizontal),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (dimensions.isTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.gridSpacing)
                ) {
                    SpeedTelemetryCard(
                        title = AppStrings.currentDownload(appLanguage),
                        speed = speedSample.downloadFormatted,
                        peak = "$peakPrefix${FormatUtils.formatSpeed(speedSample.peakDownloadBps)}",
                        icon = Icons.Default.ArrowDownward,
                        accentColor = primaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    SpeedTelemetryCard(
                        title = AppStrings.currentUpload(appLanguage),
                        speed = speedSample.uploadFormatted,
                        peak = "$peakPrefix${FormatUtils.formatSpeed(speedSample.peakUploadBps)}",
                        icon = Icons.Default.ArrowUpward,
                        accentColor = glassStyle.accentSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SpeedTelemetryCard(
                        title = AppStrings.currentDownload(appLanguage),
                        speed = speedSample.downloadFormatted,
                        peak = "$peakPrefix${FormatUtils.formatSpeed(speedSample.peakDownloadBps)}",
                        icon = Icons.Default.ArrowDownward,
                        accentColor = primaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    SpeedTelemetryCard(
                        title = AppStrings.currentUpload(appLanguage),
                        speed = speedSample.uploadFormatted,
                        peak = "$peakPrefix${FormatUtils.formatSpeed(speedSample.peakUploadBps)}",
                        icon = Icons.Default.ArrowUpward,
                        accentColor = glassStyle.accentSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ContinuousThroughputGraph(
                dataPoints = speedHistory,
                currentSpeedBps = speedSample.downloadBps,
                uploadDataPoints = uploadSpeedHistory,
                currentUploadBps = speedSample.uploadBps,
                isOffline = isOffline,
                appLanguage = appLanguage,
                modifier = Modifier.fillMaxWidth()
            )

            TelecomSectionTitleRow(
                title = AppStrings.networkDiagnostics(appLanguage)
            )

            NetworkDiagnosticsCard(
                speedSample = speedSample,
                appLanguage = appLanguage
            )
        }

        Spacer(modifier = Modifier.height(chromePadding.calculateBottomPadding()))
    }
}

@Composable
fun NetworkDiagnosticsCard(
    speedSample: LiveSpeedSample,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val primaryBlue = glassStyle.accentPrimary

    val connectionNameTranslated = if (appLanguage == AppLanguage.ARABIC) {
        when (speedSample.connectionType) {
            NetworkType.WIFI -> "واي فاي"
            NetworkType.CELLULAR_5G -> "شبكة الجيل الخامس 5G"
            NetworkType.CELLULAR_4G -> "شبكة الجيل الرابع 4G"
            NetworkType.CELLULAR_3G -> "شبكة الجيل الثالث 3G"
            NetworkType.CELLULAR_GENERIC -> "بيانات الجوال"
            NetworkType.ETHERNET -> "إيثرنت"
            NetworkType.OFFLINE -> "غير متصل"
        }
    } else {
        when (speedSample.connectionType) {
            NetworkType.WIFI -> "Wi-Fi"
            NetworkType.CELLULAR_5G -> "5G Cellular"
            NetworkType.CELLULAR_4G -> "4G LTE"
            NetworkType.CELLULAR_3G -> "3G Mobile"
            NetworkType.CELLULAR_GENERIC -> "Cellular Data"
            NetworkType.ETHERNET -> "Ethernet"
            NetworkType.OFFLINE -> "Disconnected"
        }
    }

    val disconnectedLabel = if (appLanguage == AppLanguage.ARABIC) "غير متصل" else "Disconnected"
    val unknownLabel = if (appLanguage == AppLanguage.ARABIC) "غير متوفر" else "Unavailable"
    val latencyUnit = if (appLanguage == AppLanguage.ARABIC) "مللي ثانية" else "ms"

    val clipboardManager = LocalClipboardManager.current
    val haptics = rememberAppHaptics()
    var copiedKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedKey) {
        if (copiedKey != null) {
            delay(1800L)
            copiedKey = null
        }
    }

    val hasValidIface = speedSample.connectionName != "Disconnected" && speedSample.connectionName.isNotBlank()
    val hasValidIp = speedSample.ipAddress != "Unknown" && speedSample.ipAddress.isNotBlank()
    val interfaceDisplay = if (!hasValidIface) disconnectedLabel else speedSample.connectionName
    val ipDisplay = if (!hasValidIp) unknownLabel else speedSample.ipAddress
    val pingDisplay = if (speedSample.pingMs >= 0L) "${speedSample.pingMs} $latencyUnit" else "--"

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            DiagnosticRow(
                icon = Icons.Default.Router,
                tint = primaryBlue,
                label = AppStrings.activeInterface(appLanguage),
                value = interfaceDisplay,
                useMono = false,
                copiedBadgeText = if (copiedKey == "iface") AppStrings.copiedShort(appLanguage) else null,
                onCopyClick = if (hasValidIface) {
                    {
                        haptics.performConfirm()
                        clipboardManager.setText(AnnotatedString(interfaceDisplay))
                        copiedKey = "iface"
                    }
                } else null
            )
            IosLiquidGlassInsetDivider()
            DiagnosticRow(
                icon = Icons.Default.Public,
                tint = glassStyle.accentSecondary,
                label = AppStrings.localIp(appLanguage),
                value = ipDisplay,
                useMono = true,
                copiedBadgeText = if (copiedKey == "ip") AppStrings.copiedShort(appLanguage) else null,
                onCopyClick = if (hasValidIp) {
                    {
                        haptics.performConfirm()
                        clipboardManager.setText(AnnotatedString(ipDisplay))
                        copiedKey = "ip"
                    }
                } else null
            )
            IosLiquidGlassInsetDivider()
            DiagnosticRow(
                icon = Icons.Default.NetworkCheck,
                tint = glassStyle.statusWarning,
                label = AppStrings.estimatedLatency(appLanguage),
                value = pingDisplay,
                useMono = true
            )
            IosLiquidGlassInsetDivider()
            DiagnosticRow(
                icon = Icons.Default.SignalCellularAlt,
                tint = glassStyle.statusSafe,
                label = AppStrings.connectionState(appLanguage),
                value = connectionNameTranslated,
                useMono = false
            )
        }
    }
}

@Composable
fun SpeedometerDial(
    currentSpeedBps: Double,
    formattedSpeed: String,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    onOpenSpeedTest: () -> Unit = {}
) {
    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val primaryAccent = glassStyle.accentPrimary
    val secondaryAccent = glassStyle.accentSecondary
    val trackColor = glassStyle.progressTrackBg

    val currentMbps = (currentSpeedBps / 1_000_000.0).toFloat().coerceAtLeast(0f)
    val scaleMaxMbps = when {
        currentMbps <= 10f -> 10f
        currentMbps <= 50f -> 50f
        currentMbps <= 100f -> 100f
        currentMbps <= 250f -> 250f
        currentMbps <= 500f -> 500f
        else -> 1000f
    }
    val sweepFraction = if (currentSpeedBps <= 0.0) 0f else (currentMbps / scaleMaxMbps).coerceIn(0f, 1f)

    val animatedSweep by animateFloatAsState(
        targetValue = sweepFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "speedometer_sweep"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = dimensions.speedometerDialStroke.toPx()
            val tickInset = 10.dp.toPx()
            val arcMargin = strokeWidth + tickInset
            val arcSize = size.width - arcMargin * 2f
            val topLeft = Offset(arcMargin, arcMargin)
            val center = Offset(size.width / 2f, size.height / 2f)

            val tickOuterR = size.width / 2f - 2.dp.toPx()
            val totalTicks = 36
            for (i in 0..totalTicks) {
                val frac = i / totalTicks.toFloat()
                val deg = 150f + frac * 240f
                val rad = Math.toRadians(deg.toDouble())
                val isMajor = i % 6 == 0
                val innerR = tickOuterR - (if (isMajor) 7.dp.toPx() else 4.dp.toPx())
                val isLit = animatedSweep > 0.005f && frac <= animatedSweep
                drawLine(
                    color = if (isLit) primaryAccent else glassStyle.textTertiary.copy(alpha = 0.25f),
                    start = Offset(
                        center.x + innerR * cos(rad).toFloat(),
                        center.y + innerR * sin(rad).toFloat()
                    ),
                    end = Offset(
                        center.x + tickOuterR * cos(rad).toFloat(),
                        center.y + tickOuterR * sin(rad).toFloat()
                    ),
                    strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            drawArc(
                color = trackColor,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            if (animatedSweep > 0.005f) {
                val activeSweep = 240f * animatedSweep
                drawArc(
                    brush = Brush.sweepGradient(
                        0.35f to primaryAccent,
                        0.75f to secondaryAccent,
                        1.0f to primaryAccent
                    ),
                    startAngle = 150f,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                val angleRad = Math.toRadians((150f + activeSweep).toDouble())
                val radius = arcSize / 2f
                val cx = center.x + radius * cos(angleRad).toFloat()
                val cy = center.y + radius * sin(angleRad).toFloat()

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryAccent.copy(alpha = 0.42f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = 16.dp.toPx()
                    ),
                    radius = 16.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = primaryAccent,
                    radius = 7.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.5.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }

        val speedTestLabel = if (appLanguage == AppLanguage.ARABIC) "قياس سرعة الإنترنت" else "Test Internet Speed"
        Box(
            modifier = Modifier
                .size(dimensions.speedometerInnerWell)
                .tactileSpringPress(pressedScale = 0.94f, onClick = onOpenSpeedTest)
                .shadow(elevation = 4.dp, shape = CircleShape, spotColor = Color(0x180F172A))
                .clip(CircleShape)
                .background(telecomCardBackground(glassStyle))
                .border(1.dp, telecomHairlineBorder(glassStyle), CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = speedTestLabel,
                    onClick = onOpenSpeedTest
                )
                .testTag("speedometer_open_speed_test"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = speedTestLabel,
                    tint = primaryAccent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = formattedSpeed,
                    fontFamily = HyperMonoFontFamily,
                    color = glassStyle.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = AppStrings.liveBandwidth(appLanguage),
                        color = glassStyle.textSecondary,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = speedTestLabel,
                        tint = primaryAccent,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SpeedTelemetryCard(
    title: String,
    speed: String,
    peak: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    GlassContainer(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(15.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IosLiquidGlassIconBadge(
                    icon = icon,
                    contentDescription = title,
                    size = 30.dp,
                    iconSize = 15.dp,
                    tintColor = accentColor,
                    shape = CircleShape
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    color = glassStyle.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = speed,
                fontFamily = HyperMonoFontFamily,
                color = glassStyle.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = peak,
                fontFamily = HyperMonoFontFamily,
                color = glassStyle.textTertiary,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DiagnosticRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    useMono: Boolean = false,
    copiedBadgeText: String? = null,
    onCopyClick: (() -> Unit)? = null
) {
    val glassStyle = LocalLiquidGlass.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (onCopyClick != null) {
                    Modifier.clickable(onClick = onCopyClick)
                } else Modifier
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IosLiquidGlassIconBadge(
                icon = icon,
                contentDescription = null,
                size = 30.dp,
                iconSize = 15.dp,
                tintColor = tint,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = glassStyle.textSecondary,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (copiedBadgeText != null) {
                TelecomBadgePill(
                    text = copiedBadgeText,
                    containerColor = glassStyle.statusSafe.copy(alpha = 0.14f),
                    contentColor = glassStyle.statusSafe
                )
            } else {
                Text(
                    text = value,
                    fontFamily = if (useMono) HyperMonoFontFamily else com.example.ui.theme.HyperDisplayFontFamily,
                    color = glassStyle.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                if (onCopyClick != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = glassStyle.textTertiary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CockpitMiniStat(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = glassStyle.textTertiary,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = HyperMonoFontFamily,
            color = accentColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
