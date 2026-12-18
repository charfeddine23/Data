package com.example.ui.liquidglass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettings
import com.example.ui.components.rememberAppHaptics
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Exact FloatingBottomBar dimensions and spring spec:
 * - NAV_BAR_GUTTER: 19.dp
 * - NAV_BAR_LIFT: 6.dp
 * - GESTURE_BAR_FLOOR: 15.dp
 * - PILL_INSET: 4.dp
 * - TAB_VERTICAL_PADDING: 6.5.dp
 * - TAB_ICON_SIZE: 28.dp
 * - GlassSpring: dampingRatio = 0.72f, stiffness = 320f
 * - STRETCH: 0.16f
 * - SQUASH: 0.5f
 */
object FloatingBottomBarSpec {
    val NAV_BAR_GUTTER = 19.dp
    val NAV_BAR_LIFT = 6.dp
    val GESTURE_BAR_FLOOR = 15.dp
    val PILL_INSET = 4.dp
    val TAB_VERTICAL_PADDING = 6.5.dp
    val TAB_ICON_SIZE = 28.dp

    val GlassSpring = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 320f
    )
    const val STRETCH = 0.16f
    const val SQUASH = 0.5f
}

data class FloatingBarTabItem<T>(
    val id: T,
    val icon: ImageVector,
    val label: String,
    val testTag: String
)

@Composable
fun <T> FloatingBottomBar(
    items: List<FloatingBarTabItem<T>>,
    selectedItem: T,
    appSettings: AppSettings,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val resolvedBottomPadding = maxOf(navBarBottomInset, FloatingBottomBarSpec.GESTURE_BAR_FLOOR) +
        FloatingBottomBarSpec.NAV_BAR_LIFT

    val selectedLogicalIndex = items.indexOfFirst { it.id == selectedItem }
    val hasSelection = selectedLogicalIndex >= 0
    val safeLogicalIndex = selectedLogicalIndex.coerceIn(0, items.lastIndex)

    val itemCount = items.size.coerceAtLeast(1)
    fun toVisualIndex(logicalIdx: Int): Int = if (isRtl) (itemCount - 1 - logicalIdx) else logicalIdx
    fun toLogicalIndex(visualIdx: Int): Int = if (isRtl) (itemCount - 1 - visualIdx) else visualIdx

    val contentColor = LiquidGlass.glassContentColor(theme.isDark)
    val barCornerRadius = 32.dp
    val barShape = RoundedCornerShape(barCornerRadius)

    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentItems by rememberUpdatedState(items)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = FloatingBottomBarSpec.NAV_BAR_GUTTER,
                end = FloatingBottomBarSpec.NAV_BAR_GUTTER,
                bottom = resolvedBottomPadding
            ),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = dimensions.bottomNavMaxWidth)
                .liquidGlassSurface(
                    cornerRadius = barCornerRadius,
                    isDark = theme.isDark,
                    appSettings = appSettings,
                    lens = Lens.Default,
                    highlight = Highlight.Default,
                    shadow = GlassShadow.Default
                )
                .padding(FloatingBottomBarSpec.PILL_INSET)
        ) {
            val innerWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val slotWidthPx = innerWidthPx / itemCount
            val pillInsetPx = with(density) { FloatingBottomBarSpec.PILL_INSET.toPx() }
            val growHeightPx = with(density) { GlassSelectionPill.PILL_GROW_HEIGHT.toPx() }
            val baseTabHeightDp = FloatingBottomBarSpec.TAB_ICON_SIZE +
                (FloatingBottomBarSpec.TAB_VERTICAL_PADDING * 2) + 15.dp
            val baseTabHeightPx = with(density) { baseTabHeightDp.toPx() }
            var measuredRowHeightPx by remember { mutableFloatStateOf(0f) }

            var isDragging by remember { mutableStateOf(false) }
            var dragVisualX by remember { mutableFloatStateOf(0f) }
            var hoveredLogicalIndex by remember { mutableIntStateOf(safeLogicalIndex) }

            val targetVisualIndex = if (isDragging) {
                (dragVisualX / slotWidthPx).toInt().coerceIn(0, itemCount - 1)
            } else {
                toVisualIndex(safeLogicalIndex)
            }

            val targetCenterX = if (isDragging) {
                dragVisualX.coerceIn(slotWidthPx * 0.5f, innerWidthPx - slotWidthPx * 0.5f)
            } else {
                (targetVisualIndex + 0.5f) * slotWidthPx
            }

            var physics by remember {
                mutableStateOf(
                    PillPhysicsState(
                        centerX = (toVisualIndex(safeLogicalIndex) + 0.5f) * slotWidthPx,
                        followCenterX = (toVisualIndex(safeLogicalIndex) + 0.5f) * slotWidthPx
                    )
                )
            }

            // Snap cleanly when slotWidth changes without active animation or when reduceAnimation=true
            LaunchedEffect(targetCenterX, isDragging, appSettings.reduceAnimation, slotWidthPx) {
                if (appSettings.reduceAnimation) {
                    physics = PillPhysicsState(
                        centerX = targetCenterX,
                        followCenterX = targetCenterX,
                        settled = true
                    )
                    return@LaunchedEffect
                }

                var lastFrameNs = 0L
                val velocityHistory = ArrayDeque<Pair<Long, Float>>()

                while (true) {
                    var shouldContinue = false
                    withFrameNanos { frameNs ->
                        val dtSec = if (lastFrameNs == 0L) {
                            0.016f
                        } else {
                            ((frameNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                        }
                        lastFrameNs = frameNs

                        val prevX = physics.centerX
                        val (nextX, nextVelX) = if (isDragging) {
                            val followed = stepTau(prevX, targetCenterX, GlassSelectionPill.FOLLOW_TAU, dtSec)
                            val vel = (followed - prevX) / dtSec
                            followed to vel
                        } else {
                            stepSpring(
                                position = prevX,
                                velocity = physics.velocityX,
                                target = targetCenterX,
                                stiffness = GlassSelectionPill.TRAVEL_STIFFNESS,
                                damping = GlassSelectionPill.TRAVEL_DAMPING,
                                dtSec = dtSec
                            )
                        }

                        // Velocity sample window (SAMPLE_WINDOW = 0.3s)
                        velocityHistory.addLast(frameNs to nextVelX)
                        val cutoffNs = frameNs - (GlassSelectionPill.SAMPLE_WINDOW * 1_000_000_000f).toLong()
                        while (velocityHistory.isNotEmpty() && velocityHistory.first().first < cutoffNs) {
                            velocityHistory.removeFirst()
                        }
                        val windowedVel = if (velocityHistory.isNotEmpty()) {
                            velocityHistory.sumOf { abs(it.second).toDouble() }.toFloat() / velocityHistory.size
                        } else {
                            abs(nextVelX)
                        }

                        val distToTarget = abs(targetCenterX - nextX)
                        val travelProgress = if (slotWidthPx > 1f) {
                            (1f - (distToTarget / slotWidthPx)).coerceIn(0f, 1f)
                        } else {
                            1f
                        }

                        val isMoving = isDragging || distToTarget > 0.8f || abs(nextVelX) > 12f
                        val liftTarget = if (isDragging || (isMoving && travelProgress < GlassSelectionPill.HANDOVER_START)) {
                            1f
                        } else {
                            0f
                        }

                        val (nextLiftX, nextLiftVelX) = stepSpring(
                            position = physics.liftX,
                            velocity = physics.liftVelX,
                            target = liftTarget,
                            stiffness = GlassSelectionPill.LIFT_STIFFNESS,
                            damping = GlassSelectionPill.LIFT_DAMPING_X,
                            dtSec = dtSec
                        )
                        val (nextLiftY, nextLiftVelY) = stepSpring(
                            position = physics.liftY,
                            velocity = physics.liftVelY,
                            target = liftTarget,
                            stiffness = GlassSelectionPill.LIFT_STIFFNESS,
                            damping = GlassSelectionPill.LIFT_DAMPING_Y,
                            dtSec = dtSec
                        )

                        val glassTarget = if (liftTarget > 0.5f) 1f else 0f
                        val glassTau = if (glassTarget > physics.glassPresence) {
                            GlassSelectionPill.HANDOVER_TAU
                        } else {
                            GlassSelectionPill.GLASS_RETURN_TAU
                        }
                        val nextGlassPresence = stepTau(physics.glassPresence, glassTarget, glassTau, dtSec)

                        val nextMaterial = stepTau(
                            physics.materialFactor,
                            if (isDragging || isMoving) 1f else 0f,
                            GlassSelectionPill.FOLLOW_TAU,
                            dtSec
                        )

                        val rawSign = if (nextVelX >= 0f) 1f else -1f
                        val nextSign = stepTau(physics.directionSign, rawSign, GlassSelectionPill.SIGN_TAU, dtSec)

                        val rawDeform = computePillDeformation(
                            velocityPxPerSec = windowedVel,
                            baseStretch = FloatingBottomBarSpec.STRETCH,
                            baseSquash = FloatingBottomBarSpec.SQUASH
                        )
                        val nextDeform = stepTau(
                            physics.smoothedDeformation,
                            if (isMoving) rawDeform else 0f,
                            GlassSelectionPill.RESPONSE_TIME,
                            dtSec
                        )

                        val settled = !isDragging &&
                            distToTarget < 0.35f &&
                            abs(nextVelX) < 3f &&
                            abs(nextLiftX) < 0.005f &&
                            abs(nextLiftY) < 0.005f &&
                            nextGlassPresence < 0.005f &&
                            nextDeform < 0.003f

                        physics = PillPhysicsState(
                            centerX = if (settled) targetCenterX else nextX,
                            velocityX = if (settled) 0f else nextVelX,
                            liftX = if (settled) 0f else nextLiftX,
                            liftVelX = if (settled) 0f else nextLiftVelX,
                            liftY = if (settled) 0f else nextLiftY,
                            liftVelY = if (settled) 0f else nextLiftVelY,
                            glassPresence = if (settled) 0f else nextGlassPresence,
                            materialFactor = if (settled) 0f else nextMaterial,
                            followCenterX = targetCenterX,
                            directionSign = nextSign,
                            smoothedDeformation = if (settled) 0f else nextDeform,
                            recentVelocitySum = windowedVel,
                            settled = settled
                        )
                        shouldContinue = !settled
                    }
                    if (!shouldContinue) break
                }
            }

            val selectionAlpha by animateFloatAsState(
                targetValue = if (hasSelection) 1f else 0f,
                animationSpec = if (appSettings.reduceAnimation) tween(0) else tween(180),
                label = "floating_pill_alpha"
            )

            val pillStretchX = 1f + (physics.smoothedDeformation * (1f + FloatingBottomBarSpec.STRETCH)) +
                (physics.liftX.coerceIn(0f, 1.3f) * 0.04f)
            val pillSquashY = (1f - (physics.smoothedDeformation * FloatingBottomBarSpec.SQUASH))
                .coerceIn(0.84f, 1.12f)
            val currentGrowPx = growHeightPx * physics.liftY.coerceIn(0f, 1.25f)
            val effectiveBaseHeightPx = maxOf(measuredRowHeightPx, baseTabHeightPx)
            val pillHeightDp = with(density) { (effectiveBaseHeightPx + currentGrowPx).toDp() }
            val pillWidthDp = with(density) { (slotWidthPx - pillInsetPx * 0.5f).coerceAtLeast(32f).toDp() }
            val pillWidthPx = with(density) { pillWidthDp.toPx() }
            val pillLeftPx = (physics.centerX - pillWidthPx * 0.5f)
                .coerceIn(0f, (innerWidthPx - pillWidthPx).coerceAtLeast(0f))

            val gestureModifier = Modifier
                .pointerInput(itemCount, isRtl, innerWidthPx) {
                    detectTapGestures { offset ->
                        val vIdx = (offset.x / slotWidthPx).toInt().coerceIn(0, itemCount - 1)
                        val lIdx = toLogicalIndex(vIdx)
                        haptics.performSegmentSwitch()
                        currentOnSelect(currentItems[lIdx].id)
                    }
                }
                .pointerInput(itemCount, isRtl, innerWidthPx, appSettings.reduceAnimation) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            dragVisualX = startOffset.x
                            val vIdx = (startOffset.x / slotWidthPx).toInt().coerceIn(0, itemCount - 1)
                            hoveredLogicalIndex = toLogicalIndex(vIdx)
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragVisualX = (dragVisualX + dragAmount)
                                .coerceIn(slotWidthPx * 0.5f, innerWidthPx - slotWidthPx * 0.5f)
                            val vIdx = (dragVisualX / slotWidthPx).toInt().coerceIn(0, itemCount - 1)
                            val lIdx = toLogicalIndex(vIdx)
                            if (lIdx != hoveredLogicalIndex) {
                                hoveredLogicalIndex = lIdx
                                haptics.performSegmentSwitch()
                            }
                        },
                        onDragEnd = {
                            val vIdx = (dragVisualX / slotWidthPx).toInt().coerceIn(0, itemCount - 1)
                            val lIdx = toLogicalIndex(vIdx)
                            isDragging = false
                            currentOnSelect(currentItems[lIdx].id)
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(gestureModifier)
            ) {
                // Moving LiquidGlass selection pill behind tabs
                if (selectionAlpha > 0.01f) {
                    GlassSelectionPillView(
                        cornerRadius = 26.dp,
                        isDark = theme.isDark,
                        appSettings = appSettings,
                        glassPresence = physics.glassPresence,
                        materialFactor = physics.materialFactor,
                        scaleX = pillStretchX,
                        scaleY = pillSquashY,
                        accentColor = theme.accentPrimary,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset { IntOffset(x = pillLeftPx.roundToInt(), y = 0) }
                            .width(pillWidthDp)
                            .height(pillHeightDp)
                            .graphicsLayer { alpha = selectionAlpha }
                    )
                }

                // Navigation Tabs Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { measuredRowHeightPx = it.height.toFloat() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { idx, item ->
                        val activeLogical = if (isDragging) hoveredLogicalIndex else safeLogicalIndex
                        val isSelected = hasSelection && (idx == activeLogical)

                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 1f,
                            animationSpec = if (appSettings.reduceAnimation) tween(0) else FloatingBottomBarSpec.GlassSpring,
                            label = "floating_tab_scale"
                        )
                        val resolvedTint by animateColorAsState(
                            targetValue = if (isSelected) theme.accentPrimary else contentColor.copy(alpha = 0.72f),
                            animationSpec = if (appSettings.reduceAnimation) tween(0) else tween(160),
                            label = "floating_tab_tint"
                        )
                        val labelTint by animateColorAsState(
                            targetValue = if (isSelected) contentColor else contentColor.copy(alpha = 0.68f),
                            animationSpec = if (appSettings.reduceAnimation) tween(0) else tween(160),
                            label = "floating_tab_label_tint"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .padding(vertical = FloatingBottomBarSpec.TAB_VERTICAL_PADDING)
                                .semantics {
                                    role = Role.Tab
                                    selected = isSelected
                                    onClick(label = item.label) {
                                        haptics.performSegmentSwitch()
                                        currentOnSelect(item.id)
                                        true
                                    }
                                }
                                .testTag(item.testTag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = resolvedTint,
                                modifier = Modifier
                                    .size(FloatingBottomBarSpec.TAB_ICON_SIZE)
                                    .graphicsLayer {
                                        this.scaleX = iconScale
                                        this.scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                color = labelTint,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
