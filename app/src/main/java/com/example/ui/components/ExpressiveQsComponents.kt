package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.QsNumeralStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Iconic Material 3 Expressive scalloped "cookie" / flower polygon shape
 * (like the Serafina album frame & violet burst badges in Android 16 QPR).
 */
class ScallopedCookieShape(
    private val lobes: Int = 10,
    private val amplitude: Float = 0.085f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = minOf(cx, cy) * (1f - amplitude)
        val steps = 160
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps) * (2f * PI.toFloat())
            val r = baseRadius * (1f + amplitude * cos(lobes * theta))
            val x = cx + r * cos(theta)
            val y = cy + r * sin(theta)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * Material 3 Expressive soft starburst badge shape.
 */
fun expressiveCookieShape(lobes: Int = 10, amplitude: Float = 0.085f): Shape =
    ScallopedCookieShape(lobes = lobes, amplitude = amplitude)

/**
 * Android 16 Quick Settings (QS) inspired bold large rounded tile with optional integrated switch.
 * Active tiles pop in vibrant container color; inactive tiles rest calmly on surfaceContainer.
 */
@Composable
fun QsToggleTile(
    title: String,
    value: String,
    checked: Boolean,
    icon: ImageVector,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    activeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    testTag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.crispSpatialSpring(),
        label = "qs_tile_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = if (checked) activeContainerColor else MaterialTheme.colorScheme.surfaceContainer,
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "qs_tile_bg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (checked) activeContentColor else MaterialTheme.colorScheme.onSurface,
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "qs_tile_fg",
    )
    val subColor by animateColorAsState(
        targetValue = if (checked) {
            activeContentColor.copy(alpha = 0.78f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "qs_tile_sub",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (checked) 28.dp else 22.dp,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "qs_tile_radius",
    )

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = bgColor,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(cornerRadius))
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (checked) fgColor.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Switch(
                    checked = checked,
                    onCheckedChange = null,
                    thumbContent = if (checked) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        }
                    } else {
                        null
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = bgColor,
                        checkedTrackColor = fgColor,
                        checkedIconColor = fgColor,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Android 16 QS-style bold numeric metric tile (inspired by the "07:30 AM / 12:30 PM" blocks).
 */
@Composable
fun QsMetricBlock(
    label: String,
    value: String,
    unit: String? = null,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(28.dp)
    Surface(
        shape = shape,
        color = containerColor,
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(contentColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Row(
                // One full-size line, so tiles stay equal when a long number shrinks.
                modifier = Modifier.heightIn(min = with(LocalDensity.current) { 52.sp.toDp() }),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = value,
                    style = QsNumeralStyle,
                    color = contentColor,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = 40.sp, stepSize = 1.sp),
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (!unit.isNullOrBlank()) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = contentColor.copy(alpha = 0.72f),
                        modifier = Modifier.padding(bottom = 10.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Gap that splits a rounded list surface into Android 16 style segments.
 */
@Composable
fun QsSegmentGap() {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(MaterialTheme.colorScheme.background),
    )
}

data class QsGroupOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
    val testTag: String? = null,
)

/**
 * Authentic Material 3 Expressive Connected Button Group ("Going | Not Going | Maybe").
 * Selected option morphs into a full CircleShape pill with bold accent fill;
 * unselected options use tighter rounded-rectangle corners with 3.dp gaps.
 */
@Composable
fun <T> QsConnectedButtonGroup(
    options: List<QsGroupOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
    activeContainerColor: Color = MaterialTheme.colorScheme.primary,
    activeContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    inactiveContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    inactiveContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option.value == selected
            val outer = height / 2
            val inner by animateDpAsState(
                targetValue = if (isSelected) outer else 10.dp,
                animationSpec = ExpressiveMotion.spatialSpring(),
                label = "btn_group_inner",
            )
            val shape = when {
                isSelected -> CircleShape
                options.size == 1 -> CircleShape
                index == 0 -> RoundedCornerShape(topStart = outer, bottomStart = outer, topEnd = inner, bottomEnd = inner)
                index == options.lastIndex -> RoundedCornerShape(topStart = inner, bottomStart = inner, topEnd = outer, bottomEnd = outer)
                else -> RoundedCornerShape(inner)
            }
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) activeContainerColor else inactiveContainerColor,
                animationSpec = ExpressiveMotion.effectsSpring(),
                label = "btn_group_bg",
            )
            val fgColor by animateColorAsState(
                targetValue = if (isSelected) activeContentColor else inactiveContentColor,
                animationSpec = ExpressiveMotion.effectsSpring(),
                label = "btn_group_fg",
            )
            val weight by animateFloatAsState(
                targetValue = if (isSelected) 1.18f else 1f,
                animationSpec = ExpressiveMotion.spatialSpring(),
                label = "btn_group_weight",
            )

            Surface(
                shape = shape,
                color = bgColor,
                modifier = Modifier
                    .weight(weight)
                    .heightIn(min = height)
                    .clip(shape)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(option.value) },
                    )
                    .then(if (option.testTag != null) Modifier.testTag(option.testTag) else Modifier),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp),
                ) {
                    if (option.icon != null) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier.size(16.dp),
                        )
                        if (option.label.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                    }
                    if (option.label.isNotBlank()) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = fgColor,
                            maxLines = 1,
                            softWrap = false,
                            autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 14.sp, stepSize = 0.5.sp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Iconic Material 3 Expressive Wavy Progress Indicator ("Serafina" player wave bar).
 */
@Composable
fun ExpressiveWavyProgress(
    progress: Float? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    amplitudeDp: Dp = 3.dp,
    wavelengthDp: Dp = 24.dp,
) {
    val infinite = rememberInfiniteTransition(label = "wavy_phase")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val midY = size.height / 2f
        val stroke = 3.2.dp.toPx()
        val amp = amplitudeDp.toPx()
        val waveLen = wavelengthDp.toPx().coerceAtLeast(8f)
        val fraction = (progress ?: 0.52f).coerceIn(0.04f, 1f)
        val activeEnd = size.width * fraction

        // Inactive flat rounded track on the right side
        if (activeEnd + stroke < size.width) {
            val startX = (activeEnd + 5.dp.toPx()).coerceAtMost(size.width)
            drawLine(
                color = trackColor,
                start = Offset(startX, midY),
                end = Offset(size.width, midY),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }

        // Animated sinusoidal active wave
        val path = Path()
        val step = 2f
        var x = 0f
        var first = true
        while (x <= activeEnd) {
            val y = midY + amp * sin((x / waveLen) * (2f * PI.toFloat()) - phase)
            if (first) {
                path.moveTo(x, y)
                first = false
            } else {
                path.lineTo(x, y)
            }
            x += step
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )

        // Vertical expressive handle bar for determinate bars
        if (progress != null) {
            drawLine(
                color = color,
                start = Offset(activeEnd, midY - height.toPx() * 0.42f),
                end = Offset(activeEnd, midY + height.toPx() * 0.42f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}
