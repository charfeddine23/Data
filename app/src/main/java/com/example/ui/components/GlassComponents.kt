package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.FormatUtils
import com.example.model.QuotaStatus
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.contrastOnColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Theme-Adaptive Card Container supporting all 67 themes, Neumorphism,
 * and Apple iOS 26 Liquid Glass translucent layers + specular rim edges.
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
    val effectiveBg = backgroundColor ?: telecomCardBackground(glassStyle)

    val interactiveModifier = if (onClick != null) {
        modifier.tactileSpringPress(pressedScale = 0.98f, onClick = onClick)
    } else {
        modifier
    }

    val depthMod = if (glassStyle.isNeumorphic) {
        Modifier.neumorphicDepth(
            shape = shape,
            lightColor = glassStyle.neumorphicHighlight,
            darkColor = glassStyle.neumorphicShadow,
            offsetDp = 5.dp,
            surfaceColor = effectiveBg,
            blurDp = 10.dp
        )
    } else {
        val spotGlow = glowColor?.copy(alpha = 0.22f)
            ?: if (enableBreathingGlow) glassStyle.accentPrimary.copy(alpha = 0.20f)
            else Color(0x140F172A)
        Modifier.shadow(
            elevation = if (glassStyle.iosLiquidGlassEnabled) 4.dp else 3.dp,
            shape = shape,
            spotColor = spotGlow,
            ambientColor = Color(0x0A0F172A)
        )
    }

    val borderMod = if (borderColor != null) {
        Modifier.border(width = 1.dp, color = borderColor, shape = shape)
    } else if (glassStyle.iosLiquidGlassEnabled) {
        Modifier.border(width = 1.dp, brush = glassStyle.rimLightBrush, shape = shape)
    } else {
        Modifier.border(width = 1.dp, color = telecomHairlineBorder(glassStyle), shape = shape)
    }

    Box(
        modifier = interactiveModifier
            .then(depthMod)
            .clip(shape)
            .background(effectiveBg, shape)
            .then(borderMod)
            .padding(contentPadding)
    ) {
        content()
    }
}

@Composable
fun AnalyticsTipPopupDialog(
    appLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val warmGold = glassStyle.statusWarning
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
                            "اضغط على أي تطبيق لتخصيص الحد اليومي وإشعاراته"
                        } else {
                            "Tap any app to customize its daily data limit & alerts"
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
                        containerColor = glassStyle.accentPrimary,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_tip_dismiss_button")
                    ) {
                        Text(
                            text = if (appLanguage == AppLanguage.ARABIC) "حسناً، فهمت" else "Got it",
                            color = contrastOnColor(glassStyle.accentPrimary),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Theme-Adaptive Segmented Ring Quota Gauge with luminous radial tip halo & smooth spring sweep.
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
        QuotaStatus.SAFE -> glassStyle.accentPrimary
        QuotaStatus.WARNING -> glassStyle.statusWarning
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> glassStyle.statusDanger
    }

    val secondarySegmentColor = when (status) {
        QuotaStatus.SAFE -> glassStyle.accentSecondary
        QuotaStatus.WARNING -> lerp(glassStyle.statusWarning, Color.White, 0.35f)
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> lerp(glassStyle.statusDanger, Color.White, 0.35f)
    }

    val trackColor = glassStyle.progressTrackBg

    val animatedSweep by animateFloatAsState(
        targetValue = (percentage / 100f).coerceIn(0f, 1f),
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
                        .background(telecomSoftPillBackground(glassStyle))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = AppStrings.editCap(appLanguage),
                            tint = glassStyle.accentPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AppStrings.editCap(appLanguage),
                            color = glassStyle.accentPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Segmented Ring Gauge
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

                    // Full ring track
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )

                    if (animatedSweep > 0.004f) {
                        val totalSweep = (360f * animatedSweep).coerceIn(3f, 360f)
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

                        drawArc(
                            color = statusColor,
                            startAngle = -90f,
                            sweepAngle = primarySweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(arcSize, arcSize),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )

                        // Soft radial glow halo + crisp radial pointer tick at sweep tip
                        val pointerAngleRad = (-90.0 + totalSweep) * PI / 180.0
                        val tipCenter = Offset(
                            cx + cos(pointerAngleRad).toFloat() * arcR,
                            cy + sin(pointerAngleRad).toFloat() * arcR
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(statusColor.copy(alpha = 0.28f), Color.Transparent),
                                center = tipCenter,
                                radius = strokeWidth * 1.05f
                            ),
                            center = tipCenter,
                            radius = strokeWidth * 1.05f
                        )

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
                            color = glassStyle.textPrimary,
                            start = pStart,
                            end = pEnd,
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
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
                            .background(statusColor.copy(alpha = if (glassStyle.isDark) 0.18f else 0.12f))
                            .padding(horizontal = 9.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = FormatUtils.formatPercent(percentage, 1),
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
                    modifier = Modifier.weight(1f)
                )
                GaugeKpiMiniPill(
                    label = AppStrings.remaining(appLanguage),
                    value = FormatUtils.formatBytes(remainingBytes),
                    modifier = Modifier.weight(1f)
                )
                GaugeKpiMiniPill(
                    label = if (isArabic) "الدورة" else "Cycle",
                    value = if (isArabic) "$daysRemaining يوم" else "${daysRemaining}d left",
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
                    containerColor = glassStyle.accentPrimary,
                    isFilledAccent = false,
                    shape = CircleShape,
                    modifier = Modifier.testTag("restricted_settings_help_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Help",
                        tint = glassStyle.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = AppStrings.restrictedSettingsHelp(appLanguage),
                        color = glassStyle.accentPrimary,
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
                            containerColor = glassStyle.accentPrimary,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            val onAccent = contrastOnColor(glassStyle.accentPrimary)
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = onAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = AppStrings.btnAppInfo(appLanguage),
                                color = onAccent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IosLiquidGlassButton(
                            onClick = {
                                onOpenUsageSettings()
                                onDismiss()
                            },
                            containerColor = glassStyle.accentPrimary,
                            isFilledAccent = false,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = AppStrings.btnUsagePerm(appLanguage),
                                color = glassStyle.accentPrimary,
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
                .background(glassStyle.accentPrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = contrastOnColor(glassStyle.accentPrimary),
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
