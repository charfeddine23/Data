package com.example.ui.components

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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalLuxuryTheme

@Composable
fun UsagePermissionCard(
    appLanguage: AppLanguage,
    onRequestPermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val haptics = rememberAppHaptics()
    var showGuide by remember { mutableStateOf(false) }

    if (showGuide) {
        RestrictedSettingsGuideDialog(
            appLanguage = appLanguage,
            onDismiss = { showGuide = false },
            onOpenAppInfo = {
                showGuide = false
                onOpenAppInfo()
            },
            onOpenUsageAccess = {
                showGuide = false
                onRequestPermission()
            }
        )
    }

    LuxuryCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LuxuryIconBadge(
                icon = Icons.Default.Security,
                contentDescription = null,
                tintColor = theme.statusWarning,
                size = 42.dp,
                iconSize = 20.dp,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.permCardTitle(appLanguage),
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = AppStrings.privacySafe(appLanguage),
                    color = theme.statusSafe,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = AppStrings.permCardDesc(appLanguage),
            color = theme.textSecondary,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LuxuryPillCtaButton(
                text = AppStrings.grantPerm(appLanguage),
                onClick = {
                    haptics.performConfirm()
                    onRequestPermission()
                },
                leadingIcon = Icons.Default.Lock,
                modifier = Modifier.weight(1f),
                testTagName = "grant_usage_access_button"
            )

            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(theme.wellBackground)
                    .border(1.dp, theme.borderColor, CircleShape)
                    .tactileSpringPress {
                        haptics.performSegmentSwitch()
                        showGuide = true
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.restrictedSettingsHelp(appLanguage),
                        color = theme.accentPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun RestrictedSettingsGuideDialog(
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenUsageAccess: () -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val haptics = rememberAppHaptics()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 420.dp),
            cornerRadius = 26.dp,
            elevation = 14.dp,
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.restrictedDialogTitle(appLanguage),
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                LuxuryCircleButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    size = 36.dp,
                    iconSize = 16.dp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = AppStrings.restrictedDialogDesc(appLanguage),
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            GuideStepItem(
                stepNumber = "1",
                icon = Icons.Default.Settings,
                title = AppStrings.step1Title(appLanguage),
                description = AppStrings.step1Desc(appLanguage)
            )
            Spacer(modifier = Modifier.height(10.dp))
            GuideStepItem(
                stepNumber = "2",
                icon = Icons.Default.MoreVert,
                title = AppStrings.step2Title(appLanguage),
                description = AppStrings.step2Desc(appLanguage)
            )
            Spacer(modifier = Modifier.height(10.dp))
            GuideStepItem(
                stepNumber = "3",
                icon = Icons.Default.Security,
                title = AppStrings.step3Title(appLanguage),
                description = AppStrings.step3Desc(appLanguage)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(theme.wellBackground)
                        .border(1.dp, theme.borderColor, CircleShape)
                        .tactileSpringPress {
                            haptics.performSegmentSwitch()
                            onOpenAppInfo()
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.btnAppInfo(appLanguage),
                        color = theme.textPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                LuxuryPillCtaButton(
                    text = AppStrings.btnUsagePerm(appLanguage),
                    onClick = {
                        haptics.performConfirm()
                        onOpenUsageAccess()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GuideStepItem(
    stepNumber: String,
    icon: ImageVector,
    title: String,
    description: String
) {
    val theme = LocalLuxuryTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.wellBackground)
            .border(1.dp, theme.borderColor, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(theme.accentPrimary, theme.accentBright))
                ),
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
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = theme.accentPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun AnalyticsTipPopupDialog(
    appLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    Dialog(onDismissRequest = onDismiss) {
        LuxuryCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            elevation = 12.dp,
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LuxuryIconBadge(
                    icon = Icons.Default.Info,
                    contentDescription = null,
                    tintColor = theme.accentPrimary,
                    size = 38.dp,
                    iconSize = 19.dp,
                    shape = CircleShape
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isArabic) "تخصيص حدود التطبيقات" else "Per-App Quota Limits",
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isArabic)
                    "اضغط على أي تطبيق في القائمة لفحص تفاصيل استهلاك الجوال والواي فاي، أو لتعيين حد يومي مخصص وتنبيه ذكي."
                else
                    "Tap any app in the table to inspect its Mobile vs Wi-Fi breakdown or configure a custom daily limit and alert.",
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            LuxuryPillCtaButton(
                text = if (isArabic) "فهمت" else "Got it",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
