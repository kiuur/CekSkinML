package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ArchiveTune default & preset accents
val CrimsonPrimary = Color(0xFFED5564)
val IndigoPrimary = Color(0xFF6366F1)
val CyanPrimary = Color(0xFF06B6D4)
val AmberPrimary = Color(0xFFF59E0B)
val EmeraldPrimary = Color(0xFF10B981)

// Tier colors for skin badges & distribution charts
val TierLegendColor = Color(0xFFEF4444)
val TierGrandColor = Color(0xFFFACC15)
val TierExquisiteColor = Color(0xFFA855F7)
val TierDeluxeColor = Color(0xFF38BDF8)
val TierStandardColor = Color(0xFF94A3B8)

// Dark surfaces (pure black AMOLED canvas with neutral stepped contrast)
val DarkBackground = Color(0xFF000000)
val DarkSurfaceLowest = Color(0xFF000000)
val DarkSurfaceLow = Color(0xFF0A0A0A)
val DarkSurfaceContainer = Color(0xFF111111)
val DarkSurfaceHigh = Color(0xFF181818)
val DarkSurfaceHighest = Color(0xFF222222)
val DarkOnSurface = Color(0xFFF5F5F7)
val DarkOnSurfaceVariant = Color(0xFF9A9AA3)
val DarkOutline = Color(0xFF2E2E32)
val DarkOutlineVariant = Color(0xFF1B1B1E)

// Pure Black (AMOLED) overrides
val BlackBackground = Color(0xFF000000)
val BlackSurfaceLowest = Color(0xFF000000)
val BlackSurfaceLow = Color(0xFF0A0A0A)
val BlackSurfaceContainer = Color(0xFF111111)
val BlackSurfaceHigh = Color(0xFF181818)
val BlackSurfaceHighest = Color(0xFF222222)

// Light surfaces (airy modern neutral gray canvas with crisp pure white cards)
val LightBackground = Color(0xFFF3F3F7)
val LightSurfaceLowest = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFFFFFFF)
val LightSurfaceContainer = Color(0xFFECECF2)
val LightSurfaceHigh = Color(0xFFE3E3EC)
val LightSurfaceHighest = Color(0xFFD7D7E3)
val LightOnSurface = Color(0xFF141418)
val LightOnSurfaceVariant = Color(0xFF636370)
val LightOutline = Color(0xFFC5C5D2)
val LightOutlineVariant = Color(0xFFE2E2EA)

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

