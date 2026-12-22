package com.example.ui.theme

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.AppColorPalette
import com.example.data.local.ThemeMode

/**
 * Material 3 Expressive / Android 16 QS shape scale with generous rounded tiles.
 */
private val ExpressiveQsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Shared spring physics presets aligned with M3 Expressive motion.
 */
object ExpressiveMotion {
    fun <T> spatialSpring() = spring<T>(
        dampingRatio = 0.64f,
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

private data class TonalPaletteScheme(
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
    val surface: Color,
    val surfaceDim: Color,
    val surfaceBright: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val inversePrimary: Color,
)

// Secondary/tertiary containers repeat the bright accents so QS tiles pop on dark, as in Android 16.
private fun darkPaletteFor(palette: AppColorPalette): TonalPaletteScheme = when (palette) {
    AppColorPalette.BLUE -> TonalPaletteScheme(
        primary = Color(0xFFB5B9FF),
        onPrimary = Color(0xFF14186B),
        primaryContainer = Color(0xFF3A41B8),
        onPrimaryContainer = Color(0xFFE0E2FF),
        secondary = Color(0xFF7BD8FF),
        onSecondary = Color(0xFF003547),
        secondaryContainer = Color(0xFF7BD8FF),
        onSecondaryContainer = Color(0xFF003547),
        tertiary = Color(0xFFF6EC85),
        onTertiary = Color(0xFF383300),
        tertiaryContainer = Color(0xFFF6EC85),
        onTertiaryContainer = Color(0xFF383300),
        surface = Color(0xFF0E0E16),
        surfaceDim = Color(0xFF0E0E16),
        surfaceBright = Color(0xFF343442),
        surfaceContainerLowest = Color(0xFF090910),
        surfaceContainerLow = Color(0xFF171722),
        surfaceContainer = Color(0xFF1E1E2B),
        surfaceContainerHigh = Color(0xFF282838),
        surfaceContainerHighest = Color(0xFF333346),
        onSurface = Color(0xFFE6E5F4),
        onSurfaceVariant = Color(0xFFC3C2D6),
        outline = Color(0xFF8C8B9F),
        outlineVariant = Color(0xFF424156),
        inverseSurface = Color(0xFFE6E5F4),
        inverseOnSurface = Color(0xFF2B2B38),
        inversePrimary = Color(0xFF474FD8),
    )
    AppColorPalette.RED -> TonalPaletteScheme(
        primary = Color(0xFFFFB1B8),
        onPrimary = Color(0xFF66001A),
        primaryContainer = Color(0xFF91203B),
        onPrimaryContainer = Color(0xFFFFD9DC),
        secondary = Color(0xFFFFC1A6),
        onSecondary = Color(0xFF561F07),
        secondaryContainer = Color(0xFFFFC1A6),
        onSecondaryContainer = Color(0xFF561F07),
        tertiary = Color(0xFFF0D46E),
        onTertiary = Color(0xFF3A3000),
        tertiaryContainer = Color(0xFFF0D46E),
        onTertiaryContainer = Color(0xFF3A3000),
        surface = Color(0xFF140D10),
        surfaceDim = Color(0xFF140D10),
        surfaceBright = Color(0xFF3B3034),
        surfaceContainerLowest = Color(0xFF0E090B),
        surfaceContainerLow = Color(0xFF1E1518),
        surfaceContainer = Color(0xFF251B1F),
        surfaceContainerHigh = Color(0xFF30252A),
        surfaceContainerHighest = Color(0xFF3C3035),
        onSurface = Color(0xFFF4E2E5),
        onSurfaceVariant = Color(0xFFD5BEC2),
        outline = Color(0xFF9E888C),
        outlineVariant = Color(0xFF514044),
        inverseSurface = Color(0xFFF4E2E5),
        inverseOnSurface = Color(0xFF362B2E),
        inversePrimary = Color(0xFFB83051),
    )
    AppColorPalette.YELLOW -> TonalPaletteScheme(
        primary = Color(0xFFF3EC7A),
        onPrimary = Color(0xFF363300),
        primaryContainer = Color(0xFF4F4A00),
        onPrimaryContainer = Color(0xFFFFF8A3),
        secondary = Color(0xFFC9BFFF),
        onSecondary = Color(0xFF2C2366),
        secondaryContainer = Color(0xFFC9BFFF),
        onSecondaryContainer = Color(0xFF2C2366),
        tertiary = Color(0xFF8BE2A6),
        onTertiary = Color(0xFF00391D),
        tertiaryContainer = Color(0xFF8BE2A6),
        onTertiaryContainer = Color(0xFF00391D),
        surface = Color(0xFF11110B),
        surfaceDim = Color(0xFF11110B),
        surfaceBright = Color(0xFF37372B),
        surfaceContainerLowest = Color(0xFF0B0B07),
        surfaceContainerLow = Color(0xFF1B1B12),
        surfaceContainer = Color(0xFF222218),
        surfaceContainerHigh = Color(0xFF2D2C20),
        surfaceContainerHighest = Color(0xFF383729),
        onSurface = Color(0xFFEBE8D8),
        onSurfaceVariant = Color(0xFFCDCBBA),
        outline = Color(0xFF969484),
        outlineVariant = Color(0xFF49483B),
        inverseSurface = Color(0xFFEBE8D8),
        inverseOnSurface = Color(0xFF303025),
        inversePrimary = Color(0xFF686200),
    )
    AppColorPalette.PURPLE -> TonalPaletteScheme(
        primary = Color(0xFFCEBDFF),
        onPrimary = Color(0xFF341880),
        primaryContainer = Color(0xFF5A3ED6),
        onPrimaryContainer = Color(0xFFECE5FF),
        secondary = Color(0xFFF6EC85),
        onSecondary = Color(0xFF383300),
        secondaryContainer = Color(0xFFF6EC85),
        onSecondaryContainer = Color(0xFF383300),
        tertiary = Color(0xFFFFA9C2),
        onTertiary = Color(0xFF5A112D),
        tertiaryContainer = Color(0xFFFFA9C2),
        onTertiaryContainer = Color(0xFF5A112D),
        surface = Color(0xFF0F0D16),
        surfaceDim = Color(0xFF0F0D16),
        surfaceBright = Color(0xFF363244),
        surfaceContainerLowest = Color(0xFF0A0810),
        surfaceContainerLow = Color(0xFF181523),
        surfaceContainer = Color(0xFF201C2E),
        surfaceContainerHigh = Color(0xFF2A253A),
        surfaceContainerHighest = Color(0xFF363048),
        onSurface = Color(0xFFE8E3F6),
        onSurfaceVariant = Color(0xFFC8C1DC),
        outline = Color(0xFF928AA7),
        outlineVariant = Color(0xFF47405C),
        inverseSurface = Color(0xFFE8E3F6),
        inverseOnSurface = Color(0xFF2E2A3B),
        inversePrimary = Color(0xFF6344E0),
    )
}

private fun lightPaletteFor(palette: AppColorPalette): TonalPaletteScheme = when (palette) {
    AppColorPalette.BLUE -> TonalPaletteScheme(
        primary = Color(0xFF464FD4),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0E2FF),
        onPrimaryContainer = Color(0xFF0E1263),
        secondary = Color(0xFF006784),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFC3EDFF),
        onSecondaryContainer = Color(0xFF001F2B),
        tertiary = Color(0xFF6B6300),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF9F18A),
        onTertiaryContainer = Color(0xFF201E00),
        surface = Color(0xFFF5F5FF),
        surfaceDim = Color(0xFFD5D4E8),
        surfaceBright = Color(0xFFF5F5FF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEEEFFF),
        surfaceContainer = Color(0xFFE7E8FA),
        surfaceContainerHigh = Color(0xFFDFE0F5),
        surfaceContainerHighest = Color(0xFFD6D8F0),
        onSurface = Color(0xFF191926),
        onSurfaceVariant = Color(0xFF46465C),
        outline = Color(0xFF76768C),
        outlineVariant = Color(0xFFC6C5DB),
        inverseSurface = Color(0xFF2B2B3A),
        inverseOnSurface = Color(0xFFF0EFFD),
        inversePrimary = Color(0xFFB5B9FF),
    )
    AppColorPalette.RED -> TonalPaletteScheme(
        primary = Color(0xFFB83051),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFD9DC),
        onPrimaryContainer = Color(0xFF3F0010),
        secondary = Color(0xFF934B2E),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFDBCC),
        onSecondaryContainer = Color(0xFF351000),
        tertiary = Color(0xFF705E00),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFE98F),
        onTertiaryContainer = Color(0xFF221B00),
        surface = Color(0xFFFFF7F8),
        surfaceDim = Color(0xFFE8D5D8),
        surfaceBright = Color(0xFFFFF7F8),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFEEF0),
        surfaceContainer = Color(0xFFFCE6E9),
        surfaceContainerHigh = Color(0xFFF5DEE2),
        surfaceContainerHighest = Color(0xFFEFD6DA),
        onSurface = Color(0xFF23191B),
        onSurfaceVariant = Color(0xFF544246),
        outline = Color(0xFF867276),
        outlineVariant = Color(0xFFD7C1C5),
        inverseSurface = Color(0xFF382C2F),
        inverseOnSurface = Color(0xFFFFECEF),
        inversePrimary = Color(0xFFFFB1B8),
    )
    AppColorPalette.YELLOW -> TonalPaletteScheme(
        primary = Color(0xFF666000),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF6F082),
        onPrimaryContainer = Color(0xFF1E1D00),
        secondary = Color(0xFF5B5199),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE4DFFF),
        onSecondaryContainer = Color(0xFF170B52),
        tertiary = Color(0xFF006D3E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFA9FFC1),
        onTertiaryContainer = Color(0xFF00210F),
        surface = Color(0xFFFCFBF0),
        surfaceDim = Color(0xFFE0DFCB),
        surfaceBright = Color(0xFFFCFBF0),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF6F5E6),
        surfaceContainer = Color(0xFFF0EEDF),
        surfaceContainerHigh = Color(0xFFEAE8D7),
        surfaceContainerHighest = Color(0xFFE4E2D0),
        onSurface = Color(0xFF1C1C12),
        onSurfaceVariant = Color(0xFF49483B),
        outline = Color(0xFF7A7968),
        outlineVariant = Color(0xFFCCCAB8),
        inverseSurface = Color(0xFF313125),
        inverseOnSurface = Color(0xFFF4F3E3),
        inversePrimary = Color(0xFFF3EC7A),
    )
    AppColorPalette.PURPLE -> TonalPaletteScheme(
        primary = Color(0xFF6344E0),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE7DEFF),
        onPrimaryContainer = Color(0xFF1F0063),
        secondary = Color(0xFF6B6300),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFF8A8),
        onSecondaryContainer = Color(0xFF211E00),
        tertiary = Color(0xFF983A5A),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFD9E3),
        onTertiaryContainer = Color(0xFF3C0019),
        surface = Color(0xFFF8F4FF),
        surfaceDim = Color(0xFFDCD3EE),
        surfaceBright = Color(0xFFF8F4FF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF1EBFE),
        surfaceContainer = Color(0xFFEBE3FC),
        surfaceContainerHigh = Color(0xFFE4DAF8),
        surfaceContainerHighest = Color(0xFFDDD2F4),
        onSurface = Color(0xFF1D1928),
        onSurfaceVariant = Color(0xFF49425D),
        outline = Color(0xFF7A7290),
        outlineVariant = Color(0xFFCBC3DF),
        inverseSurface = Color(0xFF302B3D),
        inverseOnSurface = Color(0xFFF3ECFF),
        inversePrimary = Color(0xFFCEBDFF),
    )
}

fun paletteSwatchColor(palette: AppColorPalette): Color = lightPaletteFor(palette).primary

private fun buildDarkScheme(palette: AppColorPalette) = darkPaletteFor(palette).let { t ->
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
        background = t.surface,
        onBackground = t.onSurface,
        surface = t.surface,
        onSurface = t.onSurface,
        surfaceDim = t.surfaceDim,
        surfaceBright = t.surfaceBright,
        surfaceVariant = t.surfaceContainerHighest,
        onSurfaceVariant = t.onSurfaceVariant,
        surfaceContainerLowest = t.surfaceContainerLowest,
        surfaceContainerLow = t.surfaceContainerLow,
        surfaceContainer = t.surfaceContainer,
        surfaceContainerHigh = t.surfaceContainerHigh,
        surfaceContainerHighest = t.surfaceContainerHighest,
        outline = t.outline,
        outlineVariant = t.outlineVariant,
        inverseSurface = t.inverseSurface,
        inverseOnSurface = t.inverseOnSurface,
        inversePrimary = t.inversePrimary,
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
    )
}

private fun buildLightScheme(palette: AppColorPalette) = lightPaletteFor(palette).let { t ->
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
        background = t.surface,
        onBackground = t.onSurface,
        surface = t.surface,
        onSurface = t.onSurface,
        surfaceDim = t.surfaceDim,
        surfaceBright = t.surfaceBright,
        surfaceVariant = t.surfaceContainerHighest,
        onSurfaceVariant = t.onSurfaceVariant,
        surfaceContainerLowest = t.surfaceContainerLowest,
        surfaceContainerLow = t.surfaceContainerLow,
        surfaceContainer = t.surfaceContainer,
        surfaceContainerHigh = t.surfaceContainerHigh,
        surfaceContainerHighest = t.surfaceContainerHighest,
        outline = t.outline,
        outlineVariant = t.outlineVariant,
        inverseSurface = t.inverseSurface,
        inverseOnSurface = t.inverseOnSurface,
        inversePrimary = t.inversePrimary,
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
    )
}

@Composable
fun ArchiveStalkTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    colorPalette: AppColorPalette = AppColorPalette.PURPLE,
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

    // The in-app theme can differ from the system one, so bar icons must follow darkTheme.
    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity, darkTheme) {
        activity?.run {
            val style = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { darkTheme }
            enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
        onDispose {}
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = ExpressiveQsShapes,
        content = content,
    )
}
