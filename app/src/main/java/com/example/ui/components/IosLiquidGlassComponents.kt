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
import com.example.ui.theme.RoyalBlueActive
import com.example.ui.theme.RoyalBlueLightPill
import com.example.ui.theme.TelecomBorder
import com.example.ui.theme.TelecomCardWhite
import com.example.ui.theme.TelecomWellBg
import com.example.ui.theme.contrastOnColor
import kotlin.math.roundToInt

/**
 * Clean Crisp Fintech Surface Modifier (replaces translucent glass blur & rim smears).
 * Uses solid elevated pure white (#FFFFFF) in light mode or theme surface color in dark mode,
 * crisp 1dp border, and subtle soft shadow.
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
        else -> if (glassStyle.isDark) glassStyle.cardSubtleBg else TelecomWellBg
    }

    val borderColor = when {
        isFilledAccent -> Color.Transparent
        tintColor != Color.Unspecified && tintColor != glassStyle.accentPrimary ->
            tintColor.copy(alpha = 0.28f)
        else -> if (glassStyle.isDark) glassStyle.borderColor.copy(alpha = 0.45f) else TelecomBorder
    }

    val effectiveElevation = if (useInteriorShadow && !glassStyle.isNeumorphic && elevation > 0.dp) {
        elevation.coerceAtMost(4.dp)
    } else {
        0.dp
    }

    val shadowMod = if (effectiveElevation > 0.dp) {
        Modifier.shadow(
            elevation = effectiveElevation,
            shape = shape,
            spotColor = Color(0x160F172A),
            ambientColor = Color(0x0A0F172A)
        )
    } else {
        Modifier
    }

    this
        .then(shadowMod)
        .clip(shape)
        .background(bgColor, shape)
        .then(
            if (borderColor != Color.Transparent) {
                Modifier.border(1.dp, borderColor, shape)
            } else {
                Modifier
            }
        )
}

/**
 * Crisp Fintech Icon Badge (clean circular or rounded well with 1dp border or solid accent fill).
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
    val badgeBg = when {
        isFilled -> tintColor
        !glassStyle.isDark && tintColor == RoyalBlueActive -> RoyalBlueLightPill
        else -> tintColor.copy(alpha = if (glassStyle.isDark) 0.16f else 0.11f)
    }
    val resolvedIconColor = if (isFilled) contrastOnColor(tintColor) else tintColor

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(badgeBg, shape)
            .then(
                if (!isFilled) {
                    Modifier.border(
                        width = 1.dp,
                        color = if (!glassStyle.isDark && tintColor == RoyalBlueActive) {
                            RoyalBlueActive.copy(alpha = 0.18f)
                        } else {
                            tintColor.copy(alpha = 0.22f)
                        },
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
 * Clean Tactile Icon Button with 48dp minimum accessible hit target.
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
        glassStyle.isDark -> glassStyle.surfaceColor
        else -> TelecomCardWhite
    }
    val borderCol = when {
        isFilled -> Color.Transparent
        glassStyle.isDark -> glassStyle.borderColor.copy(alpha = 0.45f)
        else -> TelecomBorder
    }

    val resolvedIconColor = when {
        !enabled -> glassStyle.textTertiary
        isFilled -> contrastOnColor(tintColor)
        else -> tintColor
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
                .then(
                    if (borderCol != Color.Transparent) {
                        Modifier.border(1.dp, borderCol, shape)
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
}

/**
 * Clean Solid Pill / Capsule CTA Button (solid Cobalt / Cyan filled or clean outlined white).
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
            glassStyle.isDark -> glassStyle.surfaceColor
            else -> TelecomCardWhite
        },
        label = "clean_btn_bg"
    )

    val borderCol = when {
        !enabled -> TelecomBorder.copy(alpha = 0.5f)
        isFilledAccent -> Color.Transparent
        containerColor != glassStyle.accentPrimary -> containerColor.copy(alpha = 0.45f)
        glassStyle.isDark -> glassStyle.borderColor.copy(alpha = 0.55f)
        else -> TelecomBorder
    }

    val resolvedContentColor = when {
        !enabled -> glassStyle.textTertiary
        contentColor != Color.Unspecified -> contentColor
        isFilledAccent -> contrastOnColor(containerColor)
        else -> containerColor
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isFilledAccent && enabled) 3.dp else 1.dp,
                shape = shape,
                spotColor = Color(0x1E0A3FC4)
            )
            .clip(shape)
            .background(animatedBg, shape)
            .then(
                if (borderCol != Color.Transparent) {
                    Modifier.border(1.dp, borderCol, shape)
                } else {
                    Modifier
                }
            )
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
 * Clean Crisp Pill Search Input matching the Telecom Fintech card aesthetic.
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
    val inputBg = if (glassStyle.isDark) glassStyle.cardSubtleBg else TelecomWellBg
    val borderCol = if (glassStyle.isDark) glassStyle.borderColor.copy(alpha = 0.45f) else TelecomBorder

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(pillShape)
            .background(inputBg)
            .border(1.dp, borderCol, pillShape)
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
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (glassStyle.isDark) glassStyle.surfaceColor else Color.White)
                    .border(1.dp, borderCol, CircleShape)
                    .clickable { onQueryChange("") },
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

/**
 * Crisp Fintech Segmented Picker matching Screenshot 1 ("Daily / Weekly"):
 * Clean white/slate outer capsule track with smooth sliding Soft Ice Blue pill (#DBEAFE) in light mode
 * and bold Royal Blue (#0D47CC) active text.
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

    val trackBg = if (glassStyle.isDark) glassStyle.cardSubtleBg else TelecomCardWhite
    val trackBorder = if (glassStyle.isDark) glassStyle.borderColor.copy(alpha = 0.45f) else TelecomBorder
    val activePillBg = if (glassStyle.isDark) {
        glassStyle.accentPrimary.copy(alpha = 0.22f)
    } else {
        RoyalBlueLightPill
    }
    val activeTextCol = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(outerShape)
                .background(trackBg)
                .border(1.dp, trackBorder, outerShape)
                .padding(4.dp)
        ) {
            val totalInnerWidthPx = with(density) { maxWidth.toPx() }
            val slotWidthPx = totalInnerWidthPx / options.size.toFloat()
            val slotWidthDp = with(density) { slotWidthPx.toDp() }
            val currentOffsetPx = thumbIndexAnim.value * slotWidthPx

            // Active Soft Ice-Blue Capsule
            Box(
                modifier = Modifier
                    .offset { IntOffset(currentOffsetPx.roundToInt(), 0) }
                    .width(slotWidthDp)
                    .fillMaxHeight()
                    .clip(thumbShape)
                    .background(activePillBg)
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
}

/**
 * Bold Royal Blue Pill Switch matching Screenshot 1 & 2:
 * Solid #0D47CC track when active, #CBD5E1 off, and pure-white circular thumb.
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
 * Crisp 1dp hairline divider inside grouped cards (#E2E8F0 light / slate dark).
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
