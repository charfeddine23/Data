package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// HYPERNET ULTRA-LUXURY PERIWINKLE CLOUD & OBSIDIAN DOCK PALETTE
// =========================================================================

// Light Mode (Signature Reference Aesthetic)
val CloudCanvasTop = Color(0xFFEAEEFC)
val CloudCanvasBottom = Color(0xFFF2F5FE)
val CloudCardWhite = Color(0xFFFFFFFF)
val CloudWellBg = Color(0xFFF4F6FD)
val CloudBorder = Color(0xFFE5EAF9)
val CloudDivider = Color(0xFFF0F3FA)

val InkPrimary = Color(0xFF141824)
val InkSecondary = Color(0xFF6E7891)
val InkTertiary = Color(0xFF9BA5BD)

val PeriwinkleBlue = Color(0xFF5578F6)
val PeriwinkleBlueBright = Color(0xFF6B8BFF)
val PeriwinkleBlueDeep = Color(0xFF4265E8)
val PeriwinkleSoftPill = Color(0xFFE8EEFF)
val PeriwinkleRingDot = Color(0xFF9FB4F8)
val PeriwinkleRingTrack = Color(0xFFD9E1FA)

val AmberChartLine = Color(0xFFF2B432)
val VioletSparkline = Color(0xFF6B66F6)
val EmeraldHealthy = Color(0xFF10B981)
val AmberWarning = Color(0xFFF59E0B)
val CoralCritical = Color(0xFFEF4444)

// Dark Floating Capsule Navigation Bar
val ObsidianDockLightBg = Color(0xFF13161F)
val ObsidianDockDarkBg = Color(0xFF1B202E)
val ObsidianDockBorder = Color(0x22FFFFFF)
val ObsidianDockInactive = Color(0xFF8C95AA)

// Dark Mode (Obsidian Night)
val NightCanvasTop = Color(0xFF0C0F17)
val NightCanvasBottom = Color(0xFF111622)
val NightCardSurface = Color(0xFF171C29)
val NightWellBg = Color(0xFF1E2536)
val NightBorder = Color(0xFF262F45)
val NightDivider = Color(0xFF222A3D)

val NightTextPrimary = Color(0xFFF3F6FF)
val NightTextSecondary = Color(0xFF99A3BD)
val NightTextTertiary = Color(0xFF6B7590)

val NightPeriwinkle = Color(0xFF6486FF)
val NightPeriwinkleSoftPill = Color(0xFF202D52)
val NightRingTrack = Color(0xFF26314D)

val CloudBackdropBrush = Brush.verticalGradient(
    colors = listOf(CloudCanvasTop, CloudCanvasBottom)
)

val NightBackdropBrush = Brush.verticalGradient(
    colors = listOf(NightCanvasTop, NightCanvasBottom)
)
