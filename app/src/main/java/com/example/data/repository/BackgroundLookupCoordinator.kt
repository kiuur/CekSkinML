package com.example.data.repository

import android.content.Context
import com.example.data.local.ThemePreferences
import com.example.data.remote.SearchPlayerItem
import com.example.service.BackgroundSyncService
import com.example.ui.AppTab
import com.example.ui.SearchUiState
import com.example.ui.StalkUiState
import com.example.ui.SubScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class BackgroundTaskStatus(
    val isSearching: Boolean = false,
    val isStalking: Boolean = false,
    val progressMessage: String = "",
) {
    val isRunning: Boolean get() = isSearching || isStalking
}

class BackgroundLookupCoordinator(
    private val appContext: Context,
    private val repository: StalkRepository,
    private val preferences: ThemePreferences,
    private val applicationScope: CoroutineScope,
    private val isAppInForeground: () -> Boolean,
) {
    companion object {
        const val DEFAULT_SEARCH_LIMIT = 50
        const val DEFAULT_PAGE_SIZE = 10
    }

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _subScreen = MutableStateFlow(SubScreen.NONE)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    private val _userIdInput = MutableStateFlow("")
    val userIdInput: StateFlow<String> = _userIdInput.asStateFlow()

    private val _zoneInput = MutableStateFlow("")
    val zoneInput: StateFlow<String> = _zoneInput.asStateFlow()

    private val _inputError = MutableStateFlow<String?>(null)
    val inputError: StateFlow<String?> = _inputError.asStateFlow()

    private val _uiState = MutableStateFlow<StalkUiState>(StalkUiState.Idle)
    val uiState: StateFlow<StalkUiState> = _uiState.asStateFlow()

    private val _lastSuccessState = MutableStateFlow<StalkUiState.Success?>(null)
    val lastSuccessState: StateFlow<StalkUiState.Success?> = _lastSuccessState.asStateFlow()

    private val _loadingElapsedSeconds = MutableStateFlow(0)
    val loadingElapsedSeconds: StateFlow<Int> = _loadingElapsedSeconds.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchZoneInput = MutableStateFlow("")
    val searchZoneInput: StateFlow<String> = _searchZoneInput.asStateFlow()

    private val _searchPage = MutableStateFlow(1)
    val searchPage: StateFlow<Int> = _searchPage.asStateFlow()

    private val _searchUiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchUiState: StateFlow<SearchUiState> = _searchUiState.asStateFlow()

    private val _skinSearchQuery = MutableStateFlow("")
    val skinSearchQuery: StateFlow<String> = _skinSearchQuery.asStateFlow()

    private val _backgroundTaskStatus = MutableStateFlow(BackgroundTaskStatus())
    val backgroundTaskStatus: StateFlow<BackgroundTaskStatus> = _backgroundTaskStatus.asStateFlow()

    private var timerJob: Job? = null
    private var fetchJob: Job? = null
    private var searchJob: Job? = null

    fun hasActiveWork(): Boolean = _backgroundTaskStatus.value.isRunning

    fun currentProgressText(): String {
        val status = _backgroundTaskStatus.value
        return status.progressMessage.ifBlank {
            when {
                status.isStalking -> "Memeriksa profil & koleksi skin..."
                status.isSearching -> "Mencari pemain..."
                else -> "Memproses permintaan..."
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _subScreen.value = SubScreen.NONE
        _currentTab.value = tab
    }

    fun openStatsSubScreen() {
        _subScreen.value = SubScreen.STATS
    }

    fun openSkinsSubScreen() {
        _subScreen.value = SubScreen.SKINS
    }

    fun navigateBackSubScreen() {
        _subScreen.value = SubScreen.NONE
    }

    fun goHome() {
        _subScreen.value = SubScreen.NONE
        _currentTab.value = AppTab.HOME
    }

    fun returnToHomeIdle() {
        fetchJob?.cancel()
        timerJob?.cancel()
        updateTaskStatus(isStalking = false)
        _subScreen.value = SubScreen.NONE
        _currentTab.value = AppTab.HOME
        _uiState.value = StalkUiState.Idle
    }

    fun restoreActiveProfileFromMiniBar() {
        val last = _lastSuccessState.value ?: return
        _subScreen.value = SubScreen.NONE
        _currentTab.value = AppTab.HOME
        _uiState.value = last
    }

    fun refreshMiniBarProfile() {
        val profile = _lastSuccessState.value?.response?.profile
        if (profile != null) {
            _subScreen.value = SubScreen.NONE
            _currentTab.value = AppTab.HOME
            lookupAccount(profile.id.toString(), profile.zone.toString(), forceRefresh = true)
        } else {
            _subScreen.value = SubScreen.NONE
            _currentTab.value = AppTab.HOME
            refreshCurrent()
        }
    }

    fun onUserIdChange(value: String) {
        _userIdInput.value = value.filter { it.isDigit() }.take(16)
        _inputError.value = null
    }

    fun onZoneChange(value: String) {
        _zoneInput.value = value.filter { it.isDigit() }.take(8)
        _inputError.value = null
    }

    fun clearStalkInputs() {
        _userIdInput.value = ""
        _zoneInput.value = ""
        _inputError.value = null
    }

    fun onSearchQueryChange(value: String) {
        _searchQuery.value = value
        if (!value.trim().all { it.isDigit() } || value.isBlank()) {
            _searchZoneInput.value = ""
        }
    }

    fun onSearchZoneChange(value: String) {
        _searchZoneInput.value = value.filter { it.isDigit() }.take(8)
    }

    fun setSearchPage(page: Int) {
        val state = _searchUiState.value as? SearchUiState.Success ?: return
        val totalPages = ((state.payload.results.size + DEFAULT_PAGE_SIZE - 1) / DEFAULT_PAGE_SIZE).coerceAtLeast(1)
        _searchPage.value = page.coerceIn(1, totalPages)
    }

    fun updateSkinSearchQuery(query: String) {
        _skinSearchQuery.value = query
    }

    fun searchFromHistoryChip(query: String) {
        _searchQuery.value = query
        _searchZoneInput.value = ""
        _subScreen.value = SubScreen.NONE
        _currentTab.value = AppTab.SEARCH
        submitSearchOrStalk()
    }

    fun submitSearchOrStalk() {
        val q = _searchQuery.value.trim()
        val zone = _searchZoneInput.value.trim()
        if (q.isEmpty()) {
            _searchUiState.value = SearchUiState.Error("Masukkan nickname atau User ID terlebih dahulu.")
            return
        }

        if (q.all { it.isDigit() } && zone.isNotEmpty()) {
            _subScreen.value = SubScreen.NONE
            _currentTab.value = AppTab.HOME
            lookupAccount(userId = q, zone = zone, forceRefresh = false)
            return
        }

        searchJob?.cancel()
        searchJob = applicationScope.launch {
            val saveHistory = runCatching { preferences.settings.first().saveHistoryEnabled }.getOrDefault(true)
            if (saveHistory) {
                preferences.addRecentSearchQuery(q)
            }

            _searchPage.value = 1
            _searchUiState.value = SearchUiState.Loading
            updateTaskStatus(
                isSearching = true,
                customMessage = "Mencari \"$q\" di latar belakang...",
            )
            BackgroundSyncService.start(appContext)

            val result = repository.searchPlayers(q, DEFAULT_SEARCH_LIMIT)
            val newState = when (result) {
                is SearchResult.Success -> SearchUiState.Success(
                    payload = result.payload,
                    fallbackFrom = result.fallbackFrom,
                    fallbackUsed = result.fallbackUsed,
                )
                is SearchResult.Error -> SearchUiState.Error(result.message)
            }
            _searchUiState.value = newState
            updateTaskStatus(isSearching = false)

            if (!isAppInForeground()) {
                val (title, body) = when (newState) {
                    is SearchUiState.Success -> {
                        val count = newState.payload.results.size
                        "Pencarian \"$q\" selesai" to if (count > 0) {
                            "Ditemukan $count pemain. Ketuk untuk melihat hasil."
                        } else {
                            "Tidak ada pemain yang cocok untuk \"$q\"."
                        }
                    }
                    is SearchUiState.Error -> "Pencarian \"$q\" gagal" to newState.message
                    else -> null to null
                }
                if (title != null && body != null) {
                    BackgroundSyncService.postCompletionNotificationIfAllowed(appContext, title, body)
                }
            }
        }
    }

    fun inspectSearchedPlayer(player: SearchPlayerItem) {
        _subScreen.value = SubScreen.NONE
        _currentTab.value = AppTab.HOME
        lookupAccount(
            userId = player.playerId.toString(),
            zone = player.resolvedZone.toString(),
            forceRefresh = false,
        )
    }

    fun submitDirectStalk() {
        val uid = _userIdInput.value.trim()
        val zone = _zoneInput.value.trim()
        if (uid.isEmpty() || zone.isEmpty()) {
            _inputError.value = "Masukkan User ID dan Zone ID terlebih dahulu."
            return
        }
        _inputError.value = null
        _subScreen.value = SubScreen.NONE
        _currentTab.value = AppTab.HOME
        lookupAccount(uid, zone, forceRefresh = false)
    }

    fun refreshCurrent() {
        val current = _uiState.value
        val uid = when (current) {
            is StalkUiState.Success -> current.response.profile?.id?.toString() ?: _userIdInput.value
            is StalkUiState.Error -> current.userId
            else -> _userIdInput.value
        }
        val zone = when (current) {
            is StalkUiState.Success -> current.response.profile?.zone?.toString() ?: _zoneInput.value
            is StalkUiState.Error -> current.zone
            else -> _zoneInput.value
        }
        if (uid.isNotBlank() && zone.isNotBlank()) {
            lookupAccount(uid, zone, forceRefresh = true)
        }
    }

    fun lookupAccount(userId: String, zone: String, forceRefresh: Boolean) {
        fetchJob?.cancel()
        timerJob?.cancel()
        _skinSearchQuery.value = ""

        fetchJob = applicationScope.launch {
            _loadingElapsedSeconds.value = 0
            _uiState.value = StalkUiState.Loading(userId = userId, zone = zone)
            updateTaskStatus(
                isStalking = true,
                customMessage = "Memeriksa akun $userId ($zone) & daftar skin...",
            )
            BackgroundSyncService.start(appContext)

            timerJob = launch {
                var secs = 0
                while (true) {
                    delay(1000L)
                    secs += 1
                    if (_uiState.value is StalkUiState.Loading) {
                        _loadingElapsedSeconds.value = secs
                    } else {
                        break
                    }
                }
            }

            val saveHistory = runCatching { preferences.settings.first().saveHistoryEnabled }.getOrDefault(true)
            val result = repository.fetchAccount(
                userId = userId,
                zone = zone,
                forceRefresh = forceRefresh,
                saveToHistory = saveHistory,
            )
            timerJob?.cancel()

            val nextState = when (result) {
                is StalkResult.Success -> StalkUiState.Success(
                    response = result.data,
                    fromLocalCache = result.fromLocalCache,
                )
                is StalkResult.Error -> StalkUiState.Error(
                    userId = userId,
                    zone = zone,
                    message = result.message,
                )
            }
            if (nextState is StalkUiState.Success) {
                _lastSuccessState.value = nextState
            }
            _uiState.value = nextState
            updateTaskStatus(isStalking = false)

            if (!isAppInForeground()) {
                when (nextState) {
                    is StalkUiState.Success -> {
                        val profile = nextState.response.profile
                        val nick = profile?.nickname?.ifBlank { userId } ?: userId
                        val skinCount = profile?.skinsTotal ?: nextState.response.skins.size
                        BackgroundSyncService.postCompletionNotificationIfAllowed(
                            context = appContext,
                            title = "Profil $nick siap dilihat",
                            body = "$skinCount skin berhasil dimuat. Ketuk untuk membuka.",
                        )
                    }
                    is StalkUiState.Error -> {
                        BackgroundSyncService.postCompletionNotificationIfAllowed(
                            context = appContext,
                            title = "Pemeriksaan $userId ($zone) gagal",
                            body = nextState.message,
                        )
                    }
                    else -> Unit
                }
            }
        }
    }

    fun openFromHistory(entry: com.example.data.local.StalkHistoryEntity) {
        fetchJob?.cancel()
        timerJob?.cancel()
        updateTaskStatus(isStalking = false)
        _skinSearchQuery.value = ""
        _subScreen.value = SubScreen.NONE
        _currentTab.value = AppTab.HOME

        applicationScope.launch {
            val result = repository.loadCachedSnapshot(entry)
            val nextState = when (result) {
                is StalkResult.Success -> StalkUiState.Success(
                    response = result.data,
                    fromLocalCache = true,
                )
                is StalkResult.Error -> StalkUiState.Error(
                    userId = entry.userId,
                    zone = entry.zone,
                    message = result.message,
                )
            }
            if (nextState is StalkUiState.Success) {
                _lastSuccessState.value = nextState
            }
            _uiState.value = nextState
        }
    }

    @Synchronized
    private fun updateTaskStatus(
        isSearching: Boolean = _backgroundTaskStatus.value.isSearching,
        isStalking: Boolean = _backgroundTaskStatus.value.isStalking,
        customMessage: String? = null,
    ) {
        val msg = when {
            customMessage != null && (isSearching || isStalking) -> customMessage
            isStalking -> "Memeriksa profil & koleksi skin..."
            isSearching -> "Mencari pemain..."
            else -> ""
        }
        _backgroundTaskStatus.value = BackgroundTaskStatus(
            isSearching = isSearching,
            isStalking = isStalking,
            progressMessage = msg,
        )
    }
}
