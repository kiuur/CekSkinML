package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Google Pixel / Material 3 Expressive accents
val CrimsonPrimary = Color(0xFFE95C6E)
val IndigoPrimary = Color(0xFF5B7FFF)
val CyanPrimary = Color(0xFF00A7C4)
val AmberPrimary = Color(0xFFF2B63D)
val EmeraldPrimary = Color(0xFF19A974)

// Tier colors for skin badges & distribution charts
val TierLegendColor = Color(0xFFEF4444)
val TierGrandColor = Color(0xFFFACC15)
val TierExquisiteColor = Color(0xFFA855F7)
val TierDeluxeColor = Color(0xFF38BDF8)
val TierStandardColor = Color(0xFF94A3B8)

// Dark surfaces (Google Pixel M3 Expressive deep tonal slate)
val DarkBackground = Color(0xFF0E1117)
val DarkSurfaceLowest = Color(0xFF090B10)
val DarkSurfaceLow = Color(0xFF181C24)
val DarkSurfaceContainer = Color(0xFF1F242E)
val DarkSurfaceHigh = Color(0xFF282E3A)
val DarkSurfaceHighest = Color(0xFF333A48)
val DarkOnSurface = Color(0xFFE4E7F0)
val DarkOnSurfaceVariant = Color(0xFFC0C6D6)
val DarkOutline = Color(0xFF8B92A4)
val DarkOutlineVariant = Color(0xFF424858)

// Light surfaces (Google Pixel M3 Expressive airy porcelain)
val LightBackground = Color(0xFFF4F6FC)
val LightSurfaceLowest = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFECEFF8)
val LightSurfaceContainer = Color(0xFFE4E8F3)
val LightSurfaceHigh = Color(0xFFDCE1EE)
val LightSurfaceHighest = Color(0xFFD2D8E8)
val LightOnSurface = Color(0xFF171B24)
val LightOnSurfaceVariant = Color(0xFF434857)
val LightOutline = Color(0xFF737887)
val LightOutlineVariant = Color(0xFFC2C7D6)

fun tierColor(tier: String): Color = when (tier.lowercase()) {
    "legend" -> TierLegendColor
    "grand" -> TierGrandColor
    "exquisite" -> TierExquisiteColor
    "deluxe" -> TierDeluxeColor
    else -> TierStandardColor
}

private val StatBarSolidColors = listOf(
    TierExquisiteColor,
    CyanPrimary,
    EmeraldPrimary,
    TierGrandColor,
    TierLegendColor,
    IndigoPrimary,
    TierStandardColor,
)

fun statBarSolidColor(label: String, index: Int): Color = when (label.lowercase()) {
    "legend" -> TierLegendColor
    "grand" -> TierGrandColor
    "exquisite" -> TierExquisiteColor
    "deluxe" -> TierDeluxeColor
    else -> StatBarSolidColors[index % StatBarSolidColors.size]
}
