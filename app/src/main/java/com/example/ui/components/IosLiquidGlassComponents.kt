package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.contrastOnColor
import kotlin.math.roundToInt

/**
 * Theme-Adaptive Liquid Glass / Crisp Surface Modifier across all 67 themes.
 * Honors [glassStyle.iosLiquidGlassEnabled] for translucent glass surfaces and specular rim borders.
 */
fun Modifier.iosLiquidGlassSurface(
    shape: Shape = RoundedCornerShape(18.dp),
    tintColor: Color = Color.Unspecified,
    isFilledAccent: Boolean = false,
    isPressed: Boolean = false,
    cornerRadius: Dp = 18.dp,
    enabled: Boolean = true,
    elevation: Dp = 2.dp,
    bodyAlphaOverride: Float? = null,
    useInteriorShadow: Boolean = true
): Modifier = composed {
    val glassStyle = LocalLiquidGlass.current
    val resolvedTint = if (tintColor != Color.Unspecified) tintColor else glassStyle.accentPrimary

    val bgColor = when {
        isFilledAccent -> resolvedTint
        tintColor != Color.Unspecified && bodyAlphaOverride != null ->
            resolvedTint.copy(alpha = bodyAlphaOverride)
        glassStyle.iosLiquidGlassEnabled && isPressed ->
            resolvedTint.copy(alpha = if (glassStyle.isDark) 0.22f else 0.14f)
        glassStyle.iosLiquidGlassEnabled -> glassStyle.surfaceTranslucent
        else -> glassStyle.cardSubtleBg
    }

    val effectiveElevation = if (useInteriorShadow && !glassStyle.isNeumorphic && elevation > 0.dp) {
        elevation.coerceAtMost(5.dp)
    } else {
        0.dp
    }

    val shadowMod = if (effectiveElevation > 0.dp) {
        Modifier.shadow(
            elevation = effectiveElevation,
            shape = shape,
            spotColor = if (isFilledAccent) resolvedTint.copy(alpha = 0.28f) else Color(0x160F172A),
            ambientColor = Color(0x0A0F172A)
        )
    } else {
        Modifier
    }

    val borderMod = when {
        isFilledAccent && glassStyle.iosLiquidGlassEnabled ->
            Modifier.border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.48f), resolvedTint.copy(alpha = 0.85f))
                ),
                shape = shape
            )
        isFilledAccent -> Modifier
        glassStyle.iosLiquidGlassEnabled && isPressed ->
            Modifier.border(1.2.dp, resolvedTint.copy(alpha = 0.65f), shape)
        glassStyle.iosLiquidGlassEnabled ->
            Modifier.border(1.dp, glassStyle.rimLightBrush, shape)
        tintColor != Color.Unspecified && tintColor != glassStyle.accentPrimary ->
            Modifier.border(1.dp, tintColor.copy(alpha = 0.30f), shape)
        else -> Modifier.border(1.dp, telecomHairlineBorder(glassStyle), shape)
    }

    this
        .then(shadowMod)
        .clip(shape)
        .background(bgColor, shape)
        .then(borderMod)
}

/**
 * Theme-Adaptive Icon Badge with specular rim highlight when Liquid Glass is active.
 */
@Composable
fun IosLiquidGlassIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    tintColor: Color = LocalLiquidGlass.current.accentPrimary,
    shape: Shape = CircleShape,
    isFilled: Boolean = false
) {
    val glassStyle = LocalLiquidGlass.current
    val badgeBrush = if (isFilled && glassStyle.iosLiquidGlassEnabled) {
        Brush.linearGradient(
            listOf(tintColor.copy(alpha = 0.92f), tintColor)
        )
    } else {
        null
    }
    val badgeBg = when {
        isFilled -> tintColor
        else -> tintColor.copy(alpha = if (glassStyle.isDark) 0.18f else 0.13f)
    }
    val resolvedIconColor = if (isFilled) contrastOnColor(tintColor) else tintColor

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(
                if (badgeBrush != null) Modifier.background(badgeBrush, shape)
                else Modifier.background(badgeBg, shape)
            )
            .then(
                if (!isFilled) {
                    Modifier.border(
                        width = 1.dp,
                        color = tintColor.copy(alpha = if (glassStyle.iosLiquidGlassEnabled) 0.32f else 0.20f),
                        shape = shape
                    )
                } else if (glassStyle.iosLiquidGlassEnabled) {
                    Modifier.border(
                        width = 0.9.dp,
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.50f), Color.Transparent)
                        ),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = resolvedIconColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Tactile Icon Button with 48dp minimum accessible hit target & Liquid Glass specular polish.
 */
@Composable
fun IosLiquidGlassIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    visualSize: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    tintColor: Color = LocalLiquidGlass.current.accentPrimary,
    shape: Shape = CircleShape,
    isFilled: Boolean = false,
    enabled: Boolean = true
) {
    val glassStyle = LocalLiquidGlass.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "clean_icon_btn_scale"
    )

    val containerBg = when {
        isFilled -> tintColor
        glassStyle.iosLiquidGlassEnabled -> glassStyle.surfaceTranslucent
        else -> glassStyle.surfaceColor
    }

    val resolvedIconColor = when {
        !enabled -> glassStyle.textTertiary
        isFilled -> contrastOnColor(tintColor)
        else -> tintColor
    }

    val borderMod = when {
        isFilled -> Modifier
        glassStyle.iosLiquidGlassEnabled -> Modifier.border(1.dp, glassStyle.rimLightBrush, shape)
        else -> Modifier.border(1.dp, telecomHairlineBorder(glassStyle), shape)
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp, color = tintColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .shadow(elevation = if (enabled) 2.dp else 0.dp, shape = shape, spotColor = Color(0x160F172A))
                .clip(shape)
                .background(containerBg, shape)
                .then(borderMod),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedIconColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Pill / Capsule CTA Button supporting all 67 themes + Liquid Glass highlights.
 */
@Composable
fun IosLiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalLiquidGlass.current.accentPrimary,
    contentColor: Color = Color.Unspecified,
    isFilledAccent: Boolean = true,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "clean_btn_scale"
    )

    val animatedBg by animateColorAsState(
        targetValue = when {
            !enabled -> glassStyle.cardSubtleBg
            isFilledAccent -> containerColor
            glassStyle.iosLiquidGlassEnabled -> glassStyle.surfaceTranslucent
            else -> glassStyle.surfaceColor
        },
        label = "clean_btn_bg"
    )

    val isSoftTintedFill = isFilledAccent && containerColor.alpha < 0.85f

    val borderMod = when {
        !enabled -> Modifier.border(1.dp, telecomHairlineBorder(glassStyle).copy(alpha = 0.5f), shape)
        isSoftTintedFill ->
            Modifier.border(
                1.dp,
                (if (contentColor != Color.Unspecified) contentColor else glassStyle.accentPrimary).copy(alpha = 0.28f),
                shape
            )
        isFilledAccent && glassStyle.iosLiquidGlassEnabled ->
            Modifier.border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)),
                shape
            )
        isFilledAccent -> Modifier
        glassStyle.iosLiquidGlassEnabled -> Modifier.border(1.dp, glassStyle.rimLightBrush, shape)
        containerColor != glassStyle.accentPrimary -> Modifier.border(1.dp, containerColor.copy(alpha = 0.45f), shape)
        else -> Modifier.border(1.dp, telecomHairlineBorder(glassStyle), shape)
    }

    val resolvedContentColor = when {
        !enabled -> glassStyle.textTertiary
        contentColor != Color.Unspecified -> contentColor
        isSoftTintedFill -> glassStyle.accentPrimary
        isFilledAccent -> contrastOnColor(containerColor)
        else -> containerColor
    }

    val buttonShadowElevation = when {
        !enabled || isSoftTintedFill -> 0.dp
        isFilledAccent -> 3.dp
        else -> 1.dp
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (buttonShadowElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = buttonShadowElevation,
                        shape = shape,
                        spotColor = if (isFilledAccent) containerColor.copy(alpha = 0.25f) else Color(0x120F172A)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(animatedBg, shape)
            .then(borderMod)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = resolvedContentColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
            content()
        }
    }
}

/**
 * Theme-Adaptive Search Input Pill.
 */
@Composable
fun IosLiquidGlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    textFieldModifier: Modifier = Modifier,
    onSearchDone: (() -> Unit)? = null
) {
    val glassStyle = LocalLiquidGlass.current
    val pillShape = RoundedCornerShape(16.dp)
    val inputBg = telecomWellBackground(glassStyle)
    val borderMod = if (glassStyle.iosLiquidGlassEnabled) {
        Modifier.border(1.dp, glassStyle.rimLightBrush, pillShape)
    } else {
        Modifier.border(1.dp, telecomHairlineBorder(glassStyle), pillShape)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(pillShape)
            .background(inputBg)
            .then(borderMod)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = if (query.isNotEmpty()) glassStyle.accentPrimary else glassStyle.textTertiary,
            modifier = Modifier.size(19.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = glassStyle.textTertiary,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = HyperDisplayFontFamily,
                    color = glassStyle.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(glassStyle.accentPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchDone?.invoke() }),
                modifier = textFieldModifier.fillMaxWidth()
            )
        }

        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(
                        role = Role.Button,
                        onClick = { onQueryChange("") }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(telecomCardBackground(glassStyle))
                        .border(1.dp, telecomHairlineBorder(glassStyle), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear",
                        tint = glassStyle.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Theme-Adaptive Segmented Picker with spring-animated sliding capsule thumb.
 */
@Composable
fun IosLiquidGlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    optionModifier: (Int) -> Modifier = { Modifier }
) {
    if (options.isEmpty()) return
    val glassStyle = LocalLiquidGlass.current
    val density = LocalDensity.current
    val outerShape = CircleShape
    val thumbShape = CircleShape

    val clampedSelected = selectedIndex.coerceIn(0, options.lastIndex)
    val thumbIndexAnim = remember { Animatable(clampedSelected.toFloat()) }

    LaunchedEffect(clampedSelected) {
        thumbIndexAnim.animateTo(
            targetValue = clampedSelected.toFloat(),
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val trackBg = telecomWellBackground(glassStyle)
    val trackBorderMod = if (glassStyle.iosLiquidGlassEnabled) {
        Modifier.border(1.dp, glassStyle.rimLightBrush, outerShape)
    } else {
        Modifier.border(1.dp, telecomHairlineBorder(glassStyle), outerShape)
    }
    val activePillBg = telecomSoftPillBackground(glassStyle)
    val activeTextCol = glassStyle.accentPrimary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(outerShape)
            .background(trackBg)
            .then(trackBorderMod)
            .padding(4.dp)
    ) {
        val totalInnerWidthPx = with(density) { maxWidth.toPx() }
        val slotWidthPx = totalInnerWidthPx / options.size.toFloat()
        val slotWidthDp = with(density) { slotWidthPx.toDp() }
        val currentOffsetPx = thumbIndexAnim.value * slotWidthPx

        Box(
            modifier = Modifier
                .offset { IntOffset(currentOffsetPx.roundToInt(), 0) }
                .width(slotWidthDp)
                .fillMaxHeight()
                .clip(thumbShape)
                .background(activePillBg)
                .then(
                    if (glassStyle.iosLiquidGlassEnabled) {
                        Modifier.border(0.75.dp, activeTextCol.copy(alpha = 0.30f), thumbShape)
                    } else {
                        Modifier
                    }
                )
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = (index == clampedSelected)
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) activeTextCol else glassStyle.textSecondary,
                    animationSpec = tween(160),
                        label = "seg_text_color"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(thumbShape)
                            .clickable { onSelect(index) }
                            .then(optionModifier(index)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = label,
                            transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                            label = "seg_label"
                        ) { target ->
                            Text(
                                text = target,
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }
        }
    }
}

/**
 * Theme-Adaptive Pill Switch with spring-damped thumb and specular rim border.
 */
@Composable
fun IosLiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = LocalLiquidGlass.current.accentPrimary
) {
    val glassStyle = LocalLiquidGlass.current
    val thumbOffsetDp by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.70f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "clean_switch_offset"
    )
    val inactiveTrack = if (glassStyle.isDark) glassStyle.progressTrackBg else Color(0xFFCBD5E1)
    val trackColor by animateColorAsState(
        targetValue = if (checked) accentColor else inactiveTrack,
        animationSpec = tween(180),
        label = "clean_switch_track"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Switch,
                    onClick = { onCheckedChange(!checked) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 30.dp)
                    .clip(CircleShape)
                    .background(trackColor)
                    .then(
                        if (glassStyle.iosLiquidGlassEnabled) {
                            Modifier.border(
                                0.8.dp,
                                if (checked) Color.White.copy(alpha = 0.35f) else telecomHairlineBorder(glassStyle),
                                CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(3.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffsetDp)
                        .size(24.dp)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}

/**
 * Clean Fintech section eyebrow header.
 */
@Composable
fun IosLiquidGlassSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val glassStyle = LocalLiquidGlass.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = glassStyle.textSecondary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Crisp 1dp hairline divider inside grouped cards.
 */
@Composable
fun IosLiquidGlassInsetDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 52.dp
) {
    val glassStyle = LocalLiquidGlass.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent)
            .height(1.dp)
            .background(telecomHairlineBorder(glassStyle))
    )
}
