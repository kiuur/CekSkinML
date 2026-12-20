package com.example.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")

fun formatCount(value: Int): String = NumberFormat.getIntegerInstance(idLocale).format(value)

fun formatCompactCount(value: Int): String = when {
    value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 10_000 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> NumberFormat.getIntegerInstance(idLocale).format(value)
}

fun formatDurationMs(ms: Long?): String {
    if (ms == null || ms <= 0L) return "-"
    return if (ms >= 1000L) {
        String.format(Locale.US, "%.1fs", ms / 1000.0)
    } else {
        "${ms}ms"
    }
}

fun formatRelativeTime(timestampMs: Long): String {
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val minutes = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        minutes < 1 -> "Baru saja"
        minutes < 60 -> "$minutes menit lalu"
        hours < 24 -> "$hours jam lalu"
        days < 7 -> "$days hari lalu"
        else -> SimpleDateFormat("d MMM yyyy", idLocale).format(Date(timestampMs))
    }
}

fun formatObtainedDate(unixSeconds: Long?): String? {
    if (unixSeconds == null || unixSeconds <= 0L) return null
    val millis = if (unixSeconds < 10_000_000_000L) unixSeconds * 1000L else unixSeconds
    return SimpleDateFormat("d MMM yyyy", idLocale).format(Date(millis))
}

fun regionFlagEmoji(regionCode: String?): String {
    if (regionCode.isNullOrBlank() || regionCode.length != 2) return ""
    val upper = regionCode.uppercase(Locale.US)
    val first = Character.codePointAt(upper, 0) - 0x41 + 0x1F1E6
    val second = Character.codePointAt(upper, 1) - 0x41 + 0x1F1E6
    return String(Character.toChars(first)) + String(Character.toChars(second))
}
