package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
internal fun RankLeaderboardCard(
    rankedApps: List<AppUsageItem>,
    isRefreshing: Boolean,
    appLanguage: AppLanguage,
    onInspectApp: (AppUsageItem) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
        LuxuryCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.rankRemaining(appLanguage),
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = AppStrings.rankTotalCombined(appLanguage),
                    color = theme.textSecondary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LuxuryHairlineDivider()

            if (isRefreshing && rankedApps.isEmpty()) {
                LuxuryShimmerAppListPlaceholder(
                    rowCount = 5,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else if (rankedApps.isEmpty()) {
                LuxuryEmptyState(
                    icon = Icons.Default.EmojiEvents,
                    title = AppStrings.noAppTraffic(appLanguage),
                    subtitle = if (isArabic) "اسحب للأسفل لعرض سجل التطبيقات الأكثر استهلاكاً" else "Pull down to load all-time app records"
                )
            } else {
                val listItems = rankedApps.drop(3).take(35)
                val startRank = 4
                val leaderMaxBytes = rankedApps.firstOrNull()?.totalBytes?.coerceAtLeast(1L) ?: 1L

                listItems.forEachIndexed { idx, app ->
                    val rankNumber = startRank + idx
                    val share = (app.totalBytes.toFloat() / leaderMaxBytes.toFloat()).coerceIn(0.04f, 1f)
                    val mobileRatio = (app.mobileBytes.toFloat() / app.totalBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .tactileSpringPress {
                                haptics.performSegmentSwitch()
                                onInspectApp(app)
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#$rankNumber",
                            color = theme.accentPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(34.dp)
                        )
                        CachedAppIcon(
                            packageName = app.packageName,
                            appName = app.appName,
                            drawable = app.icon,
                            fallbackAccent = theme.accentPrimary,
                            size = 30.dp,
                            cornerRadius = 9.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.appName,
                                color = theme.textPrimary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${FormatUtils.formatBytes(app.mobileBytes)} · ${FormatUtils.formatBytes(app.wifiBytes)}",
                                color = theme.textSecondary,
                                fontFamily = HyperMonoFontFamily,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            DualSplitProgressTrack(
                                totalFraction = share,
                                primaryShareOfTotal = mobileRatio,
                                primaryColor = theme.accentPrimary,
                                secondaryColor = theme.chartSecondary,
                                height = 3.5.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = FormatUtils.formatBytes(app.totalBytes),
                            color = theme.textPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (idx < listItems.lastIndex) {
                        LuxuryHairlineDivider()
                    }
                }
            }
        }
    }
}
