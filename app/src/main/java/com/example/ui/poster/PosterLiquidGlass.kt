package com.example.ui.poster

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.isActive
import kotlin.math.exp
import kotlin.math.roundToInt

private val PosterPrismCyan = Color(0xFF7DD3FC)
private val PosterPrismRose = Color(0xFFF9A8D4)
private val PosterPrismPearl = Color(0xFFFEF08A)
private val PosterPrismViolet = Color(0xFFDDD6FE)

/**
 * Translucent sculpted Liquid Glass dock container used behind Poster filter controls.
 * Renders a soft blurred backdrop refraction (API 31+), subtle prismatic rim bevel,
 * upper curved dome sheen, and optional gliding liquid droplet shimmer on touch/drag.
 */
@Composable
internal fun PosterLiquidGlassDock(
    accentColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    backdropLayer: GraphicsLayer? = null,
    backdropOffsetInRoot: Offset = Offset.Zero,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    var dockOffsetInRoot by remember { mutableStateOf(Offset.Zero) }
    var pointerTarget by remember { mutableStateOf(Offset.Unspecified) }
    var pointerRendered by remember { mutableStateOf(Offset.Unspecified) }
    var isTouching by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (coroutineContext.isActive) {
            withFrameNanos { frameNanos ->
                val target = pointerTarget
                val current = pointerRendered
                if (target == Offset.Unspecified) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                if (current == Offset.Unspecified) {
                    pointerRendered = target
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = if (lastNanos == 0L) 0.016f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = frameNanos
                val diff = target - current
                val dist = diff.getDistance()
                if (dist <= 0.35f) {
                    if (current != target) pointerRendered = target
                } else {
                    val speed = if (isTouching) 30f else 12f
                    val factor = 1f - exp(-speed * dt)
                    pointerRendered = current + diff * factor
                }
            }
        }
    }

    val touchGlow by animateFloatAsState(
        targetValue = if (isTouching) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "poster_dock_glow",
    )

    val rimBrush = remember(accentColor) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.44f),
                PosterPrismCyan.copy(alpha = 0.24f),
                accentColor.copy(alpha = 0.22f),
                PosterPrismRose.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.28f),
            ),
        )
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { dockOffsetInRoot = it.positionInRoot() }
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.65f),
                spotColor = Color.Black.copy(alpha = 0.65f),
                clip = false,
            )
            .clip(shape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var activeId: PointerId? = null
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val tracked = activeId?.let { id ->
                            event.changes.firstOrNull { it.id == id && it.pressed }
                        } ?: event.changes.firstOrNull { it.pressed }

                        if (tracked != null) {
                            activeId = tracked.id
                            isTouching = true
                            pointerTarget = tracked.position
                        } else {
                            activeId = null
                            isTouching = false
                        }
                    }
                }
            },
    ) {
        // Real-time blurred backdrop refraction from the poster preview / skin grid
        if (backdropLayer != null) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(radius = 22.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                if (backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                    val relX = dockOffsetInRoot.x - backdropOffsetInRoot.x
                    val relY = dockOffsetInRoot.y - backdropOffsetInRoot.y
                    withTransform({
                        translate(left = -relX, top = -relY)
                    }) {
                        drawLayer(backdropLayer)
                    }
                }
            }
        }

        // Frosted liquid glass body tint + subtle specular dome + dynamic touch droplet light
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1B24).copy(alpha = if (backdropLayer != null) 0.72f else 0.90f),
                        Color(0xFF0B0B10).copy(alpha = if (backdropLayer != null) 0.80f else 0.94f),
                    ),
                ),
            )

            // Ambient accent glow inside the glass body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.2f, 0f),
                    radius = size.width * 0.65f,
                ),
                center = Offset(size.width * 0.2f, 0f),
                radius = size.width * 0.65f,
            )

            // Dynamic liquid light droplet following touch/drag inside the dock
            if (touchGlow > 0.01f && pointerRendered != Offset.Unspecified) {
                val radius = (size.height * 0.72f).coerceIn(58.dp.toPx(), 130.dp.toPx())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.20f * touchGlow),
                            PosterPrismCyan.copy(alpha = 0.13f * touchGlow),
                            accentColor.copy(alpha = 0.09f * touchGlow),
                            Color.Transparent,
                        ),
                        center = pointerRendered,
                        radius = radius,
                    ),
                    center = pointerRendered,
                    radius = radius,
                )
            }

            // Curved upper dome specular reflection
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = size.height * 0.36f,
                ),
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
            )
        }

        // Crisp double bevel specular rim
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(width = 1.25.dp, brush = rimBrush, shape = shape)
                .padding(1.25.dp)
                .border(
                    width = 0.75.dp,
                    color = Color.Black.copy(alpha = 0.38f),
                    shape = RoundedCornerShape((cornerRadius - 1.25.dp).coerceAtLeast(1.dp)),
                ),
        )

        content()
    }
}

/**
 * Recessed translucent liquid glass rail for a horizontal row of filter pills,
 * optionally tracking a selected item key so a sculpted liquid glass droplet capsule
 * smoothly glides & morphs behind the active choice.
 */
@Composable
internal fun PosterLiquidFilterRail(
    selectedKey: Any?,
    accentColor: Color,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 6.dp,
    pillHeight: Dp = 36.dp,
    content: @Composable (registerItem: (key: Any, leftPx: Float, widthPx: Float) -> Unit) -> Unit,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val itemBounds = remember { mutableStateMapOf<Any, Pair<Float, Float>>() }
    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var dropletTarget by remember { mutableStateOf(Offset.Unspecified) }
    var dropletRendered by remember { mutableStateOf(Offset.Unspecified) }
    var isDraggingRow by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (coroutineContext.isActive) {
            withFrameNanos { frameNanos ->
                val target = dropletTarget
                val current = dropletRendered
                if (target == Offset.Unspecified) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                if (current == Offset.Unspecified) {
                    dropletRendered = target
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = if (lastNanos == 0L) 0.016f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = frameNanos
                val diff = target - current
                val dist = diff.getDistance()
                if (dist <= 0.3f) {
                    if (current != target) dropletRendered = target
                } else {
                    val speed = if (isDraggingRow) 40f else 14f
                    val factor = 1f - exp(-speed * dt)
                    dropletRendered = current + diff * factor
                }
            }
        }
    }

    val activeBounds = selectedKey?.let { itemBounds[it] }
    val showSlider = activeBounds != null && activeBounds.second > 1f
    val sliderLeftPx by animateFloatAsState(
        targetValue = activeBounds?.first ?: 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "liquid_slider_left",
    )
    val sliderWidthPx by animateFloatAsState(
        targetValue = activeBounds?.second ?: 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "liquid_slider_width",
    )
    val sliderAlpha by animateFloatAsState(
        targetValue = if (showSlider) 1f else 0f,
        animationSpec = tween(180),
        label = "liquid_slider_alpha",
    )
    val dragGlow by animateFloatAsState(
        targetValue = if (isDraggingRow) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid_rail_drag_glow",
    )

    val railShape = CircleShape
    val registerItem: (Any, Float, Float) -> Unit = remember {
        { key, left, width ->
            val prev = itemBounds[key]
            if (prev == null || prev.first != left || prev.second != width) {
                itemBounds[key] = left to width
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(railShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        Color.Black.copy(alpha = 0.28f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.07f),
                        Color.White.copy(alpha = 0.16f),
                    ),
                ),
                shape = railShape,
            )
            .onSizeChanged { rowSize = it }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var activeId: PointerId? = null
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val tracked = activeId?.let { id ->
                            event.changes.firstOrNull { it.id == id && it.pressed }
                        } ?: event.changes.firstOrNull { it.pressed }
                        if (tracked != null) {
                            activeId = tracked.id
                            isDraggingRow = true
                            dropletTarget = tracked.position
                        } else {
                            activeId = null
                            isDraggingRow = false
                        }
                    }
                }
            }
            .drawBehind {
                // Soft liquid sheen following finger glide inside the filter rail
                if (dragGlow > 0.01f && dropletRendered != Offset.Unspecified) {
                    val r = size.height * 0.95f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f * dragGlow),
                                PosterPrismCyan.copy(alpha = 0.16f * dragGlow),
                                PosterPrismRose.copy(alpha = 0.10f * dragGlow),
                                Color.Transparent,
                            ),
                            center = dropletRendered,
                            radius = r,
                        ),
                        center = dropletRendered,
                        radius = r,
                    )
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = horizontalPadding),
        ) {
            // Gliding Liquid Glass droplet capsule behind the active single-select filter pill
            if (sliderAlpha > 0.01f && sliderWidthPx > 1f) {
                val widthDp = with(density) { sliderWidthPx.toDp() }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(sliderLeftPx.roundToInt(), 0) }
                        .width(widthDp)
                        .height(pillHeight)
                        .graphicsLayer {
                            alpha = sliderAlpha
                            scaleY = 1f + 0.08f * dragGlow
                            transformOrigin = TransformOrigin.Center
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    accentColor.copy(alpha = 0.26f),
                                    accentColor.copy(alpha = 0.16f),
                                    Color.White.copy(alpha = 0.16f),
                                ),
                            ),
                        )
                        .border(
                            width = 1.35.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.86f),
                                    PosterPrismCyan.copy(alpha = 0.56f),
                                    accentColor.copy(alpha = 0.82f),
                                    PosterPrismRose.copy(alpha = 0.44f),
                                    Color.White.copy(alpha = 0.68f),
                                ),
                            ),
                            shape = CircleShape,
                        ),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.Transparent,
                                ),
                                startY = 0f,
                                endY = size.height * 0.48f,
                            ),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content(registerItem)
            }
        }
    }
}

@Composable
internal fun LiquidPosterThemeChip(
    theme: PosterTheme,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onPositioned: (leftPx: Float, widthPx: Float) -> Unit,
    testTag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.94f
            selected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
        label = "liquid_theme_scale",
    )

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .onGloballyPositioned { coords ->
                onPositioned(coords.positionInParent().x, coords.size.width.toFloat())
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .height(34.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .padding(horizontal = 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(Color(theme.swatchBgArgb))
                    .border(
                        width = if (selected) 1.5.dp else 1.15.dp,
                        color = Color(theme.swatchAccentArgb),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .background(Color(theme.swatchAccentArgb)),
                )
            }
            Text(
                text = theme.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun LiquidPosterPickerActionButton(
    customCount: Int?,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val active = customCount != null
    val primary = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.93f
            active -> 1.02f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
        label = "liquid_picker_btn_scale",
    )

    val rimBrush = remember(active, primary) {
        if (active) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.90f),
                    PosterPrismCyan.copy(alpha = 0.56f),
                    primary.copy(alpha = 0.88f),
                    PosterPrismRose.copy(alpha = 0.45f),
                ),
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.38f),
                    Color.White.copy(alpha = 0.12f),
                    Color.White.copy(alpha = 0.24f),
                ),
            )
        }
    }

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(36.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = if (active) {
                            listOf(
                                primary.copy(alpha = 0.42f),
                                primary.copy(alpha = 0.20f),
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.06f),
                            )
                        },
                    ),
                )
                .border(width = 1.25.dp, brush = rimBrush, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (active) 0.30f else 0.18f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.46f,
                    ),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(horizontal = 13.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = null,
                    tint = if (active) Color.White else primary,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Pilih Kartu",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = Color.White,
                    maxLines = 1,
                )
                if (customCount != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(primary)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$customCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Liquid Glass tier filter pill. Supports both standalone glass droplet styling
 * (multi-select tier filter bar) and rail-slider mode (single-select picker filter bar).
 */
@Composable
internal fun LiquidPosterTierPill(
    label: String,
    count: Int,
    accentColor: Color,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    drawOwnGlass: Boolean = true,
    onPositioned: ((leftPx: Float, widthPx: Float) -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.93f
            selected -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.54f, stiffness = Spring.StiffnessMedium),
        label = "liquid_tier_scale",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else if (pressed) 0.55f else 0f,
        animationSpec = tween(180),
        label = "liquid_tier_glow",
    )
    val rimColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.20f),
        animationSpec = tween(180),
        label = "liquid_tier_rim",
    )

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .then(
                if (onPositioned != null) {
                    Modifier.onGloballyPositioned { coords ->
                        onPositioned(coords.positionInParent().x, coords.size.width.toFloat())
                    }
                } else {
                    Modifier
                },
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(36.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .then(
                    if (drawOwnGlass) {
                        Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = if (selected) {
                                        listOf(
                                            Color.White.copy(alpha = 0.22f),
                                            accentColor.copy(alpha = 0.30f),
                                            accentColor.copy(alpha = 0.16f),
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.12f),
                                            Color.White.copy(alpha = 0.04f),
                                        )
                                    },
                                ),
                            )
                            .border(
                                width = if (selected) 1.35.dp else 1.dp,
                                brush = if (selected) {
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.88f),
                                            PosterPrismCyan.copy(alpha = 0.45f * glowAlpha),
                                            accentColor,
                                            PosterPrismPearl.copy(alpha = 0.28f * glowAlpha),
                                            Color.White.copy(alpha = 0.56f),
                                        ),
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.32f),
                                            rimColor.copy(alpha = 0.12f),
                                            Color.White.copy(alpha = 0.18f),
                                        ),
                                    )
                                },
                                shape = CircleShape,
                            )
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (drawOwnGlass) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    // Upper curved glass dome sheen
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (selected) 0.34f else 0.14f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.48f,
                        ),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                    // Lower delicate prismatic bounce highlight on active droplet
                    if (glowAlpha > 0.05f) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    PosterPrismCyan.copy(alpha = 0.45f * glowAlpha),
                                    Color.White.copy(alpha = 0.58f * glowAlpha),
                                    PosterPrismRose.copy(alpha = 0.40f * glowAlpha),
                                    Color.Transparent,
                                ),
                            ),
                            topLeft = Offset(size.width * 0.16f, size.height - 2.4.dp.toPx()),
                            size = Size(size.width * 0.68f, 1.5.dp.toPx()),
                            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(start = 10.dp, end = 9.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 15.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (selected) accentColor else accentColor.copy(alpha = 0.84f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp),
                        )
                    }
                }

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.80f),
                    maxLines = 1,
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (selected) accentColor.copy(alpha = 0.34f)
                            else Color.White.copy(alpha = 0.10f),
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun LiquidPosterOptionChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    drawOwnGlass: Boolean = true,
    onPositioned: ((leftPx: Float, widthPx: Float) -> Unit)? = null,
) {
    val primary = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.94f
            selected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
        label = "liquid_opt_scale",
    )

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .then(
                if (onPositioned != null) {
                    Modifier.onGloballyPositioned { coords ->
                        onPositioned(coords.positionInParent().x, coords.size.width.toFloat())
                    }
                } else {
                    Modifier
                },
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(32.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .then(
                    if (drawOwnGlass) {
                        Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = if (selected) {
                                        listOf(
                                            Color.White.copy(alpha = 0.22f),
                                            primary.copy(alpha = 0.28f),
                                            primary.copy(alpha = 0.14f),
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.11f),
                                            Color.White.copy(alpha = 0.04f),
                                        )
                                    },
                                ),
                            )
                            .border(
                                width = 1.dp,
                                brush = if (selected) {
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.80f),
                                            PosterPrismCyan.copy(alpha = 0.40f),
                                            primary.copy(alpha = 0.80f),
                                        ),
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.26f),
                                            Color.White.copy(alpha = 0.09f),
                                        ),
                                    )
                                },
                                shape = CircleShape,
                            )
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else Color.White.copy(alpha = 0.74f),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}
