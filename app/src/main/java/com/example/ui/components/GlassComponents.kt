package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.FormatUtils
import com.example.model.LiveSpeedSample
import com.example.model.NetworkType
import com.example.model.QuotaStatus
import com.example.ui.theme.CyanTelecom
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RoyalBlueActive
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.RoyalBlueLightPill
import com.example.ui.theme.TelecomBorder
import com.example.ui.theme.TelecomCardWhite
import com.example.ui.theme.TelecomWellBg
import com.example.ui.theme.contrastOnColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Crisp Pure-White / Clean Dark Elevated Fintech Card Container.
 * Zero blur, zero translucent glass smears, clean 1dp hairline border (#E2E8F0) & soft elevation.
 */
@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    enableBlur: Boolean = false,
    enableBreathingGlow: Boolean = false,
    glowColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val effectiveBg = backgroundColor ?: if (glassStyle.isDark) glassStyle.surfaceColor else TelecomCardWhite
    val effectiveBorder = borderColor ?: if (glassStyle.isDark) glassStyle.borderColor.copy(alpha = 0.45f) else TelecomBorder

    val interactiveModifier = if (onClick != null) {
        modifier.tactileSpringPress(pressedScale = 0.98f, onClick = onClick)
    } else {
        modifier
    }

    Box(
        modifier = interactiveModifier
            .then(
                if (glassStyle.isNeumorphic) {
                    Modifier.neumorphicDepth(
                        shape = shape,
                        lightColor = glassStyle.neumorphicHighlight,
                        darkColor = glassStyle.neumorphicShadow,
                        offsetDp = 5.dp,
                        surfaceColor = effectiveBg,
                        blurDp = 10.dp
                    )
                } else {
                    Modifier.shadow(
                        elevation = 3.dp,
                        shape = shape,
                        spotColor = Color(0x140F172A),
                        ambientColor = Color(0x0A0F172A)
                    )
                }
            )
            .clip(shape)
            .background(effectiveBg, shape)
            .border(width = 1.dp, color = effectiveBorder, shape = shape)
            .padding(contentPadding)
    ) {
        content()
    }
}

/**
 * Royal Blue Header Top App Bar kept compatible if called directly.
 */
@Composable
fun PersistentTopAppBar(
    speedSample: LiveSpeedSample,
    appLanguage: AppLanguage,
    isSettingsActive: Boolean,
    onOpenSettings: () -> Unit,
    isForecastActive: Boolean = false,
    onOpenForecast: () -> Unit = {},
    title: String = "HyperNet",
    onUsageTipClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(brush = royalHeaderBrush(glassStyle))
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            DashboardHeader(
                speedSample = speedSample,
                appLanguage = appLanguage,
                onOpenSettings = onOpenSettings,
                isSettingsActive = isSettingsActive,
                isForecastActive = isForecastActive,
                onOpenForecast = onOpenForecast,
                title = title,
                onUsageTipClick = onUsageTipClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimensions.contentMaxWidth)
                    .padding(horizontal = dimensions.screenPaddingHorizontal, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun DashboardHeader(
    speedSample: LiveSpeedSample,
    appLanguage: AppLanguage,
    onOpenSettings: () -> Unit = {},
    isSettingsActive: Boolean = false,
    isForecastActive: Boolean = false,
    onOpenForecast: () -> Unit = {},
    title: String = "HyperNet",
    onUsageTipClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensions.headerIconBoxSize.coerceAtLeast(48.dp)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_brand_logo),
                contentDescription = "HyperNet",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Crossfade(targetState = title, label = "top_bar_title_crossfade") { displayTitle ->
                Text(
                    text = displayTitle,
                    color = Color.White,
                    fontSize = dimensions.textTitleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AnimatedContent(
                targetState = onUsageTipClick != null,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.88f, animationSpec = tween(180))) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.88f, animationSpec = tween(140)))
                },
                contentAlignment = Alignment.CenterEnd,
                label = "top_bar_status_slot_transition"
            ) { showLightbulb ->
                if (showLightbulb && onUsageTipClick != null) {
                    DynamicGlowingLightbulbButton(
                        onClick = {
                            haptics.performConfirm()
                            onUsageTipClick()
                        }
                    )
                } else {
                    ConnectionStatusPill(speedSample = speedSample, appLanguage = appLanguage)
                }
            }

            TopBarSmartForecastButton(
                isSelected = isForecastActive,
                appLanguage = appLanguage,
                onClick = {
                    haptics.performSegmentSwitch()
                    onOpenForecast()
                }
            )

            LiquidGlassHamburgerMenuButton(
                onClick = {
                    haptics.performSegmentSwitch()
                    onOpenSettings()
                },
                isSelected = isSettingsActive,
                contentDescription = AppStrings.openSettingsMenu(appLanguage)
            )
        }
    }
}

@Composable
fun DynamicGlowingLightbulbButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RoyalHeaderCircleButton(
        onClick = onClick,
        icon = Icons.Default.Lightbulb,
        contentDescription = "Usage Tip",
        tint = Color(0xFFD97706),
        modifier = modifier,
        testTagName = "analytics_tip_lightbulb"
    )
}

@Composable
fun AnalyticsTipPopupDialog(
    appLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val warmGold = Color(0xFFD97706)
    val scaleAnim = remember { Animatable(0.90f) }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 380.dp)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                }
        ) {
            GlassContainer(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                borderColor = warmGold.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IosLiquidGlassIconBadge(
                        icon = Icons.Default.Lightbulb,
                        contentDescription = null,
                        size = 54.dp,
                        iconSize = 26.dp,
                        tintColor = warmGold,
                        shape = CircleShape
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TelecomBadgePill(
                        text = if (appLanguage == AppLanguage.ARABIC) "تخصيص ذكي للتطبيقات" else "SMART APP CONTROLS",
                        containerColor = warmGold.copy(alpha = 0.14f),
                        contentColor = warmGold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (appLanguage == AppLanguage.ARABIC) {
                            "اضغط مطولاً على أي تطبيق لتخصيص الحد اليومي وإشعاراته"
                        } else {
                            "Long-press any app to customize its daily data limit & alerts"
                        },
                        color = glassStyle.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    IosLiquidGlassButton(
                        onClick = onDismiss,
                        containerColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_tip_dismiss_button")
                    ) {
                        Text(
                            text = if (appLanguage == AppLanguage.ARABIC) "حسناً، فهمت" else "Got it",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiquidGlassHamburgerMenuButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    contentDescription: String = "Open Settings"
) {
    RoyalHeaderCircleButton(
        onClick = onClick,
        icon = Icons.Default.Menu,
        contentDescription = contentDescription,
        isActive = isSelected,
        tint = RoyalBlueActive,
        modifier = modifier,
        testTagName = "top_bar_settings_menu_button"
    )
}

@Composable
fun TopBarSmartForecastButton(
    isSelected: Boolean,
    appLanguage: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RoyalHeaderCircleButton(
        onClick = onClick,
        icon = Icons.Default.AutoAwesome,
        contentDescription = AppStrings.navForecast(appLanguage),
        isActive = isSelected,
        tint = RoyalBlueActive,
        modifier = modifier,
        testTagName = "top_bar_smart_forecast_button"
    )
}

@Composable
fun ConnectionStatusPill(
    speedSample: LiveSpeedSample,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val (icon, tint, label) = when (speedSample.connectionType) {
        NetworkType.WIFI -> Triple(Icons.Default.Wifi, CyanTelecom, AppStrings.wifiActive(appLanguage))
        NetworkType.CELLULAR_5G -> Triple(Icons.Default.SignalCellularAlt, Color(0xFF10B981), AppStrings.cellular5g(appLanguage))
        NetworkType.CELLULAR_4G, NetworkType.CELLULAR_3G, NetworkType.CELLULAR_GENERIC ->
            Triple(Icons.Default.SignalCellularAlt, RoyalBlueActive, AppStrings.cellularGeneric(appLanguage))
        NetworkType.ETHERNET -> Triple(Icons.Default.Wifi, Color(0xFF10B981), AppStrings.ethernet(appLanguage))
        NetworkType.OFFLINE -> Triple(Icons.Default.WifiOff, glassStyle.statusDanger, AppStrings.disconnected(appLanguage))
    }

    val isOnline = speedSample.connectionType != NetworkType.OFFLINE
    val pulseAlpha by rememberInfiniteTransition(label = "conn_dot_pulse").animateFloat(
        initialValue = 0.50f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "conn_dot_alpha"
    )

    val pillBg = if (glassStyle.isDark) glassStyle.surfaceColor else Color.White

    Box(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(pillBg)
            .border(1.dp, telecomHairlineBorder(glassStyle), CircleShape)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = if (isOnline) pulseAlpha else 0.75f))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = glassStyle.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LiveSpeedCard(
    speedSample: LiveSpeedSample,
    speedHistory: List<Float>,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.liveSpeedTitle(appLanguage),
                    color = glassStyle.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                TelecomBadgePill(
                    text = "${speedSample.pingMs} ${AppStrings.ms(appLanguage)}",
                    containerColor = if (glassStyle.isDark) glassStyle.accentPrimary.copy(alpha = 0.16f) else RoyalBlueLightPill,
                    contentColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpeedMetricItem(
                    title = AppStrings.download(appLanguage),
                    speedFormatted = speedSample.downloadFormatted,
                    peakSpeed = "${AppStrings.peak(appLanguage)}: ${FormatUtils.formatSpeed(speedSample.peakDownloadBps)}",
                    icon = Icons.Default.ArrowDownward,
                    color = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                    modifier = Modifier.weight(1f)
                )

                SpeedMetricItem(
                    title = AppStrings.upload(appLanguage),
                    speedFormatted = speedSample.uploadFormatted,
                    peakSpeed = "${AppStrings.peak(appLanguage)}: ${FormatUtils.formatSpeed(speedSample.peakUploadBps)}",
                    icon = Icons.Default.ArrowUpward,
                    color = CyanTelecom,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SpeedSparkline(
                dataPoints = speedHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )
        }
    }
}

@Composable
fun SpeedMetricItem(
    title: String,
    speedFormatted: String,
    peakSpeed: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IosLiquidGlassIconBadge(
                icon = icon,
                contentDescription = title,
                size = 26.dp,
                iconSize = 14.dp,
                tintColor = color,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = glassStyle.textSecondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = speedFormatted,
            color = glassStyle.textPrimary,
            fontSize = 18.sp,
            fontFamily = HyperMonoFontFamily,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = peakSpeed,
            color = glassStyle.textTertiary,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SpeedSparkline(
    dataPoints: List<Float>,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val primaryLine = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive

    Canvas(modifier = modifier) {
        if (dataPoints.isEmpty()) return@Canvas

        val maxVal = (dataPoints.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val stepX = size.width / (dataPoints.size - 1).coerceAtLeast(1)

        val path = Path()
        val fillPath = Path()

        dataPoints.forEachIndexed { index, value ->
            val x = index * stepX
            val normalized = (value / maxVal).coerceIn(0f, 1f)
            val y = size.height - (normalized * (size.height * 0.78f)) - (size.height * 0.10f)

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }

        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    primaryLine.copy(alpha = 0.16f),
                    Color.Transparent
                )
            )
        )

        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(CyanTelecom, primaryLine)
            ),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        val lastIdx = dataPoints.size - 1
        val lastX = lastIdx * stepX
        val lastNorm = (dataPoints[lastIdx] / maxVal).coerceIn(0f, 1f)
        val lastY = size.height - (lastNorm * (size.height * 0.78f)) - (size.height * 0.10f)
        drawCircle(
            color = primaryLine,
            radius = 4.dp.toPx(),
            center = Offset(lastX, lastY)
        )
    }
}

/**
 * Crisp Segmented Ring Quota Gauge inspired literally by the Telecom Fintech Manage screen:
 * - Soft ice-blue ring track (#DBEAFE / #E2E8F0)
 * - Segmented thick Cobalt Royal Blue (#0A3FC4) + Secondary Sky/Cyan sweep (#3B82F6 / status hue)
 * - Crisp thin radial pointer tick intersecting cleanly at the active sweep angle
 * - Bold tabular used GB / total GB centered cleanly inside the ring (zero biological pulsing hearts)
 * - Clean #F8FAFC KPI cards & pill Edit Cap button
 */
@Composable
fun CircularQuotaProgressGauge(
    usedBytes: Long,
    limitBytes: Long,
    percentage: Float,
    status: QuotaStatus,
    daysRemaining: Int,
    appLanguage: AppLanguage,
    onConfigureClick: () -> Unit,
    isInternetConnected: Boolean = true,
    dailyBurnRateFormatted: String? = null,
    forecastDaysRemaining: Int? = null,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    val statusColor = when (status) {
        QuotaStatus.SAFE -> if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueDeep
        QuotaStatus.WARNING -> glassStyle.statusWarning
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> glassStyle.statusDanger
    }

    val secondarySegmentColor = when (status) {
        QuotaStatus.SAFE -> Color(0xFF60A5FA)
        QuotaStatus.WARNING -> Color(0xFFFCD34D)
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> Color(0xFFFCA5A5)
    }

    val trackColor = if (glassStyle.isDark) glassStyle.progressTrackBg else Color(0xFFE2E8F0)

    val animatedSweep by animateFloatAsState(
        targetValue = (percentage / 100f).coerceIn(0.01f, 1f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "segmented_ring_sweep"
    )

    val remainingBytes = (limitBytes - usedBytes).coerceAtLeast(0L)

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row: Title + Edit Cap Capsule
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = AppStrings.monthlyPlanTitle(appLanguage),
                        color = glassStyle.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (status != QuotaStatus.SAFE) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Warning",
                            tint = statusColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .tactileSpringPress(pressedScale = 0.94f, onClick = onConfigureClick)
                        .clip(CircleShape)
                        .background(if (glassStyle.isDark) glassStyle.accentPrimary.copy(alpha = 0.16f) else RoyalBlueLightPill)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = AppStrings.editCap(appLanguage),
                            tint = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AppStrings.editCap(appLanguage),
                            color = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Segmented Ring Gauge matching Screenshot 1
            Box(
                modifier = Modifier.size(dimensions.circularGaugeSize + 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 22.dp.toPx()
                    val inset = strokeWidth * 0.95f
                    val arcSize = size.width - inset * 2f
                    val topLeft = Offset(inset, inset)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val arcR = arcSize / 2f

                    // Full ring track (#E2E8F0 light / track dark)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )

                    val totalSweep = (360f * animatedSweep).coerceIn(4f, 360f)

                    // Secondary highlight tail segment (up to 35% of remaining or upper arc) matching Screenshot 1
                    val primarySweep = (totalSweep * 0.78f).coerceAtLeast(2f)
                    val highlightSweep = (totalSweep - primarySweep).coerceAtLeast(0f)

                    if (highlightSweep > 0.5f) {
                        drawArc(
                            color = secondarySegmentColor,
                            startAngle = -90f + primarySweep,
                            sweepAngle = highlightSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(arcSize, arcSize),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }

                    // Primary deep Cobalt sweep segment
                    drawArc(
                        color = statusColor,
                        startAngle = -90f,
                        sweepAngle = primarySweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )

                    // Crisp dark radial pointer tick intersecting cleanly at the end of the active sweep
                    val pointerAngleRad = (-90.0 + totalSweep) * PI / 180.0
                    val innerR = arcR - strokeWidth * 0.58f
                    val outerR = arcR + strokeWidth * 0.72f
                    val pStart = Offset(
                        cx + cos(pointerAngleRad).toFloat() * innerR,
                        cy + sin(pointerAngleRad).toFloat() * innerR
                    )
                    val pEnd = Offset(
                        cx + cos(pointerAngleRad).toFloat() * outerR,
                        cy + sin(pointerAngleRad).toFloat() * outerR
                    )
                    drawLine(
                        color = if (glassStyle.isDark) Color.White else Color(0xFF0F172A),
                        start = pStart,
                        end = pEnd,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Centered crisp metrics
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = FormatUtils.formatBytes(usedBytes),
                        color = glassStyle.textPrimary,
                        fontSize = 24.sp,
                        fontFamily = HyperMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "/ ${FormatUtils.formatBytes(limitBytes)}",
                        color = glassStyle.textSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = if (glassStyle.isDark) 0.18f else 0.10f))
                            .padding(horizontal = 9.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "%.1f%%".format(percentage),
                            color = statusColor,
                            fontSize = 11.5.sp,
                            fontFamily = HyperMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Crisp KPI Wells: Used | Remaining | Cycle Days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GaugeKpiMiniPill(
                    label = AppStrings.used(appLanguage),
                    value = FormatUtils.formatBytes(usedBytes),
                    tint = statusColor,
                    modifier = Modifier.weight(1f)
                )
                GaugeKpiMiniPill(
                    label = AppStrings.remaining(appLanguage),
                    value = FormatUtils.formatBytes(remainingBytes),
                    tint = CyanTelecom,
                    modifier = Modifier.weight(1f)
                )
                GaugeKpiMiniPill(
                    label = if (isArabic) "الدورة" else "Cycle",
                    value = if (isArabic) "$daysRemaining يوم" else "${daysRemaining}d left",
                    tint = RoyalBlueActive,
                    modifier = Modifier.weight(0.9f)
                )
            }

            if (!dailyBurnRateFormatted.isNullOrBlank() && forecastDaysRemaining != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(telecomWellBackground(glassStyle))
                        .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "معدل الاستهلاك: $dailyBurnRateFormatted" else "Pace: $dailyBurnRateFormatted",
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isArabic) "يكفي: $forecastDaysRemaining يوم" else "Runway: ${forecastDaysRemaining}d",
                        fontFamily = HyperMonoFontFamily,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (status != QuotaStatus.SAFE) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.10f))
                        .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val alertText = when (status) {
                        QuotaStatus.WARNING -> AppStrings.alert80Warning(appLanguage)
                        QuotaStatus.CRITICAL -> AppStrings.alert95Critical(appLanguage)
                        QuotaStatus.EXCEEDED -> AppStrings.quotaExceeded(appLanguage)
                        else -> ""
                    }
                    Text(
                        text = alertText,
                        color = statusColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GaugeKpiMiniPill(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = glassStyle.textTertiary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            color = glassStyle.textPrimary,
            fontSize = 12.5.sp,
            fontFamily = HyperMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun QuotaProgressGauge(
    usedBytes: Long,
    limitBytes: Long,
    percentage: Float,
    status: QuotaStatus,
    daysRemaining: Int,
    onConfigureClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CircularQuotaProgressGauge(
        usedBytes = usedBytes,
        limitBytes = limitBytes,
        percentage = percentage,
        status = status,
        daysRemaining = daysRemaining,
        appLanguage = AppLanguage.ARABIC,
        onConfigureClick = onConfigureClick,
        modifier = modifier
    )
}

@Composable
fun UsagePermissionCard(
    onRequestPermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    appLanguage: AppLanguage = AppLanguage.ARABIC,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    var showRestrictedDialog by remember { mutableStateOf(false) }

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        borderColor = glassStyle.statusWarning.copy(alpha = 0.55f)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IosLiquidGlassIconBadge(
                    icon = Icons.Default.Security,
                    contentDescription = AppStrings.usageAccess(appLanguage),
                    size = 38.dp,
                    iconSize = 20.dp,
                    tintColor = glassStyle.statusWarning,
                    shape = CircleShape
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = AppStrings.permCardTitle(appLanguage),
                    color = glassStyle.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = AppStrings.privacySafe(appLanguage),
                    tint = glassStyle.statusSafe,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppStrings.privacySafe(appLanguage),
                    color = glassStyle.statusSafe,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = AppStrings.permCardDesc(appLanguage),
                color = glassStyle.textSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IosLiquidGlassButton(
                    onClick = onRequestPermission,
                    containerColor = glassStyle.statusWarning,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("grant_usage_permission_button")
                ) {
                    Text(
                        text = AppStrings.grantPerm(appLanguage),
                        color = contrastOnColor(glassStyle.statusWarning),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                IosLiquidGlassButton(
                    onClick = { showRestrictedDialog = true },
                    containerColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                    isFilledAccent = false,
                    shape = CircleShape,
                    modifier = Modifier.testTag("restricted_settings_help_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Help",
                        tint = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = AppStrings.restrictedSettingsHelp(appLanguage),
                        color = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showRestrictedDialog) {
        RestrictedSettingsGuideDialog(
            onDismiss = { showRestrictedDialog = false },
            onOpenAppInfo = onOpenAppInfo,
            onOpenUsageSettings = onRequestPermission,
            appLanguage = appLanguage
        )
    }
}

@Composable
fun RestrictedSettingsGuideDialog(
    onDismiss: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenUsageSettings: () -> Unit,
    appLanguage: AppLanguage = AppLanguage.ARABIC
) {
    val glassStyle = LocalLiquidGlass.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 420.dp)
        ) {
            GlassContainer(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IosLiquidGlassIconBadge(
                                icon = Icons.Default.LockOpen,
                                contentDescription = null,
                                size = 36.dp,
                                iconSize = 18.dp,
                                tintColor = glassStyle.statusWarning,
                                shape = CircleShape
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = AppStrings.restrictedDialogTitle(appLanguage),
                                color = glassStyle.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IosLiquidGlassIconButton(
                            onClick = onDismiss,
                            icon = Icons.Default.Close,
                            contentDescription = "Close",
                            visualSize = 34.dp,
                            iconSize = 16.dp,
                            tintColor = glassStyle.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = AppStrings.restrictedDialogDesc(appLanguage),
                        color = glassStyle.textSecondary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    GuideStepItem(
                        stepNumber = "1",
                        title = AppStrings.step1Title(appLanguage),
                        description = AppStrings.step1Desc(appLanguage)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GuideStepItem(
                        stepNumber = "2",
                        title = AppStrings.step2Title(appLanguage),
                        description = AppStrings.step2Desc(appLanguage)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GuideStepItem(
                        stepNumber = "3",
                        title = AppStrings.step3Title(appLanguage),
                        description = AppStrings.step3Desc(appLanguage)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IosLiquidGlassButton(
                            onClick = {
                                onOpenAppInfo()
                                onDismiss()
                            },
                            containerColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = AppStrings.btnAppInfo(appLanguage),
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IosLiquidGlassButton(
                            onClick = {
                                onOpenUsageSettings()
                                onDismiss()
                            },
                            containerColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                            isFilledAccent = false,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = AppStrings.btnUsagePerm(appLanguage),
                                color = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GuideStepItem(
    stepNumber: String,
    title: String,
    description: String
) {
    val glassStyle = LocalLiquidGlass.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(14.dp))
            .padding(11.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = glassStyle.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                color = glassStyle.textTertiary,
                fontSize = 11.sp,
                lineHeight = 15.5.sp
            )
        }
    }
}
