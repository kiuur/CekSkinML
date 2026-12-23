package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import com.example.ui.theme.AmbisiFontFamily
import kotlinx.coroutines.delay

@Composable
fun LaunchSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
) {
    val wordAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1. Smooth fade-in (0.60s)
        wordAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        )

        // 2. Calm minimalist hold (2.80s)
        delay(2800L)

        // 3. Smooth fade-out (0.60s) -> 4.0s total
        wordAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        )
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)),
    ) {
        val bg = MaterialTheme.colorScheme.background
        val textColor = MaterialTheme.colorScheme.onBackground
        val baseStyle = TextStyle(
            fontFamily = AmbisiFontFamily,
            fontSize = 114.sp,
            letterSpacing = 2.5.sp,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val measurer = rememberTextMeasurer()
                val density = LocalDensity.current
                val word = "MLFinder"
                val availableWidth = with(density) { (maxWidth * 0.86f).toPx() }
                val fittedSize = remember(availableWidth) {
                    var size = 114f
                    while (size > 24f) {
                        val measured = measurer.measure(
                            text = AnnotatedString(word),
                            style = baseStyle.copy(fontSize = size.sp),
                        )
                        if (measured.size.width <= availableWidth) break
                        size -= 2f
                    }
                    size
                }

                Text(
                    text = word,
                    style = baseStyle.copy(fontSize = fittedSize.sp),
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            alpha = wordAlpha.value
                        },
                )
            }
        }
    }
}
