package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.example.network.NetworkMonitor
import com.example.security.SecurityBlockedScreen
import com.example.security.SecurityGuard
import com.example.security.SecurityReport
import com.example.ui.AppTab
import com.example.ui.StalkUiState
import com.example.ui.StalkViewModel
import com.example.ui.SubScreen
import com.example.ui.components.ActiveProfileMiniBar
import com.example.ui.components.EdgeBlurPosition
import com.example.ui.components.GlassNavItem
import com.example.ui.components.LaunchSplashOverlay
import com.example.ui.components.LiquidCursorState
import com.example.ui.components.NoInternetScreen
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.LiquidGlassRegion
import com.example.ui.components.LiquidGlassTouchCursorOverlay
import com.example.ui.components.LocalLiquidGlassRegions
import com.example.ui.components.LocalUnifiedGlassActive
import com.example.ui.components.ScrollEdgeBlurOverlay
import com.example.ui.components.SkinDetailBottomSheet
import com.example.ui.components.StartupToastOverlay
import com.example.ui.components.UnifiedLiquidGlassOverlay
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkinsScreen
import com.example.ui.screens.StalkScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.ArchiveStalkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.exp

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val appDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(AppTab.SEARCH, R.string.nav_search, Icons.Rounded.Search, Icons.Outlined.Search),
    NavDestination(AppTab.HISTORY, R.string.nav_history, Icons.Rounded.History, Icons.Outlined.History),
    NavDestination(AppTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings),
)

class MainActivity : ComponentActivity() {
    private var securityReport by mutableStateOf<SecurityReport?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshSecurityCheck()

        val app = application as Kk6ayApplication

        setContent {
            val viewModel: StalkViewModel = viewModel(
                factory = StalkViewModel.Factory(
                    repository = app.repository,
                    preferences = app.preferences,
                    coordinator = app.coordinator,
                ),
            )
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val settingsLoaded by viewModel.settingsLoaded.collectAsStateWithLifecycle()

            ArchiveStalkTheme(
                themeMode = settings.themeMode,
                colorPalette = settings.colorPalette,
                dynamicColor = settings.dynamicColor,
            ) {
                val activeSecurityReport = securityReport
                if (activeSecurityReport?.isBlocked == true) {
                    SecurityBlockedScreen(
                        report = activeSecurityReport,
                        onRecheck = { refreshSecurityCheck() },
                        onExit = { finishAffinity() },
                    )
                    return@ArchiveStalkTheme
                }

                var manualOnlineOverride by remember { mutableStateOf<Boolean?>(null) }
                val observedOnline by remember { NetworkMonitor.observeOnline(this@MainActivity) }
                    .collectAsStateWithLifecycle(initialValue = NetworkMonitor.isOnline(this@MainActivity))
                val isOnline = manualOnlineOverride ?: observedOnline

                LaunchedEffect(observedOnline) {
                    manualOnlineOverride = null
                }

                if (!isOnline) {
                    NoInternetScreen(
                        onRetry = {
                            manualOnlineOverride = NetworkMonitor.isOnline(this@MainActivity)
                        },
                    )
                    return@ArchiveStalkTheme
                }

                var showLaunchSplash by remember { mutableStateOf(!viewModel.hasActiveOrFinishedSession()) }
                var autoToastChecked by remember { mutableStateOf(false) }
                var showStartupToasts by remember { mutableStateOf(false) }
                val rootSnackbarHost = remember { SnackbarHostState() }
                val rootScope = rememberCoroutineScope()
                val backdropLayer = rememberGraphicsLayer()
                var backdropOffsetInRoot by remember { mutableStateOf(Offset.Zero) }
                val glassRegions = remember { mutableStateMapOf<Any, LiquidGlassRegion>() }

                val cursorState = remember { LiquidCursorState() }
                var rootSize by remember { mutableStateOf(IntSize.Zero) }

                LaunchedEffect(Unit) {
                    var lastNanos = 0L
                    while (coroutineContext.isActive) {
                        withFrameNanos { frameNanos ->
                            if (rootSize.width <= 0 || rootSize.height <= 0) {
                                lastNanos = frameNanos
                                return@withFrameNanos
                            }
                            val target = if (cursorState.targetPosition == Offset.Unspecified) {
                                Offset(rootSize.width * 0.5f, rootSize.height * 0.56f)
                            } else {
                                cursorState.targetPosition
                            }
                            val current = cursorState.renderedPosition
                            if (current == Offset.Unspecified) {
                                cursorState.renderedPosition = target
                                lastNanos = frameNanos
                                return@withFrameNanos
                            }

                            val dt = if (lastNanos == 0L) 0.016f
                            else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                            lastNanos = frameNanos

                            val diff = target - current
                            val dist = diff.getDistance()
                            if (dist <= 0.35f) {
                                if (current != target) {
                                    cursorState.renderedPosition = target
                                }
                            } else if (cursorState.isDragging) {
                                val factor = 1f - exp(-46f * dt)
                                cursorState.renderedPosition = current + diff * factor
                            } else {
                                val factor = 1f - exp(-11f * dt)
                                cursorState.renderedPosition = current + diff * factor
                            }
                        }
                    }
                }

                androidx.compose.runtime.LaunchedEffect(showLaunchSplash, settingsLoaded) {
                    if (!showLaunchSplash && settingsLoaded && !autoToastChecked) {
                        autoToastChecked = true
                        if (System.currentTimeMillis() >= settings.toastSnoozeUntilMillis) {
                            delay(240L)
                            showStartupToasts = true
                        }
                    }
                }

                CompositionLocalProvider(
                    LocalLiquidGlassRegions provides glassRegions,
                    LocalUnifiedGlassActive provides (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU),
                ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { rootSize = it }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                var activeId: PointerId? = null
                                var downPos = Offset.Zero
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val tracked = activeId?.let { id ->
                                        event.changes.firstOrNull { it.id == id && it.pressed }
                                    } ?: event.changes.firstOrNull { it.pressed }

                                    if (tracked != null) {
                                        if (!cursorState.isPressed || tracked.id != activeId) {
                                            activeId = tracked.id
                                            downPos = tracked.position
                                            cursorState.isPressed = true
                                            cursorState.isDragging = false
                                            cursorState.pulseCount += 1
                                        }
                                        cursorState.targetPosition = tracked.position
                                        if ((tracked.position - downPos).getDistance() > 6f) {
                                            cursorState.isDragging = true
                                        }
                                    } else {
                                        activeId = null
                                        cursorState.isPressed = false
                                        cursorState.isDragging = false
                                    }
                                }
                            }
                        },
                ) {
                    Kk6ayApp(
                        viewModel = viewModel,
                        snackbarHostState = rootSnackbarHost,
                        backdropLayer = backdropLayer,
                        backdropOffsetInRoot = backdropOffsetInRoot,
                        onBackdropPositioned = { backdropOffsetInRoot = it },
                        cursorState = cursorState,
                        drawRootCursor = !showLaunchSplash && !showStartupToasts,
                        onOpenStartupToasts = {
                            viewModel.resetStartupToastSnooze()
                            showStartupToasts = true
                        },
                    )
                    LaunchSplashOverlay(
                        visible = showLaunchSplash,
                        onFinished = { showLaunchSplash = false },
                    )
                    StartupToastOverlay(
                        visible = showStartupToasts,
                        onDismiss = { showStartupToasts = false },
                        onSnoozeFiveDays = {
                            viewModel.snoozeStartupToasts(5)
                            showStartupToasts = false
                        },
                        onShowFeedback = { message ->
                            rootScope.launch {
                                rootSnackbarHost.currentSnackbarData?.dismiss()
                                rootSnackbarHost.showSnackbar(message)
                            }
                        },
                        cursorState = cursorState,
                        backdropLayer = backdropLayer,
                        backdropOffsetInRoot = backdropOffsetInRoot,
                    )
                    if (!showLaunchSplash && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                        LiquidGlassTouchCursorOverlay(
                            cursorState = cursorState,
                            backdropLayer = backdropLayer,
                            backdropOffsetInRoot = backdropOffsetInRoot,
                            targetLayer = if (showStartupToasts) 1 else 0,
                        )
                    }
                }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshSecurityCheck()
    }

    private fun refreshSecurityCheck() {
        securityReport = SecurityGuard.inspect(this)
    }
}

@OptIn(ExperimentalCoilApi::class)
@Composable
private fun Kk6ayApp(
    viewModel: StalkViewModel,
    snackbarHostState: SnackbarHostState,
    backdropLayer: GraphicsLayer,
    backdropOffsetInRoot: Offset,
    onBackdropPositioned: (Offset) -> Unit,
    cursorState: LiquidCursorState,
    drawRootCursor: Boolean,
    onOpenStartupToasts: () -> Unit,
) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val subScreen by viewModel.subScreen.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val loadingElapsedSeconds by viewModel.loadingElapsedSeconds.collectAsStateWithLifecycle()
    val userIdInput by viewModel.userIdInput.collectAsStateWithLifecycle()
    val zoneInput by viewModel.zoneInput.collectAsStateWithLifecycle()
    val inputError by viewModel.inputError.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchZoneInput by viewModel.searchZoneInput.collectAsStateWithLifecycle()
    val searchPage by viewModel.searchPage.collectAsStateWithLifecycle()
    val searchUiState by viewModel.searchUiState.collectAsStateWithLifecycle()
    val skinSearchQuery by viewModel.skinSearchQuery.collectAsStateWithLifecycle()
    val selectedSkin by viewModel.selectedSkin.collectAsStateWithLifecycle()
    val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
    val filteredHistory by viewModel.filteredHistory.collectAsStateWithLifecycle()
    val historyFavOnly by viewModel.historyFavOnly.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    var askedNotificationPermission by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    val requestNotificationPermissionIfNeeded: () -> Unit = {
        if (!askedNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                askedNotificationPermission = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val showToast: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val activeResponse = (uiState as? StalkUiState.Success)?.response
    val activeProfile = activeResponse?.profile
    val currentFavorite = remember(allHistory, activeProfile) {
        if (activeProfile == null) false
        else allHistory.firstOrNull {
            it.accountKey == "${activeProfile.id}_${activeProfile.zone}"
        }?.isFavorite ?: false
    }
    val favoriteAccounts = remember(allHistory) { allHistory.filter { it.isFavorite } }
    val statsSubtitle = remember(favoriteAccounts) {
        if (favoriteAccounts.isNotEmpty()) {
            "${favoriteAccounts.size} akun favorit siap dilihat"
        } else {
            "Tandai akun favorit untuk melihat statistiknya"
        }
    }

    when {
        subScreen != SubScreen.NONE -> BackHandler { viewModel.navigateBackSubScreen() }
        currentTab == AppTab.HOME && uiState !is StalkUiState.Idle -> BackHandler { viewModel.returnToHomeIdle() }
        currentTab != AppTab.HOME -> BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    selectedSkin?.let { skin ->
        SkinDetailBottomSheet(
            skin = skin,
            onDismiss = viewModel::closeSkinDetail,
            onCopied = showToast,
        )
    }

    val showNavChrome = subScreen == SubScreen.NONE

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            snackbarHost = {},
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { _ ->
            val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.055f else 0.06f)
            val tertiaryGlow = MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark) 0.04f else 0.045f)
            val patternLineColor = MaterialTheme.colorScheme.onBackground.copy(alpha = if (isDark) 0.032f else 0.042f)
            val patternDotColor = MaterialTheme.colorScheme.onBackground.copy(alpha = if (isDark) 0.065f else 0.07f)
            val patternAccentColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.085f else 0.075f)
            val patternTertiaryColor = MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark) 0.07f else 0.06f)
            val shouldRecordBackdrop = !useRail && showNavChrome

            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { coords ->
                            onBackdropPositioned(coords.positionInRoot())
                        }
                        .drawWithContent {
                            backdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(backdropLayer)
                        },
                ) {
                    // Ambient radial glow orbs + subtle architectural motifs so Liquid Glass & edge blurs refract rich texture
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primaryGlow, Color.Transparent),
                                center = Offset(size.width * 0.15f, size.height * 0.08f),
                                radius = size.width * 0.85f,
                            ),
                            center = Offset(size.width * 0.15f, size.height * 0.08f),
                            radius = size.width * 0.85f,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(tertiaryGlow, Color.Transparent),
                                center = Offset(size.width * 0.88f, size.height * 0.88f),
                                radius = size.width * 0.78f,
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.88f),
                            radius = size.width * 0.78f,
                        )

                        // 1. Fine diagonal architectural diamond lattice
                        val pitchPx = 56.dp.toPx()
                        val maxSpan = size.width + size.height
                        var offset = -size.height
                        while (offset <= maxSpan) {
                            drawLine(
                                color = patternLineColor,
                                start = Offset(offset, 0f),
                                end = Offset(offset + size.height, size.height),
                                strokeWidth = 0.85f,
                            )
                            drawLine(
                                color = patternLineColor,
                                start = Offset(offset, size.height),
                                end = Offset(offset + size.height, 0f),
                                strokeWidth = 0.85f,
                            )
                            offset += pitchPx
                        }

                        // 2. Micro dot-matrix accents on staggered grid coordinates
                        val dotStep = 44.dp.toPx()
                        var row = 0
                        var y = dotStep * 0.6f
                        while (y < size.height) {
                            var col = 0
                            var x = dotStep * 0.5f + if (row % 2 == 1) dotStep * 0.5f else 0f
                            while (x < size.width) {
                                val isAccentNode = (row + col) % 7 == 0
                                drawCircle(
                                    color = if (isAccentNode) patternAccentColor else patternDotColor,
                                    radius = if (isAccentNode) 1.7.dp.toPx() else 1.05.dp.toPx(),
                                    center = Offset(x, y),
                                )
                                x += dotStep
                                col++
                            }
                            y += dotStep
                            row++
                        }

                        // 3. Subtle orbital corner arcs
                        val topRightCenter = Offset(size.width * 0.96f, size.height * 0.11f)
                        drawCircle(
                            color = patternAccentColor,
                            radius = 128.dp.toPx(),
                            center = topRightCenter,
                            style = Stroke(width = 1.dp.toPx()),
                        )
                        drawCircle(
                            color = patternLineColor,
                            radius = 178.dp.toPx(),
                            center = topRightCenter,
                            style = Stroke(width = 0.9.dp.toPx()),
                        )

                        val lowerLeftCenter = Offset(size.width * 0.04f, size.height * 0.78f)
                        drawCircle(
                            color = patternTertiaryColor,
                            radius = 112.dp.toPx(),
                            center = lowerLeftCenter,
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        // 4. Minimal 4-point star sparkles tucked in negative space
                        drawFourPointSparkle(
                            center = Offset(size.width * 0.87f, size.height * 0.21f),
                            outerRadius = 7.dp.toPx(),
                            color = patternAccentColor.copy(alpha = patternAccentColor.alpha * 1.4f),
                        )
                        drawFourPointSparkle(
                            center = Offset(size.width * 0.14f, size.height * 0.42f),
                            outerRadius = 5.5.dp.toPx(),
                            color = patternTertiaryColor.copy(alpha = patternTertiaryColor.alpha * 1.35f),
                        )
                        drawFourPointSparkle(
                            center = Offset(size.width * 0.79f, size.height * 0.72f),
                            outerRadius = 6.dp.toPx(),
                            color = patternAccentColor.copy(alpha = patternAccentColor.alpha * 1.25f),
                        )
                    }

                    Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && showNavChrome) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        appDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_${dest.tab.route}"),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 880.dp)

                    AnimatedContent(
                        targetState = subScreen to currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen_content",
                        modifier = contentModifier,
                    ) { (sub, tab) ->
                        when (sub) {
                            SubScreen.STATS -> StatsScreen(
                                favoriteAccounts = favoriteAccounts,
                                parseSnapshot = viewModel::parseHistorySnapshot,
                                onOpenFavoriteInHome = viewModel::openFromHistory,
                                onBack = viewModel::navigateBackSubScreen,
                                onGoToHome = viewModel::goHome,
                            )

                            SubScreen.SKINS -> SkinsScreen(
                                response = activeResponse,
                                searchQuery = skinSearchQuery,
                                zoomEffect = settings.skinCardZoomEffect,
                                skinViewMode = settings.skinViewMode,
                                onSkinViewModeChange = viewModel::setSkinViewMode,
                                onQueryChange = viewModel::updateSkinSearchQuery,
                                onSkinClick = viewModel::openSkinDetail,
                                onBack = viewModel::navigateBackSubScreen,
                                onGoToHome = viewModel::goHome,
                                onShowToast = showToast,
                            )

                            SubScreen.NONE -> when (tab) {
                                AppTab.HOME -> StalkScreen(
                                    uiState = uiState,
                                    loadingElapsedSeconds = loadingElapsedSeconds,
                                    userIdInput = userIdInput,
                                    zoneInput = zoneInput,
                                    inputError = inputError,
                                    recentHistory = allHistory,
                                    recentSearchQueries = settings.recentSearchQueries,
                                    isCurrentFavorite = currentFavorite,
                                    showPlayerBio = settings.showPlayerBio,
                                    showLatencyBadge = settings.showLatencyBadge,
                                    skinZoomEffect = settings.skinCardZoomEffect,
                                    skinViewMode = settings.skinViewMode,
                                    onSkinViewModeChange = viewModel::setSkinViewMode,
                                    onUserIdChange = viewModel::onUserIdChange,
                                    onZoneChange = viewModel::onZoneChange,
                                    onClearInputs = viewModel::clearStalkInputs,
                                    onSubmitLookup = {
                                        requestNotificationPermissionIfNeeded()
                                        viewModel.submitDirectStalk()
                                    },
                                    onRefresh = {
                                        requestNotificationPermissionIfNeeded()
                                        viewModel.refreshCurrent()
                                    },
                                    onBackToHome = viewModel::returnToHomeIdle,
                                    onToggleFavorite = { uid, zone ->
                                        viewModel.toggleFavorite(uid, zone, currentFavorite)
                                    },
                                    onGoToSearch = { viewModel.selectTab(AppTab.SEARCH) },
                                    onSearchQueryChipClick = { query ->
                                        requestNotificationPermissionIfNeeded()
                                        viewModel.searchFromHistoryChip(query)
                                    },
                                    onRemoveSearchQuery = viewModel::removeRecentSearchQuery,
                                    onClearSearchQueries = viewModel::clearRecentSearchQueries,
                                    onOpenHistoryEntry = viewModel::openFromHistory,
                                    onViewAllHistory = { viewModel.selectTab(AppTab.HISTORY) },
                                    onViewAllSkins = viewModel::openSkinsSubScreen,
                                    onOpenStats = viewModel::openStatsSubScreen,
                                    onSkinClick = viewModel::openSkinDetail,
                                    onShowToast = showToast,
                                )

                                AppTab.SEARCH -> SearchScreen(
                                    query = searchQuery,
                                    zoneInput = searchZoneInput,
                                    currentPage = searchPage,
                                    showPlayerBio = settings.showPlayerBio,
                                    showLatencyBadge = settings.showLatencyBadge,
                                    uiState = searchUiState,
                                    recentSearchQueries = settings.recentSearchQueries,
                                    onQueryChange = viewModel::onSearchQueryChange,
                                    onZoneChange = viewModel::onSearchZoneChange,
                                    onPageChange = viewModel::setSearchPage,
                                    onSubmit = {
                                        requestNotificationPermissionIfNeeded()
                                        viewModel.submitSearchOrStalk()
                                    },
                                    onPlayerClick = { player ->
                                        requestNotificationPermissionIfNeeded()
                                        viewModel.inspectSearchedPlayer(player)
                                    },
                                    onRecentQueryClick = { query ->
                                        requestNotificationPermissionIfNeeded()
                                        viewModel.searchFromHistoryChip(query)
                                    },
                                    onRemoveRecentQuery = viewModel::removeRecentSearchQuery,
                                    onClearRecentQueries = viewModel::clearRecentSearchQueries,
                                )

                                AppTab.HISTORY -> HistoryScreen(
                                    items = filteredHistory,
                                    favOnly = historyFavOnly,
                                    totalCount = allHistory.size,
                                    onSetFavOnly = viewModel::setHistoryFavOnly,
                                    onOpenEntry = viewModel::openFromHistory,
                                    onToggleFavorite = { entry ->
                                        viewModel.toggleFavorite(entry.userId, entry.zone, entry.isFavorite)
                                    },
                                    onDeleteEntry = viewModel::deleteHistory,
                                    onClearAll = viewModel::clearAllHistory,
                                    onGoToSearch = { viewModel.selectTab(AppTab.SEARCH) },
                                )

                                AppTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    statsSubtitle = statsSubtitle,
                                    historyCount = allHistory.size,
                                    onOpenStats = viewModel::openStatsSubScreen,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSetColorPalette = viewModel::setColorPalette,
                                    onSetDynamicColor = viewModel::setDynamicColor,
                                    onSetShowPlayerBio = viewModel::setShowPlayerBio,
                                    onSetShowLatencyBadge = viewModel::setShowLatencyBadge,
                                    onSetSaveHistoryEnabled = viewModel::setSaveHistoryEnabled,
                                    onSetSkinCardZoomEffect = viewModel::setSkinCardZoomEffect,
                                    onClearImageCache = {
                                        context.imageLoader.memoryCache?.clear()
                                        context.imageLoader.diskCache?.clear()
                                        showToast("Cache gambar dibersihkan")
                                    },
                                    onClearAllHistory = {
                                        viewModel.clearAllHistory()
                                        showToast("Semua riwayat dihapus")
                                    },
                                    onResetSettings = {
                                        viewModel.resetSettings()
                                        showToast("Pengaturan dikembalikan ke bawaan")
                                    },
                                    onShowStartupToasts = onOpenStartupToasts,
                                )
                            }
                        }
                    }
                }
                }
                }

                // Top progressive blur veil when scrolling behind status bar
                ScrollEdgeBlurOverlay(
                    position = EdgeBlurPosition.TOP,
                    height = statusTop + 46.dp,
                    backdropLayer = backdropLayer,
                    backdropOffsetInRoot = backdropOffsetInRoot,
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                // Bottom progressive blur veil so scrolling items melt softly at the bottom edge
                ScrollEdgeBlurOverlay(
                    position = EdgeBlurPosition.BOTTOM,
                    height = navBottom + if (shouldRecordBackdrop) 140.dp else 92.dp,
                    backdropLayer = backdropLayer,
                    backdropOffsetInRoot = backdropOffsetInRoot,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )

                // Unified GPU 2D-SDF Liquid Glass shell + metaball cursor overlay (API 33+)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    UnifiedLiquidGlassOverlay(
                        targetLayer = 0,
                        drawCursor = drawRootCursor,
                        cursorState = cursorState,
                        backdropLayer = backdropLayer,
                        backdropOffsetInRoot = backdropOffsetInRoot,
                    )
                }

                // Floating iPhone-style Liquid Glass Bottom Bar overlay
                if (shouldRecordBackdrop) {
                    val glassItems = appDestinations.map { dest ->
                        GlassNavItem(
                            route = dest.tab.route,
                            label = stringResource(dest.labelRes),
                            selectedIcon = dest.selectedIcon,
                            unselectedIcon = dest.unselectedIcon,
                        )
                    }
                    val selectedIndex = appDestinations.indexOfFirst { it.tab == currentTab }.coerceAtLeast(0)

                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AnimatedVisibility(
                            visible = activeProfile != null && (currentTab == AppTab.SEARCH || currentTab == AppTab.HISTORY),
                            enter = fadeIn() + slideInVertically { it / 2 },
                            exit = fadeOut() + slideOutVertically { it / 2 },
                        ) {
                            activeProfile?.let { profile ->
                                ActiveProfileMiniBar(
                                    profile = profile,
                                    onOpenProfile = { viewModel.selectTab(AppTab.HOME) },
                                    onRefresh = {
                                        viewModel.selectTab(AppTab.HOME)
                                        viewModel.refreshCurrent()
                                    },
                                )
                            }
                        }

                        LiquidGlassBottomBar(
                            items = glassItems,
                            selectedIndex = selectedIndex,
                            onItemSelected = { idx ->
                                viewModel.selectTab(appDestinations[idx].tab)
                            },
                            backdropLayer = backdropLayer,
                            backdropOffsetInRoot = backdropOffsetInRoot,
                        )
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (!useRail && showNavChrome) 96.dp else 18.dp),
                ) { data ->
                    LiquidGlassContainer(
                        shape = CircleShape,
                        glassLayer = 0,
                        backdropLayer = backdropLayer,
                        backdropOffsetInRoot = backdropOffsetInRoot,
                        blurRadius = 22.dp,
                        elevation = 10.dp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    outerRadius: Float,
    color: Color,
) {
    val inner = outerRadius * 0.24f
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        quadraticTo(center.x, center.y, center.x + outerRadius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + outerRadius)
        quadraticTo(center.x, center.y, center.x - outerRadius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - outerRadius)
        close()
    }
    drawPath(path = path, color = color)
    drawCircle(
        color = color,
        radius = inner,
        center = center,
    )
}

