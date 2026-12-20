package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "archive_stalk_settings")

enum class ThemeMode { SYSTEM, DARK, LIGHT }

enum class AppColorPalette(val label: String) {
    BLUE("Biru"),
    RED("Merah"),
    YELLOW("Kuning"),
    PURPLE("Ungu"),
}

enum class SkinViewMode { CAROUSEL, LIST }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val colorPalette: AppColorPalette = AppColorPalette.BLUE,
    val dynamicColor: Boolean = false,
    val showPlayerBio: Boolean = true,
    val showLatencyBadge: Boolean = true,
    val saveHistoryEnabled: Boolean = true,
    val skinCardZoomEffect: Boolean = true,
    val skinViewMode: SkinViewMode = SkinViewMode.CAROUSEL,
    val recentSearchQueries: List<String> = emptyList(),
    val toastSnoozeUntilMillis: Long = 0L,
)

class ThemePreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val SHOW_PLAYER_BIO = booleanPreferencesKey("show_player_bio")
        val SHOW_LATENCY_BADGE = booleanPreferencesKey("show_latency_badge")
        val SAVE_HISTORY = booleanPreferencesKey("save_history")
        val SKIN_ZOOM_EFFECT = booleanPreferencesKey("skin_zoom_effect")
        val SKIN_VIEW_MODE = stringPreferencesKey("skin_view_mode")
        val RECENT_SEARCH_QUERIES = stringPreferencesKey("recent_search_queries")
        val TOAST_SNOOZE_UNTIL = longPreferencesKey("toast_snooze_until")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val mode = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.DARK
        val palette = prefs[Keys.COLOR_PALETTE]?.let { name ->
            AppColorPalette.entries.firstOrNull { it.name == name }
        } ?: AppColorPalette.BLUE
        val skinMode = prefs[Keys.SKIN_VIEW_MODE]?.let { name ->
            SkinViewMode.entries.firstOrNull { it.name == name }
        } ?: SkinViewMode.CAROUSEL
        AppSettings(
            themeMode = mode,
            colorPalette = palette,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            showPlayerBio = prefs[Keys.SHOW_PLAYER_BIO] ?: true,
            showLatencyBadge = prefs[Keys.SHOW_LATENCY_BADGE] ?: true,
            saveHistoryEnabled = prefs[Keys.SAVE_HISTORY] ?: true,
            skinCardZoomEffect = prefs[Keys.SKIN_ZOOM_EFFECT] ?: true,
            skinViewMode = skinMode,
            recentSearchQueries = prefs[Keys.RECENT_SEARCH_QUERIES]
                ?.split("\n")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList(),
            toastSnoozeUntilMillis = prefs[Keys.TOAST_SNOOZE_UNTIL] ?: 0L,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setColorPalette(palette: AppColorPalette) {
        context.settingsDataStore.edit {
            it[Keys.COLOR_PALETTE] = palette.name
            it[Keys.DYNAMIC_COLOR] = false
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setShowPlayerBio(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_PLAYER_BIO] = enabled }
    }

    suspend fun setShowLatencyBadge(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_LATENCY_BADGE] = enabled }
    }

    suspend fun setSaveHistoryEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SAVE_HISTORY] = enabled }
    }

    suspend fun setSkinCardZoomEffect(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SKIN_ZOOM_EFFECT] = enabled }
    }

    suspend fun setSkinViewMode(mode: SkinViewMode) {
        context.settingsDataStore.edit { it[Keys.SKIN_VIEW_MODE] = mode.name }
    }

    suspend fun addRecentSearchQuery(query: String) {
        val clean = query.replace("\n", " ").trim()
        if (clean.isEmpty()) return
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCH_QUERIES]
                ?.split("\n")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
            val updated = (listOf(clean) + current.filterNot { it.equals(clean, ignoreCase = true) })
                .take(10)
            prefs[Keys.RECENT_SEARCH_QUERIES] = updated.joinToString("\n")
        }
    }

    suspend fun removeRecentSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCH_QUERIES]
                ?.split("\n")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
            val updated = current.filterNot { it.equals(clean, ignoreCase = true) }
            if (updated.isEmpty()) {
                prefs.remove(Keys.RECENT_SEARCH_QUERIES)
            } else {
                prefs[Keys.RECENT_SEARCH_QUERIES] = updated.joinToString("\n")
            }
        }
    }

    suspend fun clearRecentSearchQueries() {
        context.settingsDataStore.edit { it.remove(Keys.RECENT_SEARCH_QUERIES) }
    }

    suspend fun setToastSnoozeUntil(epochMillis: Long) {
        context.settingsDataStore.edit { it[Keys.TOAST_SNOOZE_UNTIL] = epochMillis }
    }

    suspend fun resetDefaults() {
        context.settingsDataStore.edit { it.clear() }
    }
}
