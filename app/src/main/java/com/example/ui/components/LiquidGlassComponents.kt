package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

data class LiquidGlassRegion(
    val rect: Rect,
    val cornerRadiusPx: Float,
    val layer: Int = 0,
)

val LocalLiquidGlassRegions = staticCompositionLocalOf<SnapshotStateMap<Any, LiquidGlassRegion>?> { null }
val LocalUnifiedGlassActive = staticCompositionLocalOf { false }

data class GlassNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * Minimalist editorial card surface with calm neutral tonal elevation and a crisp subtle hairline.
 * Accent colors are intentionally kept out of card frames for a sleek, clutter-free aesthetic.
 */
@Composable
fun Modifier.framedCardSurface(
    cornerRadius: Dp = 20.dp,
    accentColor: Color? = null,
    highlighted: Boolean = false,
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val shape = RoundedCornerShape(cornerRadius)
    val fillColor = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        Color.White
    }
    val strokeColor = when {
        highlighted && accentColor != null -> accentColor.copy(alpha = if (isDark) 0.38f else 0.42f)
        isDark -> MaterialTheme.colorScheme.outlineVariant
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    return this
        .clip(shape)
        .background(fillColor)
        .border(width = 1.dp, color = strokeColor, shape = shape)
}

/**
 * Reusable frosted Liquid Glass surface modifier with crisp 1.5.dp beveled specular rim
 * clearly visible on AMOLED screens.
 */
@Composable
fun Modifier.liquidGlassSurface(
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 10.dp,
    containerAlpha: Float = 0.86f,
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val shape = RoundedCornerShape(cornerRadius)
    val baseBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = (containerAlpha * 0.92f).coerceAtMost(0.95f)),
                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = containerAlpha),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (containerAlpha + 0.08f).coerceAtMost(0.97f)),
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = (containerAlpha + 0.02f).coerceAtMost(0.92f)),
            ),
        )
    }
    val rimBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.88f),
                Color.White.copy(alpha = 0.22f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White,
                MaterialTheme.colorScheme.outlineVariant,
                Color.White.copy(alpha = 0.85f),
            ),
        )
    }
    val ambientShadow = if (isDark) Color.Black.copy(alpha = 0.72f) else Color.Black.copy(alpha = 0.16f)

    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = ambientShadow,
            spotColor = ambientShadow,
            clip = false,
        )
        .clip(shape)
        .background(baseBrush)
        .border(width = 1.5.dp, brush = rimBrush, shape = shape)
}

/**
 * Refined iPhone iOS 26-inspired floating Liquid Glass capsule tab bar with:
 * - Double-layered specular beveled glass dock rim for unmistakable physical depth
 * - Real-time optical magnifying glass refraction of the underlying backdrop layer
 * - Elastic droplet-only enlargement (outer bar stays still) with delicate chromatic blur
 * - Smooth horizontal drag-to-switch gesture and haptic feedback
 */
@Composable
fun LiquidGlassBottomBar(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropLayer: GraphicsLayer? = null,
    backdropOffsetInRoot: Offset = Offset.Zero,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val capsuleShape = RoundedCornerShape(36.dp)
    val outerHorizontalPadding = 18.dp
    val barHeight = 68.dp
    val innerPadding = 4.dp

    val glassTintBrush = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                Color(0xFF121212).copy(alpha = if (backdropLayer != null) 0.50f else 0.90f),
                Color.Black.copy(alpha = if (backdropLayer != null) 0.62f else 0.95f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = if (backdropLayer != null) 0.62f else 0.92f),
                Color(0xFFF3F1F8).copy(alpha = if (backdropLayer != null) 0.52f else 0.88f),
            )
        },
    )

    // Crisp physical glass specular bevel rim echoing iOS 26 floating dock chrome
    val outerRimBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.54f),
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.34f),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White,
                Color(0xFFD2CCE0).copy(alpha = 0.85f),
                Color(0xFFC1B9D1).copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.92f),
            ),
        )
    }

    val innerGrooveColor = if (isDark) Color.Black.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.08f)

    // Clear sculpted optical droplet fill (no heavy colored block)
    val activeLensFill = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.16f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.72f),
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.58f),
                Color.White.copy(alpha = 0.88f),
            )
        },
    )

    val activeLensBorder = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.68f),
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.46f),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f),
                Color.White,
            ),
        )
    }

    val ambientShadow = if (isDark) Color.Black.copy(alpha = 0.78f) else Color.Black.copy(alpha = 0.20f)

    var isBarPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var previewIndex by remember(selectedIndex) { mutableIntStateOf(selectedIndex) }
    var barOffsetInRoot by remember { mutableStateOf(Offset.Zero) }
    var tapPulseCount by remember { mutableIntStateOf(0) }
    var isTapPulsing by remember { mutableStateOf(false) }

    LaunchedEffect(tapPulseCount) {
        if (tapPulseCount > 0) {
            isTapPulsing = true
            delay(190L)
            isTapPulsing = false
        }
    }

    val isLensActive = isDragging || isBarPressed || isTapPulsing
    val magnifierZoom = 1.12f

    val unifiedGlassActive = LocalUnifiedGlassActive.current
    val regions = LocalLiquidGlassRegions.current
    val barRegionKey = remember { Any() }
    DisposableEffect(regions) {
        onDispose { regions?.remove(barRegionKey) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = outerHorizontalPadding, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .onGloballyPositioned { coords ->
                    barOffsetInRoot = coords.positionInRoot()
                    val bounds = coords.boundsInRoot()
                    regions?.set(
                        barRegionKey,
                        LiquidGlassRegion(
                            rect = bounds,
                            cornerRadiusPx = bounds.height / 2f,
                            layer = 0,
                        ),
                    )
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            isBarPressed = event.changes.any { it.pressed }
                        }
                    }
                },
        ) {
            if (!unifiedGlassActive) {
                // Fixed-size sculpted Liquid Glass capsule backdrop (rendered by UnifiedLiquidGlassOverlay on API 33+)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = if (isDark) 24.dp else 18.dp,
                            shape = capsuleShape,
                            ambientColor = ambientShadow,
                            spotColor = ambientShadow,
                            clip = false,
                        )
                        .clip(capsuleShape),
                ) {
                    // Optical Magnifying Glass Refraction Layer
                    if (backdropLayer != null) {
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .then(
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        Modifier.blur(
                                            radius = 3.5.dp,
                                            edgeTreatment = BlurredEdgeTreatment.Rectangle,
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            if (backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                                val relativeLeft = barOffsetInRoot.x - backdropOffsetInRoot.x
                                val relativeTop = barOffsetInRoot.y - backdropOffsetInRoot.y
                                withTransform({
                                    scale(
                                        scaleX = magnifierZoom,
                                        scaleY = magnifierZoom,
                                        pivot = Offset(size.width / 2f, size.height / 2f),
                                    )
                                    translate(
                                        left = -relativeLeft,
                                        top = -relativeTop,
                                    )
                                }) {
                                    drawLayer(backdropLayer)
                                }
                            }
                        }
                    }

                    // Frosted glass body tint + upper curved dome sheen + crisp double specular rim
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(glassTintBrush)
                            .border(width = 1.5.dp, brush = outerRimBrush, shape = capsuleShape)
                            .padding(1.5.dp)
                            .border(width = 0.75.dp, color = innerGrooveColor, shape = RoundedCornerShape(34.dp)),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Delicate upper specular reflection arc across the glass dock
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (isDark) 0.16f else 0.55f),
                                        Color.Transparent,
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.42f,
                                ),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                            )
                        }
                    }
                }
            }

            // Unclipped interactive tab slots + expanding optical liquid droplet
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                val safeCount = items.size.coerceAtLeast(1)
                val safeIndex = selectedIndex.coerceIn(0, safeCount - 1)
                val itemWidth = maxWidth / safeCount
                val itemWidthPx = with(density) { itemWidth.toPx() }.coerceAtLeast(1f)
                val maxOffsetPx = itemWidthPx * (safeCount - 1)

                val animatedOffsetPx by animateFloatAsState(
                    targetValue = if (isDragging) dragOffsetPx else itemWidthPx * safeIndex,
                    animationSpec = spring(
                        dampingRatio = if (isDragging) 1f else 0.70f,
                        stiffness = if (isDragging) Spring.StiffnessHigh else Spring.StiffnessMediumLow,
                    ),
                    label = "liquid_glass_lens_px",
                )
                val lensScaleX by animateFloatAsState(
                    targetValue = when {
                        isDragging -> 1.16f
                        isBarPressed || isTapPulsing -> 1.12f
                        else -> 1f
                    },
                    animationSpec = spring(dampingRatio = 0.54f, stiffness = Spring.StiffnessMedium),
                    label = "liquid_glass_lens_scale_x",
                )
                val lensScaleY by animateFloatAsState(
                    targetValue = when {
                        isDragging -> 1.22f
                        isBarPressed || isTapPulsing -> 1.16f
                        else -> 1f
                    },
                    animationSpec = spring(dampingRatio = 0.54f, stiffness = Spring.StiffnessMedium),
                    label = "liquid_glass_lens_scale_y",
                )
                val chromaticGlow by animateFloatAsState(
                    targetValue = if (isLensActive) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                    label = "liquid_glass_chromatic_blur",
                )

                val activeVisualIndex = if (isDragging) previewIndex.coerceIn(0, safeCount - 1) else safeIndex
                val lensShape = RoundedCornerShape(34.dp)
                val prismCyan = Color(0xFF7DD3FC)
                val prismRose = Color(0xFFF9A8D4)
                val prismPearl = Color(0xFFFEF08A)
                val prismViolet = Color(0xFFDDD6FE)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(safeCount, itemWidthPx, safeIndex) {
                            detectHorizontalDragGestures(
                                onDragStart = { startOffset ->
                                    isDragging = true
                                    val initial = (startOffset.x - itemWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                                    dragOffsetPx = initial
                                    previewIndex = (initial / itemWidthPx).roundToInt().coerceIn(0, safeCount - 1)
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    val nextPx = (dragOffsetPx + dragAmount).coerceIn(0f, maxOffsetPx)
                                    dragOffsetPx = nextPx
                                    val hovered = (nextPx / itemWidthPx).roundToInt().coerceIn(0, safeCount - 1)
                                    if (hovered != previewIndex) {
                                        previewIndex = hovered
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                },
                                onDragEnd = {
                                    val target = (dragOffsetPx / itemWidthPx).roundToInt().coerceIn(0, safeCount - 1)
                                    isDragging = false
                                    if (target != safeIndex) {
                                        onItemSelected(target)
                                    }
                                },
                                onDragCancel = {
                                    isDragging = false
                                    previewIndex = safeIndex
                                },
                            )
                        },
                ) {
                    // Delicate Chromatic Blur Dispersion Fringes (subtle RGB split when held/dragged)
                    if (chromaticGlow > 0.01f) {
                        val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(radius = 8.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                        } else {
                            Modifier
                        }
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (animatedOffsetPx - 4.dp.toPx() * chromaticGlow).roundToInt(),
                                        (-2.dp.toPx() * chromaticGlow).roundToInt(),
                                    )
                                }
                                .width(itemWidth)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = lensScaleX * 1.06f
                                    scaleY = lensScaleY * 1.08f
                                    alpha = chromaticGlow
                                    transformOrigin = TransformOrigin.Center
                                }
                                .then(blurModifier)
                                .border(
                                    width = 2.5.dp,
                                    color = prismCyan.copy(alpha = 0.34f * chromaticGlow),
                                    shape = lensShape,
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (animatedOffsetPx + 4.dp.toPx() * chromaticGlow).roundToInt(),
                                        (2.dp.toPx() * chromaticGlow).roundToInt(),
                                    )
                                }
                                .width(itemWidth)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = lensScaleX * 1.06f
                                    scaleY = lensScaleY * 1.08f
                                    alpha = chromaticGlow
                                    transformOrigin = TransformOrigin.Center
                                }
                                .then(blurModifier)
                                .border(
                                    width = 2.5.dp,
                                    color = prismRose.copy(alpha = 0.30f * chromaticGlow),
                                    shape = lensShape,
                                ),
                        )
                    }

                    // Sculpted iPhone Liquid Glass Active Pill (ONLY this droplet enlarges)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                            .width(itemWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = lensScaleX
                                scaleY = lensScaleY
                                transformOrigin = TransformOrigin.Center
                                shadowElevation = if (isLensActive) 12.dp.toPx() else (if (isDark) 4.dp.toPx() else 6.dp.toPx())
                                shape = lensShape
                                clip = false
                            }
                            .clip(lensShape)
                            .background(activeLensFill)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.24f * chromaticGlow),
                                        prismViolet.copy(alpha = 0.08f * chromaticGlow),
                                        prismPearl.copy(alpha = 0.06f * chromaticGlow),
                                        Color.White.copy(alpha = 0.14f * chromaticGlow),
                                    ),
                                ),
                            )
                            .border(
                                width = 1.4.dp,
                                brush = if (chromaticGlow > 0.05f) {
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.92f),
                                            prismCyan.copy(alpha = 0.56f * chromaticGlow),
                                            prismPearl.copy(alpha = 0.38f * chromaticGlow),
                                            prismRose.copy(alpha = 0.52f * chromaticGlow),
                                            Color.White.copy(alpha = 0.80f),
                                        ),
                                    )
                                } else {
                                    activeLensBorder
                                },
                                shape = lensShape,
                            ),
                    ) {
                        // Crisp curved dome highlight + delicate lower bounce reflection inside the pill
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = (if (isDark) 0.22f else 0.65f) + 0.16f * chromaticGlow),
                                        Color.Transparent,
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.44f,
                                ),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                            )
                            if (chromaticGlow > 0.01f) {
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            prismCyan.copy(alpha = 0.42f * chromaticGlow),
                                            Color.White.copy(alpha = 0.56f * chromaticGlow),
                                            prismRose.copy(alpha = 0.38f * chromaticGlow),
                                            Color.Transparent,
                                        ),
                                    ),
                                    topLeft = Offset(size.width * 0.18f, size.height - 2.8.dp.toPx()),
                                    size = Size(
                                        size.width * 0.64f,
                                        1.8.dp.toPx(),
                                    ),
                                    cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        items.forEachIndexed { index, item ->
                            val selected = index == activeVisualIndex
                            val tint by animateColorAsState(
                                targetValue = when {
                                    selected && isDark -> Color.White
                                    selected && !isDark -> MaterialTheme.colorScheme.primary
                                    isDark -> Color.White.copy(alpha = 0.64f)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                label = "liquid_glass_item_tint",
                            )
                            val iconScale by animateFloatAsState(
                                targetValue = when {
                                    selected && isLensActive -> 1.12f
                                    selected -> 1.05f
                                    else -> 1f
                                },
                                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
                                label = "liquid_glass_icon_scale",
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(capsuleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Tab,
                                        onClick = {
                                            tapPulseCount += 1
                                            onItemSelected(index)
                                        },
                                    )
                                    .testTag("nav_${item.route}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                )
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = tint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Real-time translucent Liquid Glass container (frosted optical backdrop blur,
 * see-through tint, upper specular sheen, and beveled glass rim).
 */
@Composable
fun LiquidGlassContainer(
    shape: Shape,
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    glassLayer: Int = 0,
    backdropLayer: GraphicsLayer? = null,
    backdropOffsetInRoot: Offset = Offset.Zero,
    blurRadius: Dp = 24.dp,
    elevation: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val density = LocalDensity.current
    var containerOffsetInRoot by remember { mutableStateOf(Offset.Zero) }
    val unifiedGlassActive = LocalUnifiedGlassActive.current

    val glassTintBrush = remember(isDark, backdropLayer != null) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF141414).copy(alpha = if (backdropLayer != null) 0.44f else 0.86f),
                    Color(0xFF040404).copy(alpha = if (backdropLayer != null) 0.56f else 0.92f),
                ),
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (backdropLayer != null) 0.58f else 0.90f),
                    Color(0xFFF3F1F8).copy(alpha = if (backdropLayer != null) 0.48f else 0.86f),
                ),
            )
        }
    }

    val rimBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.52f),
                    Color.White.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.30f),
                ),
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFD2CCE0).copy(alpha = 0.85f),
                    Color(0xFFC1B9D1).copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.92f),
                ),
            )
        }
    }

    val ambientShadow = if (isDark) Color.Black.copy(alpha = 0.72f) else Color.Black.copy(alpha = 0.16f)
    val regions = LocalLiquidGlassRegions.current
    val containerRegionKey = remember { Any() }
    DisposableEffect(regions) {
        onDispose { regions?.remove(containerRegionKey) }
    }

    val shellModifier = if (unifiedGlassActive) {
        modifier
            .onGloballyPositioned { coords ->
                containerOffsetInRoot = coords.positionInRoot()
                val bounds = coords.boundsInRoot()
                val radiusPx = cornerRadius?.let { with(density) { it.toPx() } } ?: (bounds.height / 2f)
                regions?.set(
                    containerRegionKey,
                    LiquidGlassRegion(
                        rect = bounds,
                        cornerRadiusPx = radiusPx,
                        layer = glassLayer,
                    ),
                )
            }
            .clip(shape)
    } else {
        modifier
            .onGloballyPositioned { coords ->
                containerOffsetInRoot = coords.positionInRoot()
                val bounds = coords.boundsInRoot()
                val radiusPx = cornerRadius?.let { with(density) { it.toPx() } } ?: (bounds.height / 2f)
                regions?.set(
                    containerRegionKey,
                    LiquidGlassRegion(
                        rect = bounds,
                        cornerRadiusPx = radiusPx,
                        layer = glassLayer,
                    ),
                )
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = ambientShadow,
                spotColor = ambientShadow,
                clip = false,
            )
            .clip(shape)
    }

    Box(modifier = shellModifier) {
        if (!unifiedGlassActive) {
            if (backdropLayer != null) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur(
                                    radius = blurRadius,
                                    edgeTreatment = BlurredEdgeTreatment.Rectangle,
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    if (backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                        val relX = containerOffsetInRoot.x - backdropOffsetInRoot.x
                        val relY = containerOffsetInRoot.y - backdropOffsetInRoot.y
                        withTransform({
                            translate(left = -relX, top = -relY)
                        }) {
                            drawLayer(backdropLayer)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(glassTintBrush)
                    .border(width = 1.25.dp, brush = rimBrush, shape = shape),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.14f else 0.45f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.36f,
                        ),
                    )
                }
            }
        }

        content()
    }
}

enum class EdgeBlurPosition {
    TOP,
    BOTTOM,
}

/**
 * Progressive optical blur + atmospheric fade strip for the top & bottom viewport edges so
 * scrolled content melts softly instead of clipping rigidly.
 */
@Composable
fun ScrollEdgeBlurOverlay(
    position: EdgeBlurPosition,
    height: Dp,
    backdropLayer: GraphicsLayer,
    backdropOffsetInRoot: Offset,
    modifier: Modifier = Modifier,
) {
    val bgColor = MaterialTheme.colorScheme.background
    val isDark = bgColor.luminance() < 0.5f
    var overlayOffsetInRoot by remember { mutableStateOf(Offset.Zero) }

    val maskBrush = remember(position) {
        if (position == EdgeBlurPosition.TOP) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Black,
                    0.48f to Color.Black.copy(alpha = 0.92f),
                    0.78f to Color.Black.copy(alpha = 0.46f),
                    1.0f to Color.Transparent,
                ),
            )
        } else {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.22f to Color.Black.copy(alpha = 0.46f),
                    0.52f to Color.Black.copy(alpha = 0.92f),
                    1.0f to Color.Black,
                ),
            )
        }
    }

    val veilBrush = remember(position, bgColor, isDark) {
        val peakAlpha = if (isDark) 0.84f else 0.86f
        val midAlpha = if (isDark) 0.44f else 0.46f
        if (position == EdgeBlurPosition.TOP) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to bgColor.copy(alpha = peakAlpha),
                    0.50f to bgColor.copy(alpha = midAlpha),
                    1.0f to Color.Transparent,
                ),
            )
        } else {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.50f to bgColor.copy(alpha = midAlpha),
                    1.0f to bgColor.copy(alpha = peakAlpha),
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .onGloballyPositioned { coords ->
                overlayOffsetInRoot = coords.positionInRoot()
            }
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = maskBrush,
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(
                            radius = 36.dp,
                            edgeTreatment = BlurredEdgeTreatment.Rectangle,
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            if (backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                val relX = overlayOffsetInRoot.x - backdropOffsetInRoot.x
                val relY = overlayOffsetInRoot.y - backdropOffsetInRoot.y
                withTransform({
                    translate(left = -relX, top = -relY)
                }) {
                    drawLayer(backdropLayer)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(veilBrush),
        )
    }
}

private const val LIQUID_GLASS_METABALL_AGSL = """
uniform shader content;
uniform float2 uResolution;
uniform float4 uBgColor;
uniform float uIsDark;
uniform float uScrimAlpha;
uniform float uDrawCursor;
uniform float2 uCursorPos;
uniform float uCursorRadius;
uniform float uCursorActive;
uniform float uBoxCount;
uniform float4 uBox0;
uniform float uRad0;
uniform float4 uBox1;
uniform float uRad1;
uniform float4 uBox2;
uniform float uRad2;

float sdRoundedBox(float2 p, float4 rect, float r) {
    float2 center = 0.5 * (rect.xy + rect.zw);
    float2 halfSize = max(0.5 * (rect.zw - rect.xy), float2(1.0));
    float cr = min(r, min(halfSize.x, halfSize.y));
    float2 q = abs(p - center) - (halfSize - float2(cr));
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - cr;
}

float smin(float a, float b, float k) {
    float h = clamp(0.5 + 0.5 * (b - a) / max(k, 0.001), 0.0, 1.0);
    return mix(b, a, h) - k * h * (1.0 - h);
}

float evalGlassSdf(float2 p) {
    float d = 100000.0;
    float k = uCursorRadius * mix(1.18, 1.38, uCursorActive);
    float dCursor = length(p - uCursorPos) - uCursorRadius;

    if (uBoxCount > 0.5) {
        float d0 = sdRoundedBox(p, uBox0, uRad0);
        d = min(d, uDrawCursor > 0.5 ? smin(d0, dCursor, k) : d0);
    }
    if (uBoxCount > 1.5) {
        float d1 = sdRoundedBox(p, uBox1, uRad1);
        d = min(d, uDrawCursor > 0.5 ? smin(d1, dCursor, k) : d1);
    }
    if (uBoxCount > 2.5) {
        float d2 = sdRoundedBox(p, uBox2, uRad2);
        d = min(d, uDrawCursor > 0.5 ? smin(d2, dCursor, k) : d2);
    }
    if (uDrawCursor > 0.5) {
        d = min(d, dCursor);
    }
    return d;
}

float2 evalNormal(float2 p) {
    float e = 1.5;
    float dx = evalGlassSdf(p + float2(e, 0.0)) - evalGlassSdf(p - float2(e, 0.0));
    float dy = evalGlassSdf(p + float2(0.0, e)) - evalGlassSdf(p - float2(0.0, e));
    float2 g = float2(dx, dy);
    float len = length(g);
    return len > 0.0001 ? g / len : float2(0.0, -1.0);
}

float3 sampleBackdrop(float2 uv) {
    float2 safeUv = clamp(uv, float2(1.0), max(uResolution - float2(1.0), float2(2.0)));
    half4 c = content.eval(safeUv);
    float3 base = uBgColor.rgb * (1.0 - float(c.a)) + float3(c.rgb);
    return base * (1.0 - uScrimAlpha);
}

half4 main(float2 fragCoord) {
    float d = evalGlassSdf(fragCoord);
    float shadowWidth = mix(18.0, 26.0, uIsDark);
    if (d > shadowWidth) {
        return half4(0.0, 0.0, 0.0, 0.0);
    }

    float shadowFactor = clamp(1.0 - max(d, 0.0) / shadowWidth, 0.0, 1.0);
    float shadowAlpha = pow(shadowFactor, 2.2) * mix(0.18, 0.54, uIsDark);
    half4 shadowOut = half4(0.0, 0.0, 0.0, half(shadowAlpha));

    float edgeAlpha = smoothstep(1.25, -1.0, d);
    if (edgeAlpha <= 0.002) {
        return shadowOut;
    }

    float2 normal = evalNormal(fragCoord);
    float rimBand = smoothstep(-28.0, 0.0, d);
    float lensBend = pow(rimBand, 1.65) * 15.0;

    float2 toCursor = fragCoord - uCursorPos;
    float cDist = length(toCursor);
    float insideCursor = smoothstep(uCursorRadius * 1.15, 0.0, cDist);
    float2 cursorMagnify = uDrawCursor > 0.5 ? (-toCursor * 0.16 * insideCursor) : float2(0.0);

    float2 baseUv = fragCoord - normal * lensBend + cursorMagnify;

    float dispersion = pow(rimBand, 1.85) * mix(4.6, 7.6, uCursorActive);
    float2 dispVec = normal * dispersion;

    float blurStep = 3.2;
    float3 colR = 0.40 * sampleBackdrop(baseUv + dispVec)
                + 0.15 * sampleBackdrop(baseUv + dispVec + float2(blurStep, blurStep))
                + 0.15 * sampleBackdrop(baseUv + dispVec + float2(-blurStep, blurStep))
                + 0.15 * sampleBackdrop(baseUv + dispVec + float2(blurStep, -blurStep))
                + 0.15 * sampleBackdrop(baseUv + dispVec + float2(-blurStep, -blurStep));

    float3 colG = 0.40 * sampleBackdrop(baseUv)
                + 0.15 * sampleBackdrop(baseUv + float2(blurStep, blurStep))
                + 0.15 * sampleBackdrop(baseUv + float2(-blurStep, blurStep))
                + 0.15 * sampleBackdrop(baseUv + float2(blurStep, -blurStep))
                + 0.15 * sampleBackdrop(baseUv + float2(-blurStep, -blurStep));

    float3 colB = 0.40 * sampleBackdrop(baseUv - dispVec)
                + 0.15 * sampleBackdrop(baseUv - dispVec + float2(blurStep, blurStep))
                + 0.15 * sampleBackdrop(baseUv - dispVec + float2(-blurStep, blurStep))
                + 0.15 * sampleBackdrop(baseUv - dispVec + float2(blurStep, -blurStep))
                + 0.15 * sampleBackdrop(baseUv - dispVec + float2(-blurStep, -blurStep));

    float3 refracted = float3(colR.r, colG.g, colB.b);

    float3 tintDark = float3(0.090, 0.096, 0.118);
    float3 tintLight = float3(0.955, 0.950, 0.985);
    float cursorClear = uDrawCursor > 0.5 ? smoothstep(uCursorRadius + 16.0, uCursorRadius - 4.0, cDist) : 0.0;
    float tintWeight = mix(mix(0.42, 0.48, uIsDark), mix(0.18, 0.28, uIsDark), cursorClear);
    float3 frosted = mix(refracted, mix(tintLight, tintDark, uIsDark), tintWeight);

    // Subtle internal optical lens shimmer when cursor glides inside a pill
    float innerHalo = uDrawCursor > 0.5
        ? smoothstep(4.2, 0.0, abs(cDist - uCursorRadius * 0.88)) * 0.14 * (0.65 + 0.35 * uCursorActive)
        : 0.0;
    frosted += float3(innerHalo);

    float outerRim = smoothstep(-5.5, -0.4, d);
    float thinCrispRim = smoothstep(-2.4, -0.2, d);
    float lightDot = dot(normal, normalize(float2(-0.38, -0.92)));
    float directional = clamp(0.55 + 0.45 * lightDot, 0.18, 1.0);

    float anglePhase = atan(normal.y, normal.x);
    float3 prismTint = float3(
        0.56 + 0.44 * sin(anglePhase * 2.0 + 0.4),
        0.70 + 0.30 * sin(anglePhase * 2.0 + 2.5),
        0.88 + 0.12 * sin(anglePhase * 2.0 + 4.4)
    );

    float3 rimGlow = mix(prismTint, float3(1.0), 0.46) * outerRim * (0.36 + 0.28 * directional);
    float3 crispHighlight = float3(1.0) * thinCrispRim * mix(0.62, 0.52, uIsDark) * directional;
    float domeShine = smoothstep(-16.0, -3.0, d) * clamp(-normal.y, 0.0, 1.0) * mix(0.24, 0.15, uIsDark);

    float3 finalRgb = clamp(frosted + rimGlow + crispHighlight + float3(domeShine), 0.0, 1.0);
    half4 glassOut = half4(half3(finalRgb), 1.0);

    return mix(shadowOut, glassOut, half(edgeAlpha));
}
"""

/**
 * Unified GPU 2D-SDF Liquid Glass shell & cursor overlay (API 33+).
 * Renders registered Liquid Glass containers in [targetLayer], the persistent circular cursor,
 * and smooth stretching metaball meniscus bridges whenever the droplet touches or pulls away.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun UnifiedLiquidGlassOverlay(
    targetLayer: Int,
    drawCursor: Boolean,
    cursorPosition: Offset,
    isPressed: Boolean,
    isDragging: Boolean,
    pulseCount: Int,
    backdropLayer: GraphicsLayer?,
    backdropOffsetInRoot: Offset,
    scrimAlpha: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val bgColor = MaterialTheme.colorScheme.background
    val isDark = bgColor.luminance() < 0.5f
    val density = LocalDensity.current
    val regions = LocalLiquidGlassRegions.current
    val baseRadiusPx = with(density) { 20.dp.toPx() }

    var isTapHolding by remember { mutableStateOf(false) }
    LaunchedEffect(pulseCount, isPressed) {
        if (pulseCount > 0) {
            isTapHolding = true
            if (!isPressed) {
                delay(150L)
                isTapHolding = false
            }
        }
    }
    val isActive = isPressed || isDragging || isTapHolding

    val cursorScale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.24f
            isPressed || isTapHolding -> 1.15f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.54f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "unified_cursor_scale",
    )
    val cursorActiveAnim by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "unified_cursor_active",
    )

    val shader = remember { RuntimeShader(LIQUID_GLASS_METABALL_AGSL) }
    var overlayOffsetInRoot by remember { mutableStateOf(Offset.Zero) }
    var overlaySize by remember { mutableStateOf(IntSize.Zero) }
    var renderedCursor by remember { mutableStateOf(Offset.Unspecified) }

    val latestCursorInput by rememberUpdatedState(cursorPosition)
    val latestOverlaySize by rememberUpdatedState(overlaySize)
    val latestOverlayOffset by rememberUpdatedState(overlayOffsetInRoot)
    val latestDragging by rememberUpdatedState(isDragging)

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                val size = latestOverlaySize
                if (size.width <= 0 || size.height <= 0) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val input = latestCursorInput
                val target = if (input == Offset.Unspecified) {
                    Offset(size.width * 0.5f, size.height * 0.56f)
                } else {
                    input - latestOverlayOffset
                }

                if (renderedCursor == Offset.Unspecified) {
                    renderedCursor = target
                    lastNanos = frameNanos
                    return@withFrameNanos
                }

                val dt = if (lastNanos == 0L) 0.016f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = frameNanos

                val diff = target - renderedCursor
                val dist = diff.getDistance()
                if (dist <= 0.35f) {
                    if (renderedCursor != target) {
                        renderedCursor = target
                    }
                } else {
                    val speed = if (latestDragging) 44f else 15f
                    val factor = 1f - exp(-speed * dt)
                    renderedCursor += diff * factor
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                overlayOffsetInRoot = coords.positionInRoot()
                overlaySize = coords.size
            }
            .graphicsLayer {
                val width = size.width.coerceAtLeast(1f)
                val height = size.height.coerceAtLeast(1f)
                val resolvedCursor = if (renderedCursor != Offset.Unspecified) {
                    renderedCursor
                } else if (cursorPosition == Offset.Unspecified) {
                    Offset(width * 0.5f, height * 0.56f)
                } else {
                    cursorPosition - overlayOffsetInRoot
                }
                val layerRegions = regions?.values
                    ?.filter { it.layer == targetLayer && it.rect.width > 1f && it.rect.height > 1f }
                    .orEmpty()

                shader.setFloatUniform("uResolution", width, height)
                shader.setFloatUniform("uBgColor", bgColor.red, bgColor.green, bgColor.blue, 1f)
                shader.setFloatUniform("uIsDark", if (isDark) 1f else 0f)
                shader.setFloatUniform("uScrimAlpha", scrimAlpha)
                shader.setFloatUniform("uDrawCursor", if (drawCursor) 1f else 0f)
                shader.setFloatUniform("uCursorPos", resolvedCursor.x, resolvedCursor.y)
                shader.setFloatUniform("uCursorRadius", baseRadiusPx * cursorScale)
                shader.setFloatUniform("uCursorActive", cursorActiveAnim)
                shader.setFloatUniform("uBoxCount", min(layerRegions.size, 3).toFloat())

                fun setBox(index: Int, name: String, radName: String) {
                    val r = layerRegions.getOrNull(index)
                    if (r != null) {
                        val localRect = r.rect.translate(-overlayOffsetInRoot.x, -overlayOffsetInRoot.y)
                        shader.setFloatUniform(name, localRect.left, localRect.top, localRect.right, localRect.bottom)
                        shader.setFloatUniform(radName, r.cornerRadiusPx)
                    } else {
                        shader.setFloatUniform(name, -10000f, -10000f, -9990f, -9990f)
                        shader.setFloatUniform(radName, 0f)
                    }
                }
                setBox(0, "uBox0", "uRad0")
                setBox(1, "uBox1", "uRad1")
                setBox(2, "uBox2", "uRad2")

                renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
                    .asComposeRenderEffect()
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Color.Transparent)
            if (backdropLayer != null && backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                val relX = overlayOffsetInRoot.x - backdropOffsetInRoot.x
                val relY = overlayOffsetInRoot.y - backdropOffsetInRoot.y
                withTransform({
                    translate(left = -relX, top = -relY)
                }) {
                    drawLayer(backdropLayer)
                }
            }
        }
    }
}

/**
 * Fallback circular Liquid Glass touch cursor with geometric metaball meniscus bridge for API < 33.
 * Keeps the circular droplet visibly intact while stretching a smooth liquid neck to adjacent UI.
 */
@Composable
fun LiquidGlassTouchCursorOverlay(
    cursorPosition: Offset,
    isPressed: Boolean,
    isDragging: Boolean,
    pulseCount: Int,
    backdropLayer: GraphicsLayer?,
    backdropOffsetInRoot: Offset,
    targetLayer: Int = 0,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val density = LocalDensity.current
    val regions = LocalLiquidGlassRegions.current
    val baseSize = 40.dp
    val baseSizePx = with(density) { baseSize.toPx() }
    val baseRadiusPx = baseSizePx / 2f

    var isTapHolding by remember { mutableStateOf(false) }

    LaunchedEffect(pulseCount, isPressed) {
        if (pulseCount > 0) {
            isTapHolding = true
            if (!isPressed) {
                delay(150L)
                isTapHolding = false
            }
        }
    }

    val isActive = isPressed || isDragging || isTapHolding

    val cursorScale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.24f
            isPressed || isTapHolding -> 1.15f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.54f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "touch_cursor_scale",
    )

    val chromaticIntensity by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.45f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "touch_cursor_chromatic",
    )

    val prismCyan = Color(0xFF7DD3FC)
    val prismRose = Color(0xFFF9A8D4)
    val prismPearl = Color(0xFFFEF08A)
    val prismViolet = Color(0xFFDDD6FE)

    val lensFill = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.24f),
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.04f),
                    Color.White.copy(alpha = 0.16f),
                ),
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.84f),
                    Color.White.copy(alpha = 0.42f),
                    Color(0xFFECEBF2).copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.68f),
                ),
            )
        }
    }

    val lensRimBrush = remember(isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.94f else 1f),
                prismCyan.copy(alpha = 0.64f),
                prismPearl.copy(alpha = 0.42f),
                prismRose.copy(alpha = 0.58f),
                Color.White.copy(alpha = if (isDark) 0.82f else 0.95f),
            ),
        )
    }

    val ambientShadow = if (isDark) Color.Black.copy(alpha = 0.72f) else Color.Black.copy(alpha = 0.18f)
    val blurChromaticMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = 6.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
    } else {
        Modifier
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val targetPos = if (cursorPosition == Offset.Unspecified) {
            Offset(widthPx * 0.5f, heightPx * 0.56f)
        } else {
            cursorPosition
        }
        var renderedPos by remember { mutableStateOf(Offset.Unspecified) }
        val latestTargetPos by rememberUpdatedState(targetPos)
        val latestBoundsValid by rememberUpdatedState(widthPx > 0f && heightPx > 0f)
        val latestDragging by rememberUpdatedState(isDragging)

        LaunchedEffect(Unit) {
            var lastNanos = 0L
            while (isActive) {
                withFrameNanos { frameNanos ->
                    if (!latestBoundsValid) {
                        lastNanos = frameNanos
                        return@withFrameNanos
                    }
                    val target = latestTargetPos
                    if (renderedPos == Offset.Unspecified) {
                        renderedPos = target
                        lastNanos = frameNanos
                        return@withFrameNanos
                    }

                    val dt = if (lastNanos == 0L) 0.016f
                    else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                    lastNanos = frameNanos

                    val diff = target - renderedPos
                    val dist = diff.getDistance()
                    if (dist <= 0.35f) {
                        if (renderedPos != target) {
                            renderedPos = target
                        }
                    } else {
                        val speed = if (latestDragging) 44f else 15f
                        val factor = 1f - exp(-speed * dt)
                        renderedPos += diff * factor
                    }
                }
            }
        }

        val resolvedPos = if (renderedPos != Offset.Unspecified) renderedPos else targetPos

        val liveRadius = baseRadiusPx * cursorScale
        val activeLayerRegions = regions?.values?.filter { it.layer == targetLayer }.orEmpty()

        // Geometric liquid bridge connecting circle to adjacent glass edges
        Canvas(modifier = Modifier.fillMaxSize()) {
            activeLayerRegions.forEach { region ->
                drawMetaballBridge(
                    cursorCenter = resolvedPos,
                    cursorRadius = liveRadius,
                    region = region,
                    isDark = isDark,
                    prismCyan = prismCyan,
                    prismRose = prismRose,
                )
            }
        }

        // Persistent circular Liquid Glass droplet
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (resolvedPos.x - baseRadiusPx - 2.4.dp.toPx()).roundToInt(),
                        (resolvedPos.y - baseRadiusPx - 1.4.dp.toPx()).roundToInt(),
                    )
                }
                .size(baseSize)
                .graphicsLayer {
                    scaleX = cursorScale * 1.07f
                    scaleY = cursorScale * 1.07f
                    alpha = chromaticIntensity
                    transformOrigin = TransformOrigin.Center
                }
                .then(blurChromaticMod)
                .border(
                    width = 1.8.dp,
                    color = prismCyan.copy(alpha = 0.36f),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (resolvedPos.x - baseRadiusPx + 2.4.dp.toPx()).roundToInt(),
                        (resolvedPos.y - baseRadiusPx + 1.4.dp.toPx()).roundToInt(),
                    )
                }
                .size(baseSize)
                .graphicsLayer {
                    scaleX = cursorScale * 1.07f
                    scaleY = cursorScale * 1.07f
                    alpha = chromaticIntensity
                    transformOrigin = TransformOrigin.Center
                }
                .then(blurChromaticMod)
                .border(
                    width = 1.8.dp,
                    color = prismRose.copy(alpha = 0.32f),
                    shape = CircleShape,
                ),
        )

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (resolvedPos.x - baseRadiusPx).roundToInt(),
                        (resolvedPos.y - baseRadiusPx).roundToInt(),
                    )
                }
                .size(baseSize)
                .graphicsLayer {
                    scaleX = cursorScale
                    scaleY = cursorScale
                    transformOrigin = TransformOrigin.Center
                    shadowElevation = 11.dp.toPx()
                    shape = CircleShape
                    clip = false
                }
                .shadow(
                    elevation = 11.dp,
                    shape = CircleShape,
                    ambientColor = ambientShadow,
                    spotColor = ambientShadow,
                    clip = false,
                )
                .clip(CircleShape),
        ) {
            if (backdropLayer != null) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur(
                                    radius = 1.4.dp,
                                    edgeTreatment = BlurredEdgeTreatment.Rectangle,
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    if (backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                        val relX = (resolvedPos.x - baseRadiusPx) - backdropOffsetInRoot.x
                        val relY = (resolvedPos.y - baseRadiusPx) - backdropOffsetInRoot.y
                        withTransform({
                            scale(
                                scaleX = 1.20f,
                                scaleY = 1.20f,
                                pivot = Offset(size.width / 2f, size.height / 2f),
                            )
                            translate(left = -relX, top = -relY)
                        }) {
                            drawLayer(backdropLayer)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(lensFill)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.20f),
                                prismViolet.copy(alpha = 0.08f),
                                prismPearl.copy(alpha = 0.06f),
                                Color.White.copy(alpha = 0.14f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.25.dp,
                        brush = lensRimBrush,
                        shape = CircleShape,
                    ),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.36f else 0.72f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.46f,
                        ),
                        topLeft = Offset(size.width * 0.16f, size.height * 0.06f),
                        size = Size(size.width * 0.68f, size.height * 0.38f),
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                prismCyan.copy(alpha = 0.48f * chromaticIntensity),
                                Color.White.copy(alpha = 0.62f * chromaticIntensity),
                                prismRose.copy(alpha = 0.42f * chromaticIntensity),
                                Color.Transparent,
                            ),
                        ),
                        topLeft = Offset(size.width * 0.24f, size.height - 2.4.dp.toPx()),
                        size = Size(size.width * 0.52f, 1.4.dp.toPx()),
                        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawMetaballBridge(
    cursorCenter: Offset,
    cursorRadius: Float,
    region: LiquidGlassRegion,
    isDark: Boolean,
    prismCyan: Color,
    prismRose: Color,
) {
    val rect = region.rect
    if (rect.width <= 1f || rect.height <= 1f) return

    val cr = min(region.cornerRadiusPx, min(rect.width, rect.height) / 2f).coerceAtLeast(1f)
    val innerLeft = rect.left + cr
    val innerRight = rect.right - cr
    val innerTop = rect.top + cr
    val innerBottom = rect.bottom - cr

    val clampedX = cursorCenter.x.coerceIn(innerLeft, innerRight)
    val clampedY = cursorCenter.y.coerceIn(innerTop, innerBottom)
    val nearestCore = Offset(clampedX, clampedY)

    val dx = cursorCenter.x - nearestCore.x
    val dy = cursorCenter.y - nearestCore.y
    val distBetweenCores = hypot(dx, dy)
    val gap = distBetweenCores - cr - cursorRadius
    val maxReach = cursorRadius * 1.45f
    if (gap > maxReach || distBetweenCores <= 0.001f) return

    val r1 = cursorRadius
    val r2 = cr * 0.92f
    val u1: Float
    val u2: Float
    if (distBetweenCores < r1 + r2) {
        u1 = acos(((r1 * r1 + distBetweenCores * distBetweenCores - r2 * r2) / (2f * r1 * distBetweenCores)).coerceIn(-1f, 1f))
        u2 = acos(((r2 * r2 + distBetweenCores * distBetweenCores - r1 * r1) / (2f * r2 * distBetweenCores)).coerceIn(-1f, 1f))
    } else {
        u1 = 0f
        u2 = 0f
    }

    val angle = atan2(nearestCore.y - cursorCenter.y, nearestCore.x - cursorCenter.x)
    val v = 0.56f
    val maxSpread = acos(((r1 - r2) / distBetweenCores).coerceIn(-1f, 1f))
    val angle1a = angle + u1 + (maxSpread - u1) * v
    val angle1b = angle - u1 - (maxSpread - u1) * v
    val angle2a = angle + Math.PI.toFloat() - u2 - (Math.PI.toFloat() - u2 - maxSpread) * v
    val angle2b = angle - Math.PI.toFloat() + u2 + (Math.PI.toFloat() - u2 - maxSpread) * v

    val p1a = cursorCenter + Offset(cos(angle1a) * r1, sin(angle1a) * r1)
    val p1b = cursorCenter + Offset(cos(angle1b) * r1, sin(angle1b) * r1)
    val p2a = nearestCore + Offset(cos(angle2a) * r2, sin(angle2a) * r2)
    val p2b = nearestCore + Offset(cos(angle2b) * r2, sin(angle2b) * r2)

    val handleLen = (distBetweenCores * 0.48f).coerceAtMost((r1 + r2) * 0.95f)
    val bridgePath = Path().apply {
        moveTo(p1a.x, p1a.y)
        val c1a = p1a + Offset(cos(angle1a - (Math.PI.toFloat() / 2f)) * handleLen * 0.5f, sin(angle1a - (Math.PI.toFloat() / 2f)) * handleLen * 0.5f)
        val c2a = p2a + Offset(cos(angle2a + (Math.PI.toFloat() / 2f)) * handleLen * 0.5f, sin(angle2a + (Math.PI.toFloat() / 2f)) * handleLen * 0.5f)
        cubicTo(c1a.x, c1a.y, c2a.x, c2a.y, p2a.x, p2a.y)
        lineTo(p2b.x, p2b.y)
        val c2b = p2b + Offset(cos(angle2b - (Math.PI.toFloat() / 2f)) * handleLen * 0.5f, sin(angle2b - (Math.PI.toFloat() / 2f)) * handleLen * 0.5f)
        val c1b = p1b + Offset(cos(angle1b + (Math.PI.toFloat() / 2f)) * handleLen * 0.5f, sin(angle1b + (Math.PI.toFloat() / 2f)) * handleLen * 0.5f)
        cubicTo(c2b.x, c2b.y, c1b.x, c1b.y, p1b.x, p1b.y)
        close()
    }

    val stretchFade = (1f - (max(gap, 0f) / maxReach)).coerceIn(0f, 1f)
    val fillAlpha = stretchFade * (if (isDark) 0.28f else 0.58f)
    drawPath(
        path = bridgePath,
        color = (if (isDark) Color(0xFF1A1B20) else Color.White).copy(alpha = fillAlpha),
    )
    drawPath(
        path = bridgePath,
        brush = Brush.linearGradient(
            colors = listOf(
                prismCyan.copy(alpha = 0.45f * stretchFade),
                Color.White.copy(alpha = 0.65f * stretchFade),
                prismRose.copy(alpha = 0.42f * stretchFade),
            ),
        ),
        style = Stroke(width = 1.25.dp.toPx()),
    )
}


