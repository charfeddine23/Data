package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.DualSplitProgressTrack
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxuryObsidianHeroCard
import com.example.ui.components.tactileSpringPress
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import com.example.util.CachedAppIcon

@Composable
internal fun AllTimeUsageHeroCard(
    rankedApps: List<AppUsageItem>,
    appLanguage: AppLanguage
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val allTimeMobileBytes = remember(rankedApps) { rankedApps.sumOf { it.mobileBytes } }
    val allTimeWifiBytes = remember(rankedApps) { rankedApps.sumOf { it.wifiBytes } }
    val allTimeTotalBytes = remember(rankedApps) { rankedApps.sumOf { it.totalBytes } }
    val mobileShare = if (allTimeTotalBytes > 0L) {
        (allTimeMobileBytes.toFloat() / allTimeTotalBytes.toFloat()).coerceIn(0f, 1f)
    } else {
        0.5f
    }
    val recordGold = Color(0xFFF59E0B)

    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
        LuxuryObsidianHeroCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            accentGlow = recordGold,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.DataUsage,
                        contentDescription = null,
                        size = 30.dp,
                        iconSize = 16.dp,
                        tintColor = recordGold,
                        backgroundColor = recordGold.copy(alpha = 0.18f),
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isArabic) "مجموع الاستهلاك الكلي" else "Total All-Time Usage",
                        color = Color.White.copy(alpha = 0.82f),
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                LuxuryBadgePill(
                    text = AppStrings.rankAllTimeBadge(appLanguage),
                    containerColor = recordGold.copy(alpha = 0.18f),
                    contentColor = Color(0xFFFBBF24)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                AnimatedMetricValue(
                    text = FormatUtils.formatBytes(allTimeTotalBytes),
                    color = Color.White,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${rankedApps.size} " + (if (isArabic) "تطبيق" else "apps"),
                    color = Color.White.copy(alpha = 0.68f),
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            DualSplitProgressTrack(
                totalFraction = 1f,
                primaryShareOfTotal = mobileShare,
                primaryColor = theme.accentBright,
                secondaryColor = theme.chartSecondary,
                height = 4.5.dp,
                trackColor = Color.White.copy(alpha = 0.14f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(theme.accentBright)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = (if (isArabic) "جوال: " else "Mobile: ") +
                            FormatUtils.formatBytes(allTimeMobileBytes),
                        color = Color.White.copy(alpha = 0.80f),
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(theme.chartSecondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = (if (isArabic) "واي فاي: " else "Wi-Fi: ") +
                            FormatUtils.formatBytes(allTimeWifiBytes),
                        color = Color.White.copy(alpha = 0.80f),
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChampionsPodiumCard(
    top3: List<AppUsageItem>,
    appLanguage: AppLanguage,
    onInspectApp: (AppUsageItem) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
        LuxuryCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            accentGlow = Color(0xFFF59E0B),
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.rankPodiumTitle(appLanguage),
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                LuxuryBadgePill(text = if (isArabic) "أفضل 3" else "Top 3")
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val second = top3.getOrNull(1)
                val first = top3.getOrNull(0)
                val third = top3.getOrNull(2)

                if (second != null) {
                    PodiumColumn(
                        app = second,
                        rank = 2,
                        medalColor = Color(0xFF94A3B8),
                        isCrown = false,
                        onClick = { onInspectApp(second) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (first != null) {
                    PodiumColumn(
                        app = first,
                        rank = 1,
                        medalColor = Color(0xFFF59E0B),
                        isCrown = true,
                        onClick = { onInspectApp(first) },
                        modifier = Modifier.weight(1.1f)
                    )
                }
                if (third != null) {
                    PodiumColumn(
                        app = third,
                        rank = 3,
                        medalColor = Color(0xFFB45309),
                        isCrown = false,
                        onClick = { onInspectApp(third) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    app: AppUsageItem,
    rank: Int,
    medalColor: Color,
    isCrown: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val crownTransition = rememberInfiniteTransition(label = "podium_crown_breath")
    val crownGlowAlpha by crownTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crown_border_alpha"
    )
    val bgBrush = if (isCrown) {
        Brush.verticalGradient(
            colors = listOf(medalColor.copy(alpha = if (theme.isDark) 0.16f else 0.12f), theme.wellBackground)
        )
    } else {
        Brush.verticalGradient(listOf(theme.wellBackground, theme.wellBackground))
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(brush = bgBrush)
            .border(
                width = if (isCrown) 1.25.dp else 1.dp,
                color = if (isCrown) medalColor.copy(alpha = crownGlowAlpha) else theme.borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .tactileSpringPress(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (isCrown) 14.dp else 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isCrown) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "#1",
                tint = medalColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        Box(contentAlignment = Alignment.BottomEnd) {
            CachedAppIcon(
                packageName = app.packageName,
                appName = app.appName,
                drawable = app.icon,
                fallbackAccent = theme.accentPrimary,
                size = if (isCrown) 44.dp else 36.dp
            )
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(medalColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = app.appName,
            color = theme.textPrimary,
            fontFamily = HyperDisplayFontFamily,
            fontSize = if (isCrown) 13.sp else 12.sp,
            fontWeight = if (isCrown) FontWeight.Bold else FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = FormatUtils.formatBytes(app.totalBytes),
            color = theme.accentPrimary,
            fontFamily = HyperMonoFontFamily,
            fontSize = if (isCrown) 12.5.sp else 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}
