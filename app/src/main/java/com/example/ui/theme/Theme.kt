package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.AppColorPalette
import com.example.data.local.ThemeMode

/**
 * Material 3 Expressive expanded corner radii tokens.
 */
private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Shared M3 Expressive spring physics presets (bouncy spatial, crisp effects).
 */
object ExpressiveMotion {
    fun <T> spatialSpring() = spring<T>(
        dampingRatio = 0.65f,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun <T> crispSpatialSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> effectsSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )
}

private data class PaletteTokens(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
)

private fun darkTokensFor(palette: AppColorPalette): PaletteTokens = when (palette) {
    AppColorPalette.BLUE -> PaletteTokens(
        primary = Color(0xFFA8C7FA),
        onPrimary = Color(0xFF062E6F),
        primaryContainer = Color(0xFF284777),
        onPrimaryContainer = Color(0xFFD6E3FF),
        secondary = Color(0xFFBEC6DC),
        onSecondary = Color(0xFF283041),
        secondaryContainer = Color(0xFF3E4759),
        onSecondaryContainer = Color(0xFFDAE2F9),
        tertiary = Color(0xFFDEBCDF),
        onTertiary = Color(0xFF3F2844),
        tertiaryContainer = Color(0xFF573E5C),
        onTertiaryContainer = Color(0xFFFAD8FD),
    )
    AppColorPalette.RED -> PaletteTokens(
        primary = Color(0xFFFFB3AE),
        onPrimary = Color(0xFF68000A),
        primaryContainer = Color(0xFF7D2A2E),
        onPrimaryContainer = Color(0xFFFFDAD6),
        secondary = Color(0xFFE7BDB8),
        onSecondary = Color(0xFF442927),
        secondaryContainer = Color(0xFF5D3F3C),
        onSecondaryContainer = Color(0xFFFFDAD6),
        tertiary = Color(0xFFE3C28C),
        onTertiary = Color(0xFF412D05),
        tertiaryContainer = Color(0xFF594319),
        onTertiaryContainer = Color(0xFFFFDEA8),
    )
    AppColorPalette.YELLOW -> PaletteTokens(
        primary = Color(0xFFEEC148),
        onPrimary = Color(0xFF3E2E00),
        primaryContainer = Color(0xFF594300),
        onPrimaryContainer = Color(0xFFFFE08D),
        secondary = Color(0xFFD5C5A1),
        onSecondary = Color(0xFF393016),
        secondaryContainer = Color(0xFF51462A),
        onSecondaryContainer = Color(0xFFF2E1BB),
        tertiary = Color(0xFFACCFA9),
        onTertiary = Color(0xFF19371B),
        tertiaryContainer = Color(0xFF2F4E30),
        onTertiaryContainer = Color(0xFFC8EBC4),
    )
    AppColorPalette.PURPLE -> PaletteTokens(
        primary = Color(0xFFD0BCFF),
        onPrimary = Color(0xFF381E72),
        primaryContainer = Color(0xFF4F378B),
        onPrimaryContainer = Color(0xFFEADDFF),
        secondary = Color(0xFFCCC2DC),
        onSecondary = Color(0xFF332D41),
        secondaryContainer = Color(0xFF4A4458),
        onSecondaryContainer = Color(0xFFE8DEF8),
        tertiary = Color(0xFFEFB8C8),
        onTertiary = Color(0xFF492532),
        tertiaryContainer = Color(0xFF633B48),
        onTertiaryContainer = Color(0xFFFFD8E4),
    )
}

private fun lightTokensFor(palette: AppColorPalette): PaletteTokens = when (palette) {
    AppColorPalette.BLUE -> PaletteTokens(
        primary = Color(0xFF0B57D0),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD3E3FD),
        onPrimaryContainer = Color(0xFF041E49),
        secondary = Color(0xFF565F71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDAE2F9),
        onSecondaryContainer = Color(0xFF131C2B),
        tertiary = Color(0xFF705575),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFAD8FD),
        onTertiaryContainer = Color(0xFF28132E),
    )
    AppColorPalette.RED -> PaletteTokens(
        primary = Color(0xFFB3261E),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDAD6),
        onPrimaryContainer = Color(0xFF410002),
        secondary = Color(0xFF775653),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFDAD6),
        onSecondaryContainer = Color(0xFF2C1513),
        tertiary = Color(0xFF735A2E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFDEA8),
        onTertiaryContainer = Color(0xFF271900),
    )
    AppColorPalette.YELLOW -> PaletteTokens(
        primary = Color(0xFF765B00),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE08D),
        onPrimaryContainer = Color(0xFF241A00),
        secondary = Color(0xFF695E3F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF2E1BB),
        onSecondaryContainer = Color(0xFF231B04),
        tertiary = Color(0xFF466546),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFC8EBC4),
        onTertiaryContainer = Color(0xFF042107),
    )
    AppColorPalette.PURPLE -> PaletteTokens(
        primary = Color(0xFF6750A4),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEADDFF),
        onPrimaryContainer = Color(0xFF21005D),
        secondary = Color(0xFF625B71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE8DEF8),
        onSecondaryContainer = Color(0xFF1D192B),
        tertiary = Color(0xFF7D5260),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFD8E4),
        onTertiaryContainer = Color(0xFF31111D),
    )
}

fun paletteSwatchColor(palette: AppColorPalette): Color = lightTokensFor(palette).primary

private fun buildDarkScheme(palette: AppColorPalette) = darkTokensFor(palette).let { t ->
    darkColorScheme(
        primary = t.primary,
        onPrimary = t.onPrimary,
        primaryContainer = t.primaryContainer,
        onPrimaryContainer = t.onPrimaryContainer,
        secondary = t.secondary,
        onSecondary = t.onSecondary,
        secondaryContainer = t.secondaryContainer,
        onSecondaryContainer = t.onSecondaryContainer,
        tertiary = t.tertiary,
        onTertiary = t.onTertiary,
        tertiaryContainer = t.tertiaryContainer,
        onTertiaryContainer = t.onTertiaryContainer,
        background = lerp(DarkBackground, t.primary, 0.025f),
        onBackground = DarkOnSurface,
        surface = lerp(DarkBackground, t.primary, 0.025f),
        onSurface = DarkOnSurface,
        surfaceVariant = lerp(DarkSurfaceHigh, t.primary, 0.04f),
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerLowest = lerp(DarkSurfaceLowest, t.primary, 0.015f),
        surfaceContainerLow = lerp(DarkSurfaceLow, t.primary, 0.03f),
        surfaceContainer = lerp(DarkSurfaceContainer, t.primary, 0.045f),
        surfaceContainerHigh = lerp(DarkSurfaceHigh, t.primary, 0.06f),
        surfaceContainerHighest = lerp(DarkSurfaceHighest, t.primary, 0.075f),
        outline = DarkOutline,
        outlineVariant = lerp(DarkOutlineVariant, t.primary, 0.08f),
        inverseSurface = Color(0xFFE2E2E9),
        inverseOnSurface = Color(0xFF2E3036),
        inversePrimary = lightTokensFor(palette).primary,
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
    )
}

private fun buildLightScheme(palette: AppColorPalette) = lightTokensFor(palette).let { t ->
    lightColorScheme(
        primary = t.primary,
        onPrimary = t.onPrimary,
        primaryContainer = t.primaryContainer,
        onPrimaryContainer = t.onPrimaryContainer,
        secondary = t.secondary,
        onSecondary = t.onSecondary,
        secondaryContainer = t.secondaryContainer,
        onSecondaryContainer = t.onSecondaryContainer,
        tertiary = t.tertiary,
        onTertiary = t.onTertiary,
        tertiaryContainer = t.tertiaryContainer,
        onTertiaryContainer = t.onTertiaryContainer,
        background = lerp(LightBackground, t.primary, 0.018f),
        onBackground = LightOnSurface,
        surface = lerp(LightBackground, t.primary, 0.018f),
        onSurface = LightOnSurface,
        surfaceVariant = lerp(LightSurfaceHigh, t.primary, 0.04f),
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerLowest = LightSurfaceLowest,
        surfaceContainerLow = lerp(LightSurfaceLow, t.primary, 0.018f),
        surfaceContainer = lerp(LightSurfaceContainer, t.primary, 0.028f),
        surfaceContainerHigh = lerp(LightSurfaceHigh, t.primary, 0.04f),
        surfaceContainerHighest = lerp(LightSurfaceHighest, t.primary, 0.055f),
        outline = LightOutline,
        outlineVariant = lerp(LightOutlineVariant, t.primary, 0.08f),
        inverseSurface = Color(0xFF2E3036),
        inverseOnSurface = Color(0xFFF0F0F7),
        inversePrimary = darkTokensFor(palette).primary,
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
    )
}

@Composable
fun ArchiveStalkTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    colorPalette: AppColorPalette = AppColorPalette.BLUE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> buildDarkScheme(colorPalette)
        else -> buildLightScheme(colorPalette)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = ExpressiveShapes,
        content = content,
    )
}
