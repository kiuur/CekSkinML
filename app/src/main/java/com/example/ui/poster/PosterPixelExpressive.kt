package com.example.ui.poster

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpressiveMotion
import kotlin.math.roundToInt

/**
 * Google Pixel / Material 3 Expressive tonal dock sheet for Poster Generator controls.
 * Solid elevated surfaceContainer card with generous expressive corners — zero glass refraction.
 */
@Composable
internal fun PosterPixelDock(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = modifier,
    ) {
        Box(content = content)
    }
}

/**
 * Horizontally scrollable Google Pixel / M3 Expressive filter rail.
 * When [selectedKey] is non-null, a bouncy spring-animated tonal pill slides behind
 * the active single-select option (used for Poster themes and Picker tier filter).
 */
@Composable
internal fun PosterPixelFilterRail(
    selectedKey: Any?,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 6.dp,
    pillHeight: Dp = 36.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    indicatorColor: Color = MaterialTheme.colorScheme.primaryContainer,
    content: @Composable (registerItem: (key: Any, leftPx: Float, widthPx: Float) -> Unit) -> Unit,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val itemBounds = remember { mutableStateMapOf<Any, Pair<Float, Float>>() }
    val activeBounds = selectedKey?.let { itemBounds[it] }
    val showSlider = activeBounds != null && activeBounds.second > 1f

    val sliderLeftPx by animateFloatAsState(
        targetValue = activeBounds?.first ?: 0f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "gopix_slider_left",
    )
    val sliderWidthPx by animateFloatAsState(
        targetValue = activeBounds?.second ?: 0f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "gopix_slider_width",
    )
    val sliderAlpha by animateFloatAsState(
        targetValue = if (showSlider) 1f else 0f,
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_slider_alpha",
    )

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
            .clip(CircleShape)
            .background(containerColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = horizontalPadding),
        ) {
            if (sliderAlpha > 0.01f && sliderWidthPx > 1f) {
                val widthDp = with(density) { sliderWidthPx.toDp() }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(sliderLeftPx.roundToInt(), 0) }
                        .width(widthDp)
                        .height(pillHeight)
                        .graphicsLayer { alpha = sliderAlpha }
                        .clip(CircleShape)
                        .background(indicatorColor),
                )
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
internal fun PixelPosterThemeChip(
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
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.crispSpatialSpring(),
        label = "gopix_theme_scale",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_theme_text",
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
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(theme.swatchBgArgb))
                    .border(
                        width = if (selected) 2.dp else 1.25.dp,
                        color = Color(theme.swatchAccentArgb),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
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
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun PixelPosterPickerActionButton(
    customCount: Int?,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val active = customCount != null
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.crispSpatialSpring(),
        label = "gopix_picker_btn_scale",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (active) 12.dp else 18.dp,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "gopix_picker_btn_radius",
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_picker_btn_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_picker_btn_fg",
    )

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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .height(36.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(cornerRadius))
                .background(bgColor)
                .padding(horizontal = 13.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.GridView,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Pilih Kartu",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = contentColor,
                maxLines = 1,
            )
            if (customCount != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f))
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$customCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = contentColor,
                    )
                }
            }
        }
    }
}

/**
 * Google Pixel / M3 Expressive filter pill with shape morphing (pill -> squircle on selection)
 * and spring press feedback. Works in both standalone multi-select mode and rail-slider mode.
 */
@Composable
internal fun PixelPosterTierPill(
    label: String,
    count: Int,
    accentColor: Color,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    drawOwnSurface: Boolean = true,
    onPositioned: ((leftPx: Float, widthPx: Float) -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.crispSpatialSpring(),
        label = "gopix_tier_scale",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) 11.dp else 18.dp,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "gopix_tier_radius",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            accentColor.copy(alpha = 0.20f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f)
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_tier_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            accentColor.copy(alpha = 0.72f)
        } else {
            Color.Transparent
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_tier_border",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_tier_label",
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
        val pillShape = RoundedCornerShape(cornerRadius)
        Box(
            modifier = Modifier
                .height(36.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(pillShape)
                .then(
                    if (drawOwnSurface) {
                        Modifier
                            .background(bgColor)
                            .border(
                                width = if (selected) 1.25.dp else 0.dp,
                                color = borderColor,
                                shape = pillShape,
                            )
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(start = 10.dp, end = 9.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 16.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (selected) accentColor else accentColor.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = labelColor,
                    maxLines = 1,
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (selected) accentColor.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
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
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun PixelPosterOptionChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.crispSpatialSpring(),
        label = "gopix_opt_scale",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) 10.dp else 16.dp,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "gopix_opt_radius",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_opt_bg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "gopix_opt_fg",
    )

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
                .height(34.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(cornerRadius))
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = fgColor,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 13.dp),
            )
        }
    }
}
