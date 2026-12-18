package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.ui.components.DualSplitProgressTrack
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxuryShimmerAppListPlaceholder
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import com.example.util.CachedAppIcon

@Composable
internal fun DashboardTopAppsCard(
    topApps: List<AppUsageItem>,
    isRefreshing: Boolean,
    appLanguage: AppLanguage,
    onViewAllClick: () -> Unit,
    onInspectApp: (AppUsageItem) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
        LuxuryCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isArabic) "أكثر التطبيقات استهلاكاً" else "Top Apps",
                        color = theme.textPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(theme.accentPrimary)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(theme.chartSecondary)
                    )
                }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(CircleShape)
                        .tactileSpringPress {
                            haptics.performSegmentSwitch()
                            onViewAllClick()
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("dashboard_view_all_apps"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.viewAll(appLanguage),
                        color = theme.accentPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val previewApps = remember(topApps) { topApps.take(4) }
            if (isRefreshing && previewApps.isEmpty()) {
                LuxuryShimmerAppListPlaceholder(
                    rowCount = 4,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else if (previewApps.isEmpty()) {
                LuxuryEmptyState(
                    icon = Icons.Default.DataUsage,
                    title = AppStrings.noAppTraffic(appLanguage),
                    subtitle = if (isArabic) "اسحب للأسفل لتحديث إحصائيات الاستهلاك" else "Pull down to refresh app traffic stats"
                )
            } else {
                val topMaxBytes = previewApps.first().totalBytes.coerceAtLeast(1L)
                previewApps.forEachIndexed { index, app ->
                    val shareFraction = (app.totalBytes.toFloat() / topMaxBytes.toFloat()).coerceIn(0.05f, 1f)
                    val mobileRatio = (app.mobileBytes.toFloat() / app.totalBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                    val isLeader = (index == 0)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                if (isLeader) {
                                    Modifier
                                        .background(theme.wellBackground.copy(alpha = 0.72f))
                                        .border(
                                            width = 0.75.dp,
                                            color = theme.accentPrimary.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                } else {
                                    Modifier
                                }
                            )
                            .tactileSpringPress {
                                haptics.performSegmentSwitch()
                                onInspectApp(app)
                            }
                            .padding(horizontal = if (isLeader) 10.dp else 4.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isLeader) theme.cardBackground else theme.wellBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            CachedAppIcon(
                                packageName = app.packageName,
                                appName = app.appName,
                                drawable = app.icon,
                                fallbackAccent = theme.accentPrimary,
                                size = 28.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = app.appName,
                                    color = theme.textPrimary,
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isLeader) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(theme.accentSoftPill)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "#1",
                                            color = theme.accentPrimary,
                                            fontFamily = HyperMonoFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${FormatUtils.formatBytes(app.mobileBytes)} · ${FormatUtils.formatBytes(app.wifiBytes)}",
                                color = theme.textSecondary,
                                fontFamily = HyperMonoFontFamily,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            DualSplitProgressTrack(
                                totalFraction = shareFraction,
                                primaryShareOfTotal = mobileRatio,
                                primaryColor = theme.accentPrimary,
                                secondaryColor = theme.chartSecondary,
                                height = 3.5.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = FormatUtils.formatBytes(app.totalBytes),
                            color = theme.textPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = app.appName,
                            tint = theme.textTertiary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    if (index < previewApps.lastIndex) {
                        LuxuryHairlineDivider()
                    }
                }
            }
        }
    }
}
