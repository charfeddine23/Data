package com.example.ui.components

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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalLuxuryTheme

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 11.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    containerColor: Color? = null,
    highlightBorder: Color? = null,
    accentGlow: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = if (containerColor != null) {
        SolidColor(containerColor)
    } else {
        Brush.linearGradient(
            colors = listOf(theme.cardSheenTop, theme.cardBackground, theme.cardSheenBottom)
        )
    }
    val topSpec = highlightBorder ?: if (theme.isDark) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.White.copy(alpha = 0.96f)
    }
    val midSpec = accentGlow?.copy(alpha = 0.18f) ?: theme.borderColor.copy(alpha = 0.55f)
    val borderBrush = Brush.verticalGradient(
        colors = listOf(topSpec, midSpec, theme.borderColor.copy(alpha = 0.50f))
    )
    val baseMod = modifier
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = accentGlow?.copy(alpha = 0.20f) ?: theme.cardShadowColor,
            spotColor = accentGlow?.copy(alpha = 0.24f) ?: theme.cardShadowColor
        )
        .clip(shape)
        .background(brush = bgBrush)
        .border(width = 0.75.dp, brush = borderBrush, shape = shape)
        .then(
            if (onClick != null) {
                Modifier.tactileSpringPress(pressedScale = 0.985f, onClick = onClick)
            } else {
                Modifier
            }
        )
        .padding(contentPadding)

    Column(modifier = baseMod, content = content)
}

/**
 * High-contrast velvet Obsidian hero card with subtle aurora corner glow and hairline rim.
 */
@Composable
fun LuxuryObsidianHeroCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    accentGlow: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val glow = accentGlow ?: theme.accentBright
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0C1222),
            Color(0xFF141E36),
            Color(0xFF0F172A)
        )
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f),
            glow.copy(alpha = 0.30f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    Column(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = glow.copy(alpha = 0.25f),
                spotColor = Color(0x66060A14)
            )
            .clip(shape)
            .background(brush = surfaceBrush)
            .drawWithContent {
                drawContent()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.86f, size.height * 0.16f),
                        radius = size.maxDimension * 0.62f
                    ),
                    radius = size.maxDimension * 0.62f,
                    center = Offset(size.width * 0.86f, size.height * 0.16f)
                )
            }
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.tactileSpringPress(pressedScale = 0.985f, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LuxuryCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    containerColor: Color? = null,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    testTagName: String? = null
) {
    val theme = LocalLuxuryTheme.current
    val resolvedTint = tint ?: theme.textPrimary
    val bgBrush = if (containerColor != null) {
        SolidColor(containerColor)
    } else {
        Brush.verticalGradient(listOf(theme.cardSheenTop, theme.cardBackground))
    }
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            if (theme.isDark) Color.White.copy(alpha = 0.18f) else Color.White,
            theme.borderColor
        )
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .tactileSpringPress(pressedScale = 0.90f, onClick = onClick)
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = theme.cardShadowColor,
                    spotColor = theme.cardShadowColor
                )
                .clip(CircleShape)
                .background(brush = bgBrush)
                .border(1.dp, rimBrush, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun LuxuryPillCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    containerBrush: Brush? = null,
    contentColor: Color = Color.White,
    testTagName: String? = null
) {
    val theme = LocalLuxuryTheme.current
    val resolvedBrush = containerBrush ?: Brush.horizontalGradient(
        colors = listOf(theme.accentPrimary, theme.accentBright)
    )
    val shape = CircleShape
    val shimmerTransition = rememberInfiniteTransition(label = "cta_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cta_shimmer_pos"
    )

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = theme.accentPrimary.copy(alpha = 0.38f),
                spotColor = theme.accentPrimary.copy(alpha = 0.50f)
            )
            .clip(shape)
            .background(resolvedBrush)
            .drawWithContent {
                drawContent()
                val bandWidth = size.width * 0.42f
                val startX = shimmerProgress * (size.width + bandWidth) - bandWidth
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        start = Offset(startX, 0f),
                        end = Offset(startX + bandWidth, size.height)
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.06f))
                ),
                shape = shape
            )
            .tactileSpringPress(pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp)
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.9f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun LuxuryBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val theme = LocalLuxuryTheme.current
    val bg = containerColor ?: theme.accentSoftPill
    val fg = contentColor ?: theme.accentPrimary

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .border(0.75.dp, fg.copy(alpha = 0.24f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LuxuryIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    tintColor: Color? = null,
    backgroundColor: Color? = null,
    shape: Shape = RoundedCornerShape(11.dp)
) {
    val theme = LocalLuxuryTheme.current
    val tint = tintColor ?: theme.accentPrimary
    val bgBrush = if (backgroundColor != null) {
        SolidColor(backgroundColor)
    } else {
        Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = if (theme.isDark) 0.24f else 0.16f),
                tint.copy(alpha = if (theme.isDark) 0.12f else 0.08f)
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(brush = bgBrush)
            .border(0.75.dp, tint.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
