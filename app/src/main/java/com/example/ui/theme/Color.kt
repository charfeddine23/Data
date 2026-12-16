package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// HYPERNET ULTRA-LUXURY PERIWINKLE CLOUD & OBSIDIAN DOCK PALETTE
// =========================================================================

// Light Mode (Signature Reference Aesthetic)
val CloudCanvasTop = Color(0xFFEAEEFC)
val CloudCanvasMid = Color(0xFFEEF2FD)
val CloudCanvasBottom = Color(0xFFF4F6FE)
val CloudCardWhite = Color(0xFFFFFFFF)
val CloudCardSheenTop = Color(0xFFFFFFFF)
val CloudCardSheenBottom = Color(0xFFF9FBFF)
val CloudWellBg = Color(0xFFF3F6FD)
val CloudBorder = Color(0xFFE2E8F8)
val CloudDivider = Color(0xFFEEF2FA)
val CloudAuroraPrimary = Color(0xFF6B8BFF)
val CloudAuroraSecondary = Color(0xFF9D8CFF)
val CloudAuroraWarm = Color(0xFFF6D28B)

val InkPrimary = Color(0xFF141824)
val InkSecondary = Color(0xFF66708A)
val InkTertiary = Color(0xFF95A0BA)

val PeriwinkleBlue = Color(0xFF5275F6)
val PeriwinkleBlueBright = Color(0xFF7291FF)
val PeriwinkleBlueDeep = Color(0xFF3E5FE0)
val PeriwinkleSoftPill = Color(0xFFE8EEFF)
val PeriwinkleRingDot = Color(0xFF9FB4F8)
val PeriwinkleRingTrack = Color(0xFFD9E1FA)

val AmberChartLine = Color(0xFFF2B432)
val VioletSparkline = Color(0xFF6F68F7)
val EmeraldHealthy = Color(0xFF10B981)
val AmberWarning = Color(0xFFF59E0B)
val CoralCritical = Color(0xFFEF4444)
val ChampagneGold = Color(0xFFE6B34F)

// Dark Floating Capsule Navigation Bar
val ObsidianDockLightBg = Color(0xFF13161F)
val ObsidianDockLightTop = Color(0xFF1D2232)
val ObsidianDockDarkBg = Color(0xFF171C2B)
val ObsidianDockDarkTop = Color(0xFF232A3F)
val ObsidianDockBorder = Color(0x28FFFFFF)
val ObsidianDockInactive = Color(0xFF8C95AA)

// Dark Mode (Obsidian Night)
val NightCanvasTop = Color(0xFF0A0D15)
val NightCanvasMid = Color(0xFF0E1320)
val NightCanvasBottom = Color(0xFF121827)
val NightCardSurface = Color(0xFF161B29)
val NightCardSheenTop = Color(0xFF1D2437)
val NightCardSheenBottom = Color(0xFF141926)
val NightWellBg = Color(0xFF1D2436)
val NightBorder = Color(0xFF273149)
val NightDivider = Color(0xFF222B3F)
val NightAuroraPrimary = Color(0xFF4F72FF)
val NightAuroraSecondary = Color(0xFF7B61FF)
val NightAuroraWarm = Color(0xFF2DD4BF)

val NightTextPrimary = Color(0xFFF4F7FF)
val NightTextSecondary = Color(0xFF9CA6C2)
val NightTextTertiary = Color(0xFF6B7590)

val NightPeriwinkle = Color(0xFF6688FF)
val NightPeriwinkleSoftPill = Color(0xFF1E2B50)
val NightRingTrack = Color(0xFF26314D)

val CloudBackdropBrush = Brush.verticalGradient(
    colors = listOf(CloudCanvasTop, CloudCanvasMid, CloudCanvasBottom)
)

val NightBackdropBrush = Brush.verticalGradient(
    colors = listOf(NightCanvasTop, NightCanvasMid, NightCanvasBottom)
)
