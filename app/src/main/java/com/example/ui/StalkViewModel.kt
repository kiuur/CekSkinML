package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppColorPalette
import com.example.data.local.AppSettings
import com.example.data.local.SkinViewMode
import com.example.data.local.StalkHistoryEntity
import com.example.data.local.ThemeMode
import com.example.data.local.ThemePreferences
import com.example.data.remote.SearchApiResponse
import com.example.data.remote.SearchPlayerItem
import com.example.data.remote.SkinItem
import com.example.data.remote.StalkResponse
import com.example.data.repository.BackgroundLookupCoordinator
import com.example.data.repository.StalkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StalkUiState {
    data object Idle : StalkUiState
    data class Loading(
        val userId: String,
        val zone: String,
    ) : StalkUiState

    data class Success(
        val response: StalkResponse,
        val fromLocalCache: Boolean,
    ) : StalkUiState

    data class Error(
        val userId: String,
        val zone: String,
        val message: String,
    ) : StalkUiState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(
        val payload: SearchApiResponse,
        val fallbackFrom: String? = null,
        val fallbackUsed: String? = null,
    ) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

enum class AppTab(val route: String) {
    HOME("home"),
    SEARCH("search"),
    HISTORY("history"),
    SETTINGS("settings"),
}

enum class SubScreen {
    NONE,
    STATS,
    SKINS,
}

class StalkViewModel(
    private val repository: StalkRepository,
    private val preferences: ThemePreferences,
    private val coordinator: BackgroundLookupCoordinator,
) : ViewModel() {

    companion object {
        const val DEFAULT_SEARCH_LIMIT = BackgroundLookupCoordinator.DEFAULT_SEARCH_LIMIT
        const val DEFAULT_PAGE_SIZE = BackgroundLookupCoordinator.DEFAULT_PAGE_SIZE
    }

    val currentTab: StateFlow<AppTab> = coordinator.currentTab
    val subScreen: StateFlow<SubScreen> = coordinator.subScreen
    val userIdInput: StateFlow<String> = coordinator.userIdInput
    val zoneInput: StateFlow<String> = coordinator.zoneInput
    val inputError: StateFlow<String?> = coordinator.inputError
    val uiState: StateFlow<StalkUiState> = coordinator.uiState
    val lastSuccessState: StateFlow<StalkUiState.Success?> = coordinator.lastSuccessState
    val loadingElapsedSeconds: StateFlow<Int> = coordinator.loadingElapsedSeconds
    val searchQuery: StateFlow<String> = coordinator.searchQuery
    val searchZoneInput: StateFlow<String> = coordinator.searchZoneInput
    val searchPage: StateFlow<Int> = coordinator.searchPage
    val searchUiState: StateFlow<SearchUiState> = coordinator.searchUiState
    val skinSearchQuery: StateFlow<String> = coordinator.skinSearchQuery

    private val _selectedSkin = MutableStateFlow<SkinItem?>(null)
    val selectedSkin: StateFlow<SkinItem?> = _selectedSkin.asStateFlow()

    private val _historyFavOnly = MutableStateFlow(false)
    val historyFavOnly: StateFlow<Boolean> = _historyFavOnly.asStateFlow()

    private val _settingsLoaded = MutableStateFlow(false)
    val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

    val settings: StateFlow<AppSettings> = preferences.settings
        .onEach { _settingsLoaded.value = true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings(),
        )

    val allHistory: StateFlow<List<StalkHistoryEntity>> = repository.historyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val filteredHistory: StateFlow<List<StalkHistoryEntity>> = combine(
        allHistory,
        _historyFavOnly,
    ) { items, favOnly ->
        if (favOnly) items.filter { it.isFavorite } else items
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun hasActiveOrFinishedSession(): Boolean {
        return coordinator.hasActiveWork() ||
            uiState.value !is StalkUiState.Idle ||
            searchUiState.value !is SearchUiState.Idle
    }

    fun selectTab(tab: AppTab) = coordinator.selectTab(tab)

    fun openStatsSubScreen() = coordinator.openStatsSubScreen()

    fun openSkinsSubScreen() = coordinator.openSkinsSubScreen()

    fun navigateBackSubScreen() = coordinator.navigateBackSubScreen()

    fun goHome() = coordinator.goHome()

    fun returnToHomeIdle() = coordinator.returnToHomeIdle()

    fun restoreActiveProfileFromMiniBar() = coordinator.restoreActiveProfileFromMiniBar()

    fun refreshMiniBarProfile() = coordinator.refreshMiniBarProfile()

    fun searchFromHistoryChip(query: String) = coordinator.searchFromHistoryChip(query)

    fun removeRecentSearchQuery(query: String) {
        viewModelScope.launch { preferences.removeRecentSearchQuery(query) }
    }

    fun clearRecentSearchQueries() {
        viewModelScope.launch { preferences.clearRecentSearchQueries() }
    }

    fun onSearchQueryChange(value: String) = coordinator.onSearchQueryChange(value)

    fun onSearchZoneChange(value: String) = coordinator.onSearchZoneChange(value)

    fun setSearchPage(page: Int) = coordinator.setSearchPage(page)

    fun submitSearchOrStalk() = coordinator.submitSearchOrStalk()

    fun inspectSearchedPlayer(player: SearchPlayerItem) = coordinator.inspectSearchedPlayer(player)

    fun onUserIdChange(value: String) = coordinator.onUserIdChange(value)

    fun onZoneChange(value: String) = coordinator.onZoneChange(value)

    fun clearStalkInputs() = coordinator.clearStalkInputs()

    fun submitDirectStalk() = coordinator.submitDirectStalk()

    fun refreshCurrent() = coordinator.refreshCurrent()

    fun lookupAccount(userId: String, zone: String, forceRefresh: Boolean) =
        coordinator.lookupAccount(userId, zone, forceRefresh)

    fun parseHistorySnapshot(entry: StalkHistoryEntity): StalkResponse? {
        return repository.parseSnapshot(entry)
    }

    fun openFromHistory(entry: StalkHistoryEntity) = coordinator.openFromHistory(entry)

    fun toggleFavorite(userId: String, zone: String, currentFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(userId, zone, currentFav)
        }
    }

    fun deleteHistory(accountKey: String) {
        viewModelScope.launch {
            repository.deleteHistory(accountKey)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
        }
    }

    fun setHistoryFavOnly(favOnly: Boolean) {
        _historyFavOnly.value = favOnly
    }

    fun updateSkinSearchQuery(query: String) = coordinator.updateSkinSearchQuery(query)

    fun openSkinDetail(skin: SkinItem) {
        _selectedSkin.value = skin
    }

    fun closeSkinDetail() {
        _selectedSkin.value = null
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setColorPalette(palette: AppColorPalette) {
        viewModelScope.launch { preferences.setColorPalette(palette) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferences.setDynamicColor(enabled) }
    }

    fun setSkinViewMode(mode: SkinViewMode) {
        viewModelScope.launch { preferences.setSkinViewMode(mode) }
    }

    fun setShowPlayerBio(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowPlayerBio(enabled) }
    }

    fun setShowLatencyBadge(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowLatencyBadge(enabled) }
    }

    fun setSaveHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setSaveHistoryEnabled(enabled) }
    }

    fun setSkinCardZoomEffect(enabled: Boolean) {
        viewModelScope.launch { preferences.setSkinCardZoomEffect(enabled) }
    }

    fun snoozeStartupToasts(days: Int) {
        val now = System.currentTimeMillis()
        val until = now + (days.toLong() * 24L * 60L * 60L * 1000L)
        viewModelScope.launch { preferences.setToastSnoozeUntil(until) }
    }

    fun resetStartupToastSnooze() {
        viewModelScope.launch { preferences.setToastSnoozeUntil(0L) }
    }

    fun resetSettings() {
        viewModelScope.launch {
            preferences.resetDefaults()
        }
    }

    class Factory(
        private val repository: StalkRepository,
        private val preferences: ThemePreferences,
        private val coordinator: BackgroundLookupCoordinator,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StalkViewModel(repository, preferences, coordinator) as T
        }
    }
}
