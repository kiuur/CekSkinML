package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Semantic tier colors for skin badges & distribution charts
val TierLegendColor = Color(0xFFD32F2F)
val TierGrandColor = Color(0xFFF59E0B)
val TierExquisiteColor = Color(0xFF9333EA)
val TierDeluxeColor = Color(0xFF0284C7)
val TierStandardColor = Color(0xFF64748B)

// Secondary chart accents
val ChartTeal = Color(0xFF00897B)
val ChartEmerald = Color(0xFF198754)
val ChartIndigo = Color(0xFF3F51B5)

fun tierColor(tier: String): Color = when (tier.lowercase()) {
    "legend" -> TierLegendColor
    "grand" -> TierGrandColor
    "exquisite" -> TierExquisiteColor
    "deluxe" -> TierDeluxeColor
    else -> TierStandardColor
}

private val StatBarSolidColors = listOf(
    TierExquisiteColor,
    ChartTeal,
    ChartEmerald,
    TierGrandColor,
    TierLegendColor,
    ChartIndigo,
    TierStandardColor,
)

fun statBarSolidColor(label: String, index: Int): Color = when (label.lowercase()) {
    "legend" -> TierLegendColor
    "grand" -> TierGrandColor
    "exquisite" -> TierExquisiteColor
    "deluxe" -> TierDeluxeColor
    else -> StatBarSolidColors[index % StatBarSolidColors.size]
}
