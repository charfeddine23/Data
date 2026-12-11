package com.example.ui.screens

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.PrivateDnsPreset
import com.example.ui.MainViewModel
import com.example.ui.components.IosLiquidGlassButton
import com.example.ui.components.IosLiquidGlassIconBadge
import com.example.ui.components.IosLiquidGlassSwitch
import com.example.ui.components.RoyalBlueHeroHeader
import com.example.ui.components.RoyalTopBarRow
import com.example.ui.components.TelecomBadgePill
import com.example.ui.components.TelecomCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.components.telecomCardBackground
import com.example.ui.components.telecomHairlineBorder
import com.example.ui.components.telecomWellBackground
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.CyanTelecom
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RoyalBlueActive
import com.example.ui.theme.RoyalBlueLightPill
import com.example.ui.theme.contrastOnColor

/**
 * Clean Royal Cobalt + Pure White Telecom DNS Control & Local VPN Shield screen.
 */
@Composable
fun DnsControlScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val privateDnsPreset by viewModel.privateDnsPreset.collectAsStateWithLifecycle()
    val privateDnsCustomHostname by viewModel.privateDnsCustomHostname.collectAsStateWithLifecycle()
    val dnsVpnActive by viewModel.dnsVpnActive.collectAsStateWithLifecycle()
    val dnsVpnHost by viewModel.dnsVpnHost.collectAsStateWithLifecycle()
    val dnsQueriesForwarded by viewModel.dnsQueriesForwarded.collectAsStateWithLifecycle()
    val dnsLatencies by viewModel.dnsLatencies.collectAsStateWithLifecycle()
    val isPingingDns by viewModel.isPingingDns.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshDnsLatencies()
    }

    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val haptics = rememberAppHaptics()

    var customDnsInput by remember(privateDnsCustomHostname) { mutableStateOf(privateDnsCustomHostname) }
    var showCopiedNotice by remember { mutableStateOf(false) }
    var copiedHostnameText by remember { mutableStateOf("") }

    val vpnConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startLocalDnsVpn()
        }
    }

    val toggleLocalDnsVpn: (Boolean) -> Unit = { enable ->
        if (enable) {
            val prepareIntent = VpnService.prepare(context)
            if (prepareIntent == null) {
                viewModel.startLocalDnsVpn()
            } else {
                vpnConsentLauncher.launch(prepareIntent)
            }
        } else {
            viewModel.stopLocalDnsVpn()
        }
    }

    val emeraldAdGuard = glassStyle.statusSafe
    val royalBlue = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive
    val cyanAccent = if (glassStyle.isDark) glassStyle.accentSecondary else CyanTelecom
    val quad9Violet = if (glassStyle.isDark) Color(0xFFC084FC) else Color(0xFF7C3AED)
    val openDnsAmber = glassStyle.statusWarning

    val presetAccent: (PrivateDnsPreset) -> Color = { preset ->
        when (preset) {
            PrivateDnsPreset.ADGUARD -> emeraldAdGuard
            PrivateDnsPreset.CLOUDFLARE -> cyanAccent
            PrivateDnsPreset.GOOGLE -> royalBlue
            PrivateDnsPreset.QUAD9 -> quad9Violet
            PrivateDnsPreset.OPENDNS -> openDnsAmber
            PrivateDnsPreset.CUSTOM -> royalBlue
            PrivateDnsPreset.OFF -> royalBlue
        }
    }

    val activeAccent by animateColorAsState(
        targetValue = when {
            dnsVpnActive -> presetAccent(privateDnsPreset)
            privateDnsPreset != PrivateDnsPreset.OFF -> presetAccent(privateDnsPreset)
            else -> royalBlue
        },
        animationSpec = tween(360),
        label = "dns_active_accent"
    )

    val resolvedDisplayHost = when {
        dnsVpnActive -> dnsVpnHost
        privateDnsPreset == PrivateDnsPreset.CUSTOM -> customDnsInput.ifBlank { "dns.adguard.com" }
        privateDnsPreset.hostname != null -> privateDnsPreset.hostname!!
        else -> if (appLanguage == AppLanguage.ARABIC) "افتراضي الشبكة" else "ISP Default"
    }

    val filterModeLabel = when (privateDnsPreset) {
        PrivateDnsPreset.ADGUARD -> AppStrings.dnsAdFilterMode(appLanguage)
        PrivateDnsPreset.CLOUDFLARE -> AppStrings.dnsFastPrivacyMode(appLanguage)
        PrivateDnsPreset.GOOGLE -> AppStrings.dnsGlobalSpeedMode(appLanguage)
        PrivateDnsPreset.QUAD9 -> AppStrings.dnsThreatGuardMode(appLanguage)
        PrivateDnsPreset.OPENDNS -> AppStrings.dnsOpenDnsMode(appLanguage)
        PrivateDnsPreset.CUSTOM -> AppStrings.dnsCustomMode(appLanguage)
        PrivateDnsPreset.OFF -> if (dnsVpnActive) AppStrings.dnsAdFilterMode(appLanguage) else AppStrings.dnsIspMode(appLanguage)
    }

    val telemetryStripSection: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.gridSpacing)
        ) {
            DnsTelemetryMetricCard(
                icon = Icons.Default.Security,
                title = if (appLanguage == AppLanguage.ARABIC) "الاستعلامات المؤمّنة" else "Queries Secured",
                value = dnsQueriesForwarded.toString(),
                subtitle = if (dnsVpnActive) {
                    if (appLanguage == AppLanguage.ARABIC) "تصفية فورية نشطة" else "Live tunnel active"
                } else {
                    if (appLanguage == AppLanguage.ARABIC) "إجمالي الجلسة" else "Session total"
                },
                accentColor = if (dnsVpnActive) emeraldAdGuard else royalBlue,
                isLive = dnsVpnActive,
                modifier = Modifier.weight(1f)
            )

            DnsTelemetryMetricCard(
                icon = Icons.Default.Bolt,
                title = AppStrings.dnsFilterEngineLabel(appLanguage),
                value = when (privateDnsPreset) {
                    PrivateDnsPreset.ADGUARD -> "AdGuard"
                    PrivateDnsPreset.CLOUDFLARE -> "1.1.1.1"
                    PrivateDnsPreset.GOOGLE -> "8.8.8.8"
                    PrivateDnsPreset.QUAD9 -> "Quad9"
                    PrivateDnsPreset.OPENDNS -> "OpenDNS"
                    PrivateDnsPreset.CUSTOM -> if (customDnsInput.isNotBlank()) customDnsInput else "Custom"
                    PrivateDnsPreset.OFF -> if (dnsVpnActive) "AdGuard" else "Auto"
                },
                subtitle = filterModeLabel,
                accentColor = activeAccent,
                isLive = (privateDnsPreset != PrivateDnsPreset.OFF || dnsVpnActive),
                modifier = Modifier.weight(1f)
            )
        }
    }

    val providersSection: @Composable () -> Unit = {
        val pingInfiniteTransition = rememberInfiniteTransition(label = "dns_ping_spin")
        val pingIconRotation by pingInfiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ping_rotation"
        )

        TelecomCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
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
                            icon = Icons.Default.Dns,
                            contentDescription = null,
                            size = 32.dp,
                            iconSize = 16.dp,
                            tintColor = activeAccent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.dnsProvidersSection(appLanguage),
                            color = glassStyle.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IosLiquidGlassButton(
                        onClick = {
                            haptics.performSegmentSwitch()
                            viewModel.refreshDnsLatencies()
                        },
                        enabled = !isPingingDns,
                        containerColor = if (glassStyle.isDark) glassStyle.statusWarning else RoyalBlueLightPill,
                        contentColor = if (glassStyle.isDark) glassStyle.statusWarning else royalBlue,
                        isFilledAccent = !glassStyle.isDark,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("dns_ping_refresh_button")
                    ) {
                        val pingTint = if (glassStyle.isDark) glassStyle.statusWarning else royalBlue
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = AppStrings.dnsPingLatencyBtn(appLanguage),
                            tint = pingTint,
                            modifier = Modifier
                                .size(13.dp)
                                .graphicsLayer {
                                    rotationZ = if (isPingingDns) pingIconRotation else 0f
                                }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppStrings.dnsPingLatencyBtn(appLanguage),
                            color = pingTint,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 5 Integrated DNS Server Cards: AdGuard, Cloudflare, Google, Quad9, Cisco OpenDNS
                val validLatencies = dnsLatencies.values.filterNotNull()
                val minLatencyMs = validLatencies.minOrNull()
                val fastestPreset = if (minLatencyMs != null) {
                    PrivateDnsPreset.integratedServers.firstOrNull { dnsLatencies[it] == minLatencyMs }
                } else null
                val latencyScaleMaxMs = (validLatencies.maxOrNull() ?: 120).coerceAtLeast(100)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrivateDnsPreset.integratedServers.forEach { preset ->
                        val isSelected = (privateDnsPreset == preset)
                        val cardAccent = presetAccent(preset)
                        val latencyMs = dnsLatencies[preset]
                        val providerIcon = when (preset) {
                            PrivateDnsPreset.ADGUARD -> Icons.Default.Shield
                            PrivateDnsPreset.CLOUDFLARE -> Icons.Default.Speed
                            PrivateDnsPreset.GOOGLE -> Icons.Default.Public
                            PrivateDnsPreset.QUAD9 -> Icons.Default.VerifiedUser
                            PrivateDnsPreset.OPENDNS -> Icons.Default.Cloud
                            else -> Icons.Default.Dns
                        }

                        DnsServerProviderCard(
                            name = preset.getDisplayName(appLanguage),
                            primaryIp = preset.primaryIp ?: "",
                            secondaryIp = preset.secondaryIp ?: "",
                            latencyMs = latencyMs,
                            isPinging = isPingingDns && !dnsLatencies.containsKey(preset),
                            isSelected = isSelected,
                            isRecommended = preset.isRecommended,
                            recommendedLabel = AppStrings.privateDnsAdGuardBadge(appLanguage),
                            isFastest = (preset == fastestPreset),
                            fastestBadgeLabel = AppStrings.dnsFastestBadge(appLanguage),
                            latencyScaleMaxMs = latencyScaleMaxMs,
                            accentColor = cardAccent,
                            icon = providerIcon,
                            onClick = {
                                haptics.performConfirm()
                                viewModel.setPrivateDnsPreset(preset)
                                preset.hostname?.let { host ->
                                    clipboardManager.setText(AnnotatedString(host))
                                    copiedHostnameText = host
                                    showCopiedNotice = true
                                }
                            },
                            modifier = Modifier.testTag("dns_provider_${preset.id.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Secondary Controls Row: System Default (Off) & Custom Hostname
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DnsPresetChip(
                        icon = Icons.Default.Dns,
                        title = AppStrings.privateDnsOff(appLanguage),
                        subtitle = if (appLanguage == AppLanguage.ARABIC) "تلقائي" else "ISP Auto",
                        isSelected = (privateDnsPreset == PrivateDnsPreset.OFF),
                        accentColor = royalBlue,
                        onClick = {
                            haptics.performSegmentSwitch()
                            viewModel.setPrivateDnsPreset(PrivateDnsPreset.OFF)
                            showCopiedNotice = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dns_provider_off")
                    )

                    DnsPresetChip(
                        icon = Icons.Default.Tune,
                        title = AppStrings.privateDnsCustom(appLanguage),
                        subtitle = customDnsInput.ifBlank { if (appLanguage == AppLanguage.ARABIC) "مخصص" else "Custom DoT" },
                        isSelected = (privateDnsPreset == PrivateDnsPreset.CUSTOM),
                        accentColor = cyanAccent,
                        onClick = {
                            haptics.performSegmentSwitch()
                            viewModel.setPrivateDnsPreset(PrivateDnsPreset.CUSTOM)
                            if (customDnsInput.isNotBlank()) {
                                clipboardManager.setText(AnnotatedString(customDnsInput))
                                copiedHostnameText = customDnsInput
                                showCopiedNotice = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dns_provider_custom")
                    )
                }

                // Expandable Custom Hostname Input with Clipboard Paste & 1-Tap DoT Presets
                AnimatedVisibility(
                    visible = (privateDnsPreset == PrivateDnsPreset.CUSTOM),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customDnsInput,
                                onValueChange = {
                                    customDnsInput = it
                                    viewModel.setPrivateDnsCustomHostname(it)
                                },
                                placeholder = {
                                    Text(
                                        text = AppStrings.privateDnsCustomPlaceholder(appLanguage),
                                        fontSize = 11.5.sp,
                                        color = glassStyle.textTertiary
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        viewModel.setPrivateDnsCustomHostname(customDnsInput)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontFamily = HyperMonoFontFamily,
                                    color = glassStyle.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = royalBlue,
                                    unfocusedBorderColor = telecomHairlineBorder(glassStyle),
                                    focusedContainerColor = telecomWellBackground(glassStyle),
                                    unfocusedContainerColor = telecomWellBackground(glassStyle)
                                ),
                                shape = RoundedCornerShape(14.dp)
                            )

                            // Clipboard Paste button
                            val wellShape = RoundedCornerShape(14.dp)
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(wellShape)
                                    .background(telecomWellBackground(glassStyle))
                                    .border(1.dp, telecomHairlineBorder(glassStyle), wellShape)
                                    .clickable {
                                        haptics.performSegmentSwitch()
                                        clipboardManager.getText()?.text?.trim()?.takeIf { it.isNotEmpty() }?.let { pasted ->
                                            customDnsInput = pasted
                                            viewModel.setPrivateDnsCustomHostname(pasted)
                                        }
                                    }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = AppStrings.pasteBtn(appLanguage),
                                    tint = royalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IosLiquidGlassButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    haptics.performConfirm()
                                    viewModel.setPrivateDnsCustomHostname(customDnsInput)
                                    if (customDnsInput.isNotBlank()) {
                                        clipboardManager.setText(AnnotatedString(customDnsInput))
                                        copiedHostnameText = customDnsInput
                                        showCopiedNotice = true
                                    }
                                },
                                containerColor = royalBlue,
                                contentColor = Color.White,
                                isFilledAccent = true,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = AppStrings.privateDnsApplyBtn(appLanguage),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick 1-Tap DoT Presets
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("dns.adguard-dns.com", "one.one.one.one", "dns.quad9.net").forEach { presetHost ->
                                val isPresetActive = customDnsInput.equals(presetHost, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isPresetActive && !glassStyle.isDark -> RoyalBlueLightPill
                                                isPresetActive -> royalBlue.copy(alpha = 0.24f)
                                                else -> telecomWellBackground(glassStyle)
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (isPresetActive) royalBlue else telecomHairlineBorder(glassStyle),
                                            CircleShape
                                        )
                                        .clickable {
                                            haptics.performSegmentSwitch()
                                            customDnsInput = presetHost
                                            viewModel.setPrivateDnsCustomHostname(presetHost)
                                        }
                                        .padding(horizontal = 11.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = presetHost,
                                        fontFamily = HyperMonoFontFamily,
                                        color = if (isPresetActive) royalBlue else glassStyle.textSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val systemDotSyncSection: @Composable () -> Unit = {
        val copyableHost = when (privateDnsPreset) {
            PrivateDnsPreset.CUSTOM -> customDnsInput.ifBlank { privateDnsCustomHostname }
            PrivateDnsPreset.OFF -> null
            else -> privateDnsPreset.hostname
        }

        TelecomCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IosLiquidGlassIconBadge(
                        icon = Icons.Default.Lock,
                        contentDescription = null,
                        size = 32.dp,
                        iconSize = 16.dp,
                        tintColor = activeAccent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.dnsSystemDotTitle(appLanguage),
                        color = glassStyle.textPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedVisibility(visible = showCopiedNotice && copiedHostnameText.isNotBlank()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = emeraldAdGuard,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.privateDnsCopiedNotice(copiedHostnameText, appLanguage),
                                color = emeraldAdGuard,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                Text(
                    text = AppStrings.privateDnsGuide(appLanguage),
                    color = glassStyle.textSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = AppStrings.dnsQuickTileHint(appLanguage),
                    color = glassStyle.textTertiary,
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                val settingsBtnBg = if (privateDnsPreset == PrivateDnsPreset.ADGUARD) emeraldAdGuard else royalBlue
                val settingsBtnFg = contrastOnColor(settingsBtnBg)
                IosLiquidGlassButton(
                    onClick = {
                        haptics.performConfirm()
                        if (!copyableHost.isNullOrBlank()) {
                            clipboardManager.setText(AnnotatedString(copyableHost))
                            copiedHostnameText = copyableHost
                            showCopiedNotice = true
                        }
                        openPrivateDnsSettings(context)
                    },
                    containerColor = settingsBtnBg,
                    contentColor = settingsBtnFg,
                    isFilledAccent = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dns_open_system_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = settingsBtnFg,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.privateDnsOpenSettingsBtn(appLanguage),
                        color = settingsBtnFg,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 0.dp,
            bottom = chromePadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing)
    ) {
        // Overlapping Royal Cobalt Blue Header + Elevated Pure-White Shield Hero Card
        item {
            RoyalBlueHeroHeader(
                overlapDp = 52.dp,
                headerContent = {
                    RoyalTopBarRow(
                        title = AppStrings.dnsScreenTitle(appLanguage),
                        subtitle = AppStrings.dnsScreenSubtitle(appLanguage),
                        appLanguage = appLanguage
                    )
                },
                heroCardContent = {
                    DnsShieldHeroCard(
                        isActive = dnsVpnActive,
                        activeHost = resolvedDisplayHost,
                        queriesSecured = dnsQueriesForwarded,
                        accentColor = activeAccent,
                        appLanguage = appLanguage,
                        onToggleVpn = { enable ->
                            haptics.performConfirm()
                            toggleLocalDnsVpn(enable)
                        }
                    )
                }
            )
        }

        if (dimensions.isTablet) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.screenPaddingHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.gridSpacing)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing)
                    ) {
                        telemetryStripSection()
                        systemDotSyncSection()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing)
                    ) {
                        providersSection()
                    }
                }
            }
        } else {
            item {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    telemetryStripSection()
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    providersSection()
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    systemDotSyncSection()
                }
            }
        }
    }
}

@Composable
private fun DnsShieldHeroCard(
    isActive: Boolean,
    activeHost: String,
    queriesSecured: Long,
    accentColor: Color,
    appLanguage: AppLanguage,
    onToggleVpn: (Boolean) -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val infiniteTransition = rememberInfiniteTransition(label = "dns_hero_orbital")

    val radarAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 4800 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dns_radar_rotation"
    )

    val orbScale by animateFloatAsState(
        targetValue = if (isActive) 1.03f else 0.98f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "dns_orb_scale"
    )

    TelecomCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        borderColor = if (isActive) accentColor.copy(alpha = 0.55f) else telecomHairlineBorder(glassStyle),
        elevation = 6.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isActive) accentColor.copy(alpha = 0.12f)
                            else telecomWellBackground(glassStyle)
                        )
                        .border(
                            1.dp,
                            if (isActive) accentColor.copy(alpha = 0.35f) else telecomHairlineBorder(glassStyle),
                            CircleShape
                        )
                        .padding(horizontal = 11.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isActive) accentColor else glassStyle.textTertiary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isActive) AppStrings.dnsShieldActiveBadge(appLanguage)
                        else AppStrings.dnsShieldStandbyBadge(appLanguage),
                        color = if (isActive) accentColor else glassStyle.textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.3.sp
                    )
                }

                IosLiquidGlassSwitch(
                    checked = isActive,
                    onCheckedChange = onToggleVpn,
                    accentColor = accentColor,
                    modifier = Modifier.testTag("dns_screen_vpn_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Clean Vector Shield Ring Medallion (zero ambient blur glow)
            Box(
                modifier = Modifier
                    .size(152.dp)
                    .tactileSpringPress(
                        pressedScale = 0.94f,
                        onClick = { onToggleVpn(!isActive) }
                    )
                    .testTag("dns_shield_orb_button"),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = glassStyle.progressTrackBg
                val wellBg = telecomWellBackground(glassStyle)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerRadius = size.minDimension * 0.45f
                    val midRadius = size.minDimension * 0.36f
                    val innerRadius = size.minDimension * 0.29f

                    drawCircle(
                        color = trackColor,
                        radius = outerRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    rotate(degrees = radarAngle, pivot = Offset(cx, cy)) {
                        drawArc(
                            color = accentColor.copy(alpha = if (isActive) 0.90f else 0.35f),
                            startAngle = 0f,
                            sweepAngle = 195f,
                            useCenter = false,
                            topLeft = Offset(cx - outerRadius, cy - outerRadius),
                            size = Size(outerRadius * 2f, outerRadius * 2f),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    rotate(degrees = -radarAngle * 1.3f, pivot = Offset(cx, cy)) {
                        drawArc(
                            color = CyanTelecom.copy(alpha = if (isActive) 0.65f else 0.22f),
                            startAngle = 45f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(cx - midRadius, cy - midRadius),
                            size = Size(midRadius * 2f, midRadius * 2f),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    drawCircle(
                        color = wellBg,
                        radius = innerRadius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = if (isActive) 0.55f else 0.22f),
                        radius = innerRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .size(84.dp)
                        .graphicsLayer {
                            scaleX = orbScale
                            scaleY = orbScale
                        }
                        .clip(CircleShape)
                        .background(
                            if (isActive) accentColor.copy(alpha = 0.12f)
                            else telecomCardBackground(glassStyle)
                        )
                        .border(
                            1.dp,
                            if (isActive) accentColor.copy(alpha = 0.55f) else telecomHairlineBorder(glassStyle),
                            CircleShape
                        ),
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Default.Shield else Icons.Default.PowerSettingsNew,
                        contentDescription = AppStrings.dnsVpnShieldTitle(appLanguage),
                        tint = if (isActive) accentColor else glassStyle.textSecondary,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isActive) "ON" else "OFF",
                        fontFamily = HyperMonoFontFamily,
                        color = if (isActive) accentColor else glassStyle.textTertiary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(
                targetState = activeHost,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "dns_active_host_text"
            ) { hostLabel ->
                Text(
                    text = hostLabel,
                    fontFamily = HyperMonoFontFamily,
                    color = if (isActive) accentColor else glassStyle.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = AppStrings.dnsTapOrbHint(appLanguage, isActive),
                color = glassStyle.textSecondary,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center
            )

            if (isActive && queriesSecured > 0L) {
                Spacer(modifier = Modifier.height(10.dp))
                TelecomBadgePill(
                    text = "UDP-53 Split Tunnel • ${AppStrings.dnsVpnQueriesCount(queriesSecured, appLanguage)}",
                    containerColor = accentColor.copy(alpha = 0.12f),
                    contentColor = accentColor
                )
            }
        }
    }
}

@Composable
private fun DnsTelemetryMetricCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    TelecomCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        borderColor = if (isLive) accentColor.copy(alpha = 0.45f) else telecomHairlineBorder(glassStyle),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                IosLiquidGlassIconBadge(
                    icon = icon,
                    contentDescription = title,
                    size = 28.dp,
                    iconSize = 14.dp,
                    tintColor = accentColor,
                    shape = RoundedCornerShape(9.dp)
                )
                Text(
                    text = title,
                    color = glassStyle.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(9.dp))

            Text(
                text = value,
                fontFamily = HyperMonoFontFamily,
                color = glassStyle.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DnsPresetChip(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val shape = RoundedCornerShape(14.dp)
    val bg = when {
        isSelected && !glassStyle.isDark -> RoyalBlueLightPill
        isSelected -> accentColor.copy(alpha = 0.16f)
        else -> telecomWellBackground(glassStyle)
    }
    val border = if (isSelected) accentColor else telecomHairlineBorder(glassStyle)

    Box(
        modifier = modifier
            .height(58.dp)
            .tactileSpringPress(pressedScale = 0.95f, onClick = onClick)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) accentColor else glassStyle.textTertiary,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    color = if (isSelected) glassStyle.textPrimary else glassStyle.textSecondary,
                    fontSize = 10.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = if (isSelected) accentColor else glassStyle.textTertiary,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean Crisp White DNS Server Provider row card with solid/pastel latency chip and speed comparison bar.
 */
@Composable
private fun DnsServerProviderCard(
    name: String,
    primaryIp: String,
    secondaryIp: String,
    latencyMs: Int?,
    isPinging: Boolean,
    isSelected: Boolean,
    isRecommended: Boolean,
    recommendedLabel: String,
    isFastest: Boolean = false,
    fastestBadgeLabel: String = "⚡ FASTEST",
    latencyScaleMaxMs: Int = 120,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val latencyColor = when {
        latencyMs == null -> glassStyle.statusWarning
        latencyMs < 45 -> glassStyle.statusSafe
        latencyMs <= 90 -> glassStyle.statusWarning
        else -> glassStyle.statusDanger
    }

    val shape = RoundedCornerShape(16.dp)
    val cardBg = if (isSelected) {
        if (glassStyle.isDark) accentColor.copy(alpha = 0.14f) else RoyalBlueLightPill.copy(alpha = 0.42f)
    } else {
        telecomWellBackground(glassStyle)
    }
    val border = if (isSelected) accentColor else telecomHairlineBorder(glassStyle)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .tactileSpringPress(pressedScale = 0.98f, onClick = onClick)
            .clip(shape)
            .background(cardBg)
            .border(if (isSelected) 1.5.dp else 1.dp, border, shape)
            .padding(horizontal = 13.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IosLiquidGlassIconBadge(
                        icon = icon,
                        contentDescription = name,
                        size = 40.dp,
                        iconSize = 19.dp,
                        tintColor = accentColor,
                        shape = RoundedCornerShape(12.dp),
                        isFilled = isSelected
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = name,
                                color = glassStyle.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = accentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        if (isRecommended || (isFastest && !isPinging)) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isRecommended) {
                                    TelecomBadgePill(
                                        text = recommendedLabel,
                                        containerColor = accentColor.copy(alpha = 0.14f),
                                        contentColor = accentColor
                                    )
                                }
                                if (isFastest && !isPinging) {
                                    TelecomBadgePill(
                                        text = fastestBadgeLabel,
                                        containerColor = glassStyle.statusSafe.copy(alpha = 0.14f),
                                        contentColor = glassStyle.statusSafe
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = "$primaryIp  •  $secondaryIp",
                            color = glassStyle.textSecondary,
                            fontSize = 11.sp,
                            fontFamily = HyperMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                val latencyText = when {
                    isPinging -> "... ms"
                    latencyMs != null -> "$latencyMs ms"
                    else -> "-- ms"
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(latencyColor.copy(alpha = 0.12f))
                        .border(1.dp, latencyColor.copy(alpha = 0.35f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = latencyText,
                        color = latencyColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = HyperMonoFontFamily,
                        maxLines = 1
                    )
                }
            }

            if (latencyMs != null && !isPinging) {
                Spacer(modifier = Modifier.height(8.dp))
                val maxScale = latencyScaleMaxMs.coerceAtLeast(100).toFloat()
                val speedBarFraction = (1f - (latencyMs.toFloat() / maxScale) * 0.78f).coerceIn(0.18f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(glassStyle.progressTrackBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(speedBarFraction)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(latencyColor.copy(alpha = 0.75f), latencyColor)
                                )
                            )
                    )
                }
            }
        }
    }
}
