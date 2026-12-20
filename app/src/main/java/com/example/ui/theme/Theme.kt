package com.example.ui.theme

import android.os.Build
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

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private data class PaletteTokens(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
)

private fun darkTokensFor(palette: AppColorPalette): PaletteTokens = when (palette) {
    AppColorPalette.BLUE -> PaletteTokens(
        primary = Color(0xFF8FB4F5),
        onPrimary = Color(0xFF0F1B30),
        primaryContainer = Color(0xFF1E283A),
        onPrimaryContainer = Color(0xFFDCE8FF),
        tertiary = Color(0xFF93C5E8),
        tertiaryContainer = Color(0xFF1A2835),
        onTertiaryContainer = Color(0xFFD8EBF8),
    )
    AppColorPalette.RED -> PaletteTokens(
        primary = Color(0xFFE89AA5),
        onPrimary = Color(0xFF2B1317),
        primaryContainer = Color(0xFF362025),
        onPrimaryContainer = Color(0xFFF8DDE1),
        tertiary = Color(0xFFDFAAA2),
        tertiaryContainer = Color(0xFF342220),
        onTertiaryContainer = Color(0xFFF5E0DC),
    )
    AppColorPalette.YELLOW -> PaletteTokens(
        primary = Color(0xFFE5CE7A),
        onPrimary = Color(0xFF292108),
        primaryContainer = Color(0xFF352F1A),
        onPrimaryContainer = Color(0xFFF7ECC4),
        tertiary = Color(0xFFDFBA84),
        tertiaryContainer = Color(0xFF332A1B),
        onTertiaryContainer = Color(0xFFF4E6CF),
    )
    AppColorPalette.PURPLE -> PaletteTokens(
        primary = Color(0xFFC5A6EC),
        onPrimary = Color(0xFF1F1230),
        primaryContainer = Color(0xFF2D223B),
        onPrimaryContainer = Color(0xFFEBE0F9),
        tertiary = Color(0xFFB8B2EC),
        tertiaryContainer = Color(0xFF26243A),
        onTertiaryContainer = Color(0xFFE4E2F8),
    )
}

private fun lightTokensFor(palette: AppColorPalette): PaletteTokens = when (palette) {
    AppColorPalette.BLUE -> PaletteTokens(
        primary = Color(0xFF4C75B8),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE3ECF8),
        onPrimaryContainer = Color(0xFF1E3252),
        tertiary = Color(0xFF5B8CA8),
        tertiaryContainer = Color(0xFFE2EEF5),
        onTertiaryContainer = Color(0xFF1D3A4C),
    )
    AppColorPalette.RED -> PaletteTokens(
        primary = Color(0xFFB85C68),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF7E5E7),
        onPrimaryContainer = Color(0xFF4E2228),
        tertiary = Color(0xFFA96E67),
        tertiaryContainer = Color(0xFFF3E6E4),
        onTertiaryContainer = Color(0xFF492824),
    )
    AppColorPalette.YELLOW -> PaletteTokens(
        primary = Color(0xFF9E8534),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF4EED7),
        onPrimaryContainer = Color(0xFF463A14),
        tertiary = Color(0xFFA87E45),
        tertiaryContainer = Color(0xFFF2E7D8),
        onTertiaryContainer = Color(0xFF483318),
    )
    AppColorPalette.PURPLE -> PaletteTokens(
        primary = Color(0xFF7659A8),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE7F7),
        onPrimaryContainer = Color(0xFF33224E),
        tertiary = Color(0xFF6862A6),
        tertiaryContainer = Color(0xFFE7E5F5),
        onTertiaryContainer = Color(0xFF2B274C),
    )
}

fun paletteSwatchColor(palette: AppColorPalette): Color = darkTokensFor(palette).primary

private fun buildDarkScheme(palette: AppColorPalette) = darkTokensFor(palette).let { t ->
    darkColorScheme(
        primary = t.primary,
        onPrimary = t.onPrimary,
        primaryContainer = t.primaryContainer,
        onPrimaryContainer = t.onPrimaryContainer,
        secondary = lerp(Color(0xFFC4C2D0), t.primary, 0.10f),
        onSecondary = Color(0xFF1E1D26),
        secondaryContainer = lerp(Color(0xFF21202B), t.primary, 0.06f),
        onSecondaryContainer = Color(0xFFECEAF5),
        tertiary = t.tertiary,
        onTertiary = Color(0xFF0A0A10),
        tertiaryContainer = t.tertiaryContainer,
        onTertiaryContainer = t.onTertiaryContainer,
        background = DarkBackground,
        onBackground = DarkOnSurface,
        surface = DarkBackground,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceHigh,
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerLowest = DarkSurfaceLowest,
        surfaceContainerLow = DarkSurfaceLow,
        surfaceContainer = DarkSurfaceContainer,
        surfaceContainerHigh = DarkSurfaceHigh,
        surfaceContainerHighest = DarkSurfaceHighest,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        error = Color(0xFFFF6B7A),
        onError = Color(0xFF2B0007),
    )
}

private fun buildLightScheme(palette: AppColorPalette) = lightTokensFor(palette).let { t ->
    lightColorScheme(
        primary = t.primary,
        onPrimary = t.onPrimary,
        primaryContainer = t.primaryContainer,
        onPrimaryContainer = t.onPrimaryContainer,
        secondary = lerp(Color(0xFF5D5968), t.primary, 0.10f),
        onSecondary = Color.White,
        secondaryContainer = lerp(Color(0xFFEAE6F2), t.primary, 0.05f),
        onSecondaryContainer = Color(0xFF1F1C26),
        tertiary = t.tertiary,
        onTertiary = Color.White,
        tertiaryContainer = t.tertiaryContainer,
        onTertiaryContainer = t.onTertiaryContainer,
        background = lerp(LightBackground, t.primary, 0.016f),
        onBackground = LightOnSurface,
        surface = lerp(LightBackground, t.primary, 0.016f),
        onSurface = LightOnSurface,
        surfaceVariant = lerp(LightSurfaceHigh, t.primary, 0.025f),
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerLowest = LightSurfaceLowest,
        surfaceContainerLow = LightSurfaceLow,
        surfaceContainer = lerp(LightSurfaceContainer, t.primary, 0.02f),
        surfaceContainerHigh = lerp(LightSurfaceHigh, t.primary, 0.03f),
        surfaceContainerHighest = lerp(LightSurfaceHighest, t.primary, 0.04f),
        outline = LightOutline,
        outlineVariant = lerp(LightOutlineVariant, t.primary, 0.05f),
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
            if (darkTheme) {
                val dynamic = dynamicDarkColorScheme(context)
                dynamic.copy(
                    background = BlackBackground,
                    surface = BlackBackground,
                    surfaceContainerLowest = BlackSurfaceLowest,
                    surfaceContainerLow = BlackSurfaceLow,
                    surfaceContainer = BlackSurfaceContainer,
                    surfaceContainerHigh = BlackSurfaceHigh,
                    surfaceContainerHighest = BlackSurfaceHighest,
                    outline = DarkOutline,
                    outlineVariant = DarkOutlineVariant,
                )
            } else {
                val dynamic = dynamicLightColorScheme(context)
                dynamic.copy(
                    background = lerp(LightBackground, dynamic.primary, 0.04f),
                    surface = lerp(LightBackground, dynamic.primary, 0.04f),
                    surfaceContainerLowest = Color.White,
                    surfaceContainerLow = Color.White,
                    surfaceContainer = lerp(LightSurfaceContainer, dynamic.primary, 0.05f),
                    surfaceContainerHigh = lerp(LightSurfaceHigh, dynamic.primary, 0.06f),
                    surfaceContainerHighest = lerp(LightSurfaceHighest, dynamic.primary, 0.08f),
                    outlineVariant = lerp(LightOutlineVariant, dynamic.primary, 0.09f),
                )
            }
        }
        darkTheme -> buildDarkScheme(colorPalette)
        else -> buildLightScheme(colorPalette)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
