package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SkinViewMode
import com.example.data.local.StalkHistoryEntity
import com.example.data.remote.PlayerProfile
import com.example.data.remote.SkinItem
import com.example.data.remote.StalkResponse
import com.example.ui.StalkUiState
import com.example.ui.components.AppTopBar
import com.example.ui.components.CompactSkinViewToggle
import com.example.ui.components.ExpressiveWavyProgress
import com.example.ui.components.PixelBentoStatTile
import com.example.ui.components.PixelIconBadge
import com.example.ui.components.PixelProgressTrack
import com.example.ui.components.PixelSectionLabel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PlayerIdentityHeroCard
import com.example.ui.components.QsMetricBlock
import com.example.ui.components.QsSegmentGap
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkinCategoryCarouselSection
import com.example.ui.components.SkinListCategorySection
import com.example.ui.components.expressiveCookieShape
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatCount
import com.example.ui.components.groupSkinsByTier
import com.example.ui.poster.PosterGeneratorDialog
import com.example.ui.theme.MonoLabelStyle
import com.example.ui.theme.TierDeluxeColor
import com.example.ui.theme.TierExquisiteColor
import com.example.ui.theme.TierGrandColor
import com.example.ui.theme.TierLegendColor
import com.example.ui.theme.TierStandardColor
import com.example.ui.theme.statBarSolidColor
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StalkScreen(
    uiState: StalkUiState,
    loadingElapsedSeconds: Int,
    userIdInput: String,
    zoneInput: String,
    inputError: String?,
    recentHistory: List<StalkHistoryEntity>,
    recentSearchQueries: List<String>,
    isCurrentFavorite: Boolean,
    showPlayerBio: Boolean,
    showLatencyBadge: Boolean,
    skinZoomEffect: Boolean,
    skinViewMode: SkinViewMode,
    onSkinViewModeChange: (SkinViewMode) -> Unit,
    onUserIdChange: (String) -> Unit,
    onZoneChange: (String) -> Unit,
    onClearInputs: () -> Unit,
    onSubmitLookup: () -> Unit,
    onRefresh: () -> Unit,
    onBackToHome: () -> Unit,
    onToggleFavorite: (String, String) -> Unit,
    onGoToSearch: () -> Unit,
    onSearchQueryChipClick: (String) -> Unit,
    onRemoveSearchQuery: (String) -> Unit = {},
    onClearSearchQueries: () -> Unit,
    onOpenHistoryEntry: (StalkHistoryEntity) -> Unit,
    onViewAllHistory: () -> Unit,
    onViewAllSkins: () -> Unit,
    onOpenStats: () -> Unit,
    onSkinClick: (SkinItem) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showQuickStalkForm by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = if (uiState is StalkUiState.Idle) stringResource(R.string.app_name) else "Profil Pemain",
                subtitle = if (uiState is StalkUiState.Idle) stringResource(R.string.tagline) else null,
                navigationIcon = {
                    if (uiState !is StalkUiState.Idle) {
                        IconButton(
                            onClick = onBackToHome,
                            modifier = Modifier.testTag("home_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .padding(start = 12.dp, end = 8.dp)
                                .size(40.dp)
                                .clip(expressiveCookieShape()),
                        )
                    }
                },
                actions = {
                    if (uiState is StalkUiState.Success || uiState is StalkUiState.Error) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("home_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.btn_refresh),
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AnimatedContent(
                    targetState = uiState,
                    contentKey = { state ->
                        when (state) {
                            is StalkUiState.Idle -> "idle"
                            is StalkUiState.Loading -> "loading_${state.userId}_${state.zone}"
                            is StalkUiState.Success -> "success_${state.response.profile?.id}_${state.response.profile?.zone}"
                            is StalkUiState.Error -> "error_${state.userId}_${state.zone}"
                        }
                    },
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                    label = "home_state",
                ) { state ->
                    when (state) {
                        is StalkUiState.Idle -> {
                            HomeWelcomeSection(
                                showQuickStalkForm = showQuickStalkForm,
                                userIdInput = userIdInput,
                                zoneInput = zoneInput,
                                inputError = inputError,
                                recentHistory = recentHistory,
                                recentSearchQueries = recentSearchQueries,
                                onGoToSearch = onGoToSearch,
                                onSearchQueryChipClick = onSearchQueryChipClick,
                                onRemoveSearchQuery = onRemoveSearchQuery,
                                onClearSearchQueries = onClearSearchQueries,
                                onToggleQuickStalk = { showQuickStalkForm = !showQuickStalkForm },
                                onUserIdChange = onUserIdChange,
                                onZoneChange = onZoneChange,
                                onClearInputs = onClearInputs,
                                onSubmitLookup = {
                                    keyboard?.hide()
                                    onSubmitLookup()
                                },
                                onOpenHistoryEntry = onOpenHistoryEntry,
                                onViewAllHistory = onViewAllHistory,
                                onOpenStats = onOpenStats,
                            )
                        }

                        is StalkUiState.Loading -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                LoadingRadarCard(
                                    userId = state.userId,
                                    zone = state.zone,
                                    elapsedSeconds = loadingElapsedSeconds,
                                )
                            }
                        }

                        is StalkUiState.Error -> {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ErrorStatusCard(
                                    message = state.message,
                                    userId = state.userId,
                                    zone = state.zone,
                                    onRetry = onRefresh,
                                )
                                OutlinedButton(
                                    onClick = onGoToSearch,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.home_action_search))
                                }
                            }
                        }

                        is StalkUiState.Success -> {
                            val profile = state.response.profile
                            if (profile != null) {
                                ProfileShowcaseContent(
                                    response = state.response,
                                    profile = profile,
                                    fromLocalCache = state.fromLocalCache,
                                    isFavorite = isCurrentFavorite,
                                    showPlayerBio = showPlayerBio,
                                    showLatencyBadge = showLatencyBadge,
                                    skinZoomEffect = skinZoomEffect,
                                    skinViewMode = skinViewMode,
                                    onSkinViewModeChange = onSkinViewModeChange,
                                    onToggleFavorite = {
                                        onToggleFavorite(profile.id.toString(), profile.zone.toString())
                                    },
                                    onViewAllSkins = onViewAllSkins,
                                    onOpenStats = onOpenStats,
                                    onSkinClick = onSkinClick,
                                    onGoToSearch = onGoToSearch,
                                    onBackToHome = onBackToHome,
                                    onShowToast = onShowToast,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeWelcomeSection(
    showQuickStalkForm: Boolean,
    userIdInput: String,
    zoneInput: String,
    inputError: String?,
    recentHistory: List<StalkHistoryEntity>,
    recentSearchQueries: List<String>,
    onGoToSearch: () -> Unit,
    onSearchQueryChipClick: (String) -> Unit,
    onRemoveSearchQuery: (String) -> Unit,
    onClearSearchQueries: () -> Unit,
    onToggleQuickStalk: () -> Unit,
    onUserIdChange: (String) -> Unit,
    onZoneChange: (String) -> Unit,
    onClearInputs: () -> Unit,
    onSubmitLookup: () -> Unit,
    onOpenHistoryEntry: (StalkHistoryEntity) -> Unit,
    onViewAllHistory: () -> Unit,
    onOpenStats: () -> Unit,
) {
    val favoriteEntries = remember(recentHistory) { recentHistory.filter { it.isFavorite } }
    val totalSkinsLogged = remember(recentHistory) { recentHistory.sumOf { it.skinsTotal } }

    data class HeroSlide(
        val imageRes: Int,
        val contentDescription: String,
        val alignment: Alignment,
        val tag: String,
    )

    val heroSlides = remember {
        listOf(
            HeroSlide(R.drawable.img_home_banner, "Banner MLFinder", Alignment.Center, "MLFINDER"),
            HeroSlide(R.drawable.img_home_slide_manga, "Raja Iblis", BiasAlignment(0f, -0.30f), "RAJA IBLIS"),
            HeroSlide(R.drawable.img_home_slide_reze, "Reze", BiasAlignment(0f, -0.22f), "REZE"),
        )
    }

    val pagerState = rememberPagerState(pageCount = { heroSlides.size })

    LaunchedEffect(pagerState.isScrollInProgress, pagerState.currentPage) {
        if (!pagerState.isScrollInProgress) {
            delay(4200L)
            val next = (pagerState.currentPage + 1) % heroSlides.size
            pagerState.animateScrollToPage(next, animationSpec = tween(durationMillis = 620))
        }
    }

    val heroZoomTransition = rememberInfiniteTransition(label = "hero_zoom")
    val subtleZoom by heroZoomTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "subtle_zoom",
    )

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // MD3 Hero Carousel Card
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .clip(MaterialTheme.shapes.extraLarge),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val slide = heroSlides[page]
                    Image(
                        painter = painterResource(id = slide.imageRes),
                        contentDescription = slide.contentDescription,
                        contentScale = ContentScale.Crop,
                        alignment = slide.alignment,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = subtleZoom
                                scaleY = subtleZoom
                            },
                    )
                }

                // Top slide badge & dot indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = Color.Black.copy(alpha = 0.45f),
                    ) {
                        Text(
                            text = heroSlides[pagerState.currentPage].tag,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.40f))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(heroSlides.size) { index ->
                            val selected = pagerState.currentPage == index
                            val width by animateDpAsState(
                                targetValue = if (selected) 16.dp else 5.dp,
                                animationSpec = tween(220),
                                label = "hero_dot_width",
                            )
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(if (selected) Color.White else Color.White.copy(alpha = 0.45f)),
                            )
                        }
                    }
                }

            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.home_welcome_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.home_welcome_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onGoToSearch,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 56.dp)
                            .testTag("home_cta_search"),
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.home_action_search))
                    }
                    FilledTonalButton(
                        onClick = onToggleQuickStalk,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .testTag("home_cta_stalk"),
                    ) {
                        Icon(
                            imageVector = if (showQuickStalkForm) Icons.Rounded.Clear else Icons.Rounded.Tag,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(if (showQuickStalkForm) R.string.cd_close else R.string.home_action_stalk))
                    }
                }
            }
        }

        // Expandable MD3 ID/Zone Form
        AnimatedVisibility(visible = showQuickStalkForm) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = userIdInput,
                            onValueChange = onUserIdChange,
                            label = { Text(stringResource(R.string.user_id_label)) },
                            placeholder = { Text(stringResource(R.string.user_id_hint)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            trailingIcon = {
                                if (userIdInput.isNotEmpty()) {
                                    IconButton(onClick = onClearInputs) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = stringResource(R.string.cd_clear),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("user_id_input"),
                        )
                        OutlinedTextField(
                            value = zoneInput,
                            onValueChange = onZoneChange,
                            label = { Text(stringResource(R.string.zone_id_label)) },
                            placeholder = { Text(stringResource(R.string.zone_id_hint)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Search,
                            ),
                            keyboardActions = KeyboardActions(onSearch = { onSubmitLookup() }),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("zone_id_input"),
                        )
                    }
                    if (!inputError.isNullOrBlank()) {
                        Text(
                            text = inputError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Button(
                        onClick = onSubmitLookup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("stalk_submit_button"),
                    ) {
                        Text(stringResource(R.string.btn_stalk))
                    }
                }
            }
        }

        // Android 16 QS-Style Bold Numeric Metric Blocks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QsMetricBlock(
                label = "Riwayat",
                value = formatCount(recentHistory.size),
                icon = Icons.Rounded.History,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = onViewAllHistory,
                modifier = Modifier.weight(1f),
            )
            QsMetricBlock(
                label = "Favorit",
                value = formatCount(favoriteEntries.size),
                icon = Icons.Rounded.Favorite,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = onOpenStats,
                modifier = Modifier.weight(1f),
            )
            QsMetricBlock(
                label = "Skin",
                value = formatCompactCount(totalSkinsLogged),
                icon = Icons.Rounded.Style,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = onViewAllHistory,
                modifier = Modifier.weight(1f),
            )
        }

        // Editorial Poster Gallery
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Galeri Poster",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Geser",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            val posters = remember {
                listOf(
                    Triple(R.drawable.img_gallery_ryo_yamada, "Ryo Yamada", Alignment.TopCenter),
                    Triple(R.drawable.img_gallery_kaoruko_waguri, "Kaoruko Waguri", Alignment.Center),
                    Triple(R.drawable.img_gallery_hu_tao, "Hu Tao", Alignment.TopCenter),
                    Triple(R.drawable.img_gallery_nico, "Nico", Alignment.TopCenter),
                    Triple(R.drawable.img_home_slide_reze, "Reze", BiasAlignment(0f, -0.20f)),
                )
            }
            val startIndex = remember(posters.size) {
                val mid = Int.MAX_VALUE / 2
                mid - (mid % posters.size)
            }
            val galleryState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
            val gallerySnap = rememberSnapFlingBehavior(lazyListState = galleryState)

            LazyRow(
                state = galleryState,
                flingBehavior = gallerySnap,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_poster_gallery"),
            ) {
                items(count = Int.MAX_VALUE, key = { it }) { virtualIndex ->
                    val (resId, title, align) = posters[virtualIndex % posters.size]
                    Card(
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .width(136.dp)
                            .aspectRatio(0.76f)
                            .testTag("home_poster_${title.lowercase().replace(' ', '_')}"),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                alignment = align,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.55f to Color.Transparent,
                                                1.0f to Color.Black.copy(alpha = 0.80f),
                                            ),
                                        ),
                                    ),
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        // Recent Search Queries
        if (recentSearchQueries.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Pencarian Terakhir",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(
                        onClick = onClearSearchQueries,
                        modifier = Modifier.testTag("home_clear_queries_button"),
                    ) {
                        Text("Hapus")
                    }
                }
                val shownQueries = recentSearchQueries.take(5)
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        shownQueries.forEachIndexed { index, query ->
                            ListItem(
                                modifier = Modifier
                                    .clickable { onSearchQueryChipClick(query) }
                                    .testTag("home_query_${query.lowercase().replace(' ', '_')}"),
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                headlineContent = {
                                    Text(
                                        text = query,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                trailingContent = {
                                    IconButton(
                                        onClick = { onRemoveSearchQuery(query) },
                                        modifier = Modifier.testTag("home_query_remove_${query.lowercase().replace(' ', '_')}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "Hapus $query",
                                        )
                                    }
                                },
                            )
                            if (index < shownQueries.lastIndex) {
                                QsSegmentGap()
                            }
                        }
                    }
                }
            }
        }

        // Recent Accounts Shelf
        if (recentHistory.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = stringResource(R.string.home_recent_title),
                    actionLabel = stringResource(R.string.nav_history),
                    onActionClick = onViewAllHistory,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(recentHistory.take(8), key = { it.accountKey }) { entry ->
                        RecentProfileCard(entry = entry, onClick = { onOpenHistoryEntry(entry) })
                    }
                }
            }
        }

        // Favorite Accounts Shelf
        if (favoriteEntries.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "Favorit",
                    actionLabel = "Statistik",
                    onActionClick = onOpenStats,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(favoriteEntries.take(8), key = { "fav_${it.accountKey}" }) { entry ->
                        RecentProfileCard(
                            entry = entry,
                            showFavoriteBadge = true,
                            onClick = { onOpenHistoryEntry(entry) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentProfileCard(
    entry: StalkHistoryEntity,
    onClick: () -> Unit,
    showFavoriteBadge: Boolean = false,
) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(if (showFavoriteBadge) "home_fav_${entry.accountKey}" else "home_recent_${entry.accountKey}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box {
            PlayerAvatar(
                url = entry.avatarUrl,
                contentDescription = entry.nickname,
                modifier = Modifier
                    .size(68.dp)
                    .clip(expressiveCookieShape()),
                cornerRadiusDp = 50,
            )
            if (showFavoriteBadge || entry.isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = entry.nickname,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.rank ?: "Lv.${entry.level}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LoadingRadarCard(
    userId: String,
    zone: String,
    elapsedSeconds: Int,
) {
    val scanPhaseLabel = when {
        elapsedSeconds < 3 -> "Menghubungkan ke server..."
        elapsedSeconds < 8 -> "Mengambil detail profil pemain..."
        else -> "Memindai koleksi & tier skin..."
    }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val spinTransition = rememberInfiniteTransition(label = "cookie_spin")
            val spinAngle by spinTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 12000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "cookie_angle",
            )
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .graphicsLayer { rotationZ = spinAngle }
                        .clip(expressiveCookieShape(lobes = 10, amplitude = 0.09f))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_scanning_mascot),
                    contentDescription = stringResource(R.string.loading_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(92.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.loading_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = scanPhaseLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            ExpressiveWavyProgress(
                progress = null,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                height = 18.dp,
                modifier = Modifier.fillMaxWidth(0.78f),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = "ID $userId ($zone) • ${elapsedSeconds}s",
                    style = MonoLabelStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ErrorStatusCard(
    message: String,
    userId: String,
    zone: String,
    onRetry: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PixelIconBadge(
                    icon = Icons.Rounded.ErrorOutline,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    size = 40.dp,
                )
                Text(
                    text = "Gagal Memuat $userId ($zone)",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("error_retry_button"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_retry))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileShowcaseContent(
    response: StalkResponse,
    profile: PlayerProfile,
    fromLocalCache: Boolean,
    isFavorite: Boolean,
    showPlayerBio: Boolean,
    showLatencyBadge: Boolean,
    skinZoomEffect: Boolean,
    skinViewMode: SkinViewMode,
    onSkinViewModeChange: (SkinViewMode) -> Unit,
    onToggleFavorite: () -> Unit,
    onViewAllSkins: () -> Unit,
    onOpenStats: () -> Unit,
    onSkinClick: (SkinItem) -> Unit,
    onGoToSearch: () -> Unit,
    onBackToHome: () -> Unit,
    onShowToast: (String) -> Unit,
) {
    val groupedSkins = remember(response.skins) { groupSkinsByTier(response.skins) }
    var showPosterDialog by remember { mutableStateOf(false) }

    if (showPosterDialog && response.skins.isNotEmpty()) {
        PosterGeneratorDialog(
            response = response,
            onDismiss = { showPosterDialog = false },
            onShowMessage = onShowToast,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Signature 16:9 collector player identity pass
        PlayerIdentityHeroCard(
            response = response,
            profile = profile,
            fromLocalCache = fromLocalCache,
            isFavorite = isFavorite,
            showPlayerBio = showPlayerBio,
            showLatencyBadge = showLatencyBadge,
            onToggleFavorite = onToggleFavorite,
            onShowToast = onShowToast,
        )

        // Official Collector Tier Card
        response.collector?.takeIf { !it.name.isNullOrBlank() || it.points > 0 }?.let { collector ->
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("profile_collector_card"),
            ) {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    leadingContent = {
                        PixelIconBadge(
                            icon = Icons.Rounded.MilitaryTech,
                            containerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            size = 44.dp,
                            iconSize = 22.dp,
                        )
                    },
                    headlineContent = {
                        Text(
                            text = collector.name?.takeIf { it.isNotBlank() } ?: "Kolektor",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    supportingContent = {
                        Text(
                            text = "Level ${collector.level} • ${formatCount(collector.points)} poin koleksi",
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    trailingContent = {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = "Lv.${collector.level}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    },
                )
            }
        }

        // Skin Gallery + Poster CTA
        if (groupedSkins.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { showPosterDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(min = 48.dp)
                        .testTag("profile_generate_poster_button"),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate Poster Skin (${response.skins.size} skin)",
                        textAlign = TextAlign.Center,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_skins_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${groupedSkins.size} tier • ${response.skins.size} skin",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CompactSkinViewToggle(
                            selectedMode = skinViewMode,
                            onModeSelected = onSkinViewModeChange,
                        )
                        TextButton(
                            onClick = onViewAllSkins,
                            modifier = Modifier.testTag("home_view_all_skins_button"),
                        ) {
                            Text("Semua", maxLines = 1)
                        }
                    }
                }
                when (skinViewMode) {
                    SkinViewMode.CAROUSEL -> {
                        groupedSkins.forEach { (seriesName, seriesSkins) ->
                            SkinCategoryCarouselSection(
                                seriesName = seriesName,
                                skins = seriesSkins,
                                zoomEffect = skinZoomEffect,
                                onSkinClick = onSkinClick,
                            )
                        }
                    }

                    SkinViewMode.LIST -> {
                        groupedSkins.forEach { (seriesName, seriesSkins) ->
                            SkinListCategorySection(
                                seriesName = seriesName,
                                skins = seriesSkins,
                                onSkinClick = onSkinClick,
                            )
                        }
                    }
                }
            }
        }

        // Stats Summary Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelBentoStatTile(
                    label = "Rank Saat Ini",
                    value = profile.rank ?: "-",
                    subtitle = when {
                        profile.stars > 0 -> "★ ${profile.stars}"
                        profile.rankPoints > 0 -> "${profile.rankPoints} pts"
                        else -> profile.rankTier ?: "-"
                    },
                    icon = Icons.Rounded.Star,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                    badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                PixelBentoStatTile(
                    label = "Rank Tertinggi",
                    value = profile.highestRank ?: "-",
                    subtitle = if (profile.highestStars > 0) "★ ${profile.highestStars}" else "-",
                    icon = Icons.Rounded.MilitaryTech,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.12f),
                    badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelBentoStatTile(
                    label = "Total Skin",
                    value = formatCount(profile.skinsTotal),
                    subtitle = "${profile.heroes} Hero",
                    icon = Icons.Rounded.Style,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                )
                PixelBentoStatTile(
                    label = "Total Match",
                    value = formatCompactCount(profile.matches),
                    subtitle = "${formatCompactCount(profile.likes)} Likes",
                    icon = Icons.Rounded.SportsEsports,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }

            if (profile.followers > 0 || profile.following > 0 || profile.battleLikes > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelBentoStatTile(
                        label = "Pengikut",
                        value = formatCompactCount(profile.followers),
                        subtitle = "Followers",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f),
                    )
                    PixelBentoStatTile(
                        label = "Mengikuti",
                        value = formatCompactCount(profile.following),
                        subtitle = "Following",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f),
                    )
                    PixelBentoStatTile(
                        label = "Battle Likes",
                        value = formatCompactCount(profile.battleLikes),
                        subtitle = "Profil ${formatCompactCount(profile.likes)}",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Collection Tier Chips
        response.koleksi?.let { k ->
            val tierBadges = remember(k) {
                listOfNotNull(
                    k.legend.takeIf { it > 0 }?.let { Triple("Legend", it, TierLegendColor) },
                    k.grand.takeIf { it > 0 }?.let { Triple("Grand", it, TierGrandColor) },
                    k.exquisite.takeIf { it > 0 }?.let { Triple("Exquisite", it, TierExquisiteColor) },
                    k.deluxe.takeIf { it > 0 }?.let { Triple("Deluxe", it, TierDeluxeColor) },
                    k.exceptional.takeIf { it > 0 }?.let { Triple("Exceptional", it, TierStandardColor) },
                    k.paintedSkin.takeIf { it > 0 }?.let { Triple("Painted", it, TierDeluxeColor) },
                    k.skinResplendent.takeIf { it > 0 }?.let { Triple("Resplendent", it, TierGrandColor) },
                )
            }
            if (tierBadges.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tierBadges.forEach { (label, count, accent) ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = accent.copy(alpha = 0.14f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                )
                                Text(
                                    text = "$label $count",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Identity Details ListItem Card
        val identityRows = buildList {
            if (!profile.highestRank.isNullOrBlank()) {
                val highestLabel = if (profile.highestStars > 0) {
                    "${profile.highestRank} (★ ${profile.highestStars})"
                } else {
                    profile.highestRank
                }
                add(Triple(Icons.Rounded.Star, "Rank Tertinggi", highestLabel) to true)
            }
            if (!profile.title.isNullOrBlank()) {
                add(Triple(Icons.Rounded.MilitaryTech, "Gelar / Title", profile.title) to false)
            }
            if (!profile.squad.isNullOrBlank()) {
                add(Triple(Icons.Rounded.Groups, "Squad", profile.squad) to false)
            }
            if (!profile.lane.isNullOrBlank()) {
                add(Triple(Icons.Rounded.Shield, "Lane Favorit", profile.lane) to false)
            }
            if (!profile.gender.isNullOrBlank()) {
                add(Triple(Icons.Rounded.Person, "Gender", profile.gender) to false)
            }
            if (!profile.location.isNullOrBlank()) {
                add(Triple(Icons.Rounded.LocationOn, "Lokasi", profile.location) to false)
            }
            val seasonVal = profile.seasonRanked?.takeIf { it.isNotBlank() }
                ?: profile.season?.takeIf { it.isNotBlank() }
            if (seasonVal != null) {
                add(Triple(Icons.Rounded.Schedule, "Season Ranked", seasonVal) to false)
            }
            if (!profile.avatarSource.isNullOrBlank()) {
                add(Triple(Icons.Rounded.SportsEsports, "Sumber Avatar", profile.avatarSource) to false)
            }
        }
        if (identityRows.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelSectionLabel(stringResource(R.string.section_identity))
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        identityRows.forEachIndexed { index, (triple, highlight) ->
                            IdentityListItem(
                                icon = triple.first,
                                label = triple.second,
                                value = triple.third,
                                highlight = highlight,
                            )
                            if (index < identityRows.lastIndex) {
                                QsSegmentGap()
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkinStatisticsSection(
                response = response,
                profile = profile,
                groupedSkins = groupedSkins,
                onOpenStats = onOpenStats,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onBackToHome,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("profile_back_home_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Home", maxLines = 1)
                }
                Button(
                    onClick = onGoToSearch,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("profile_search_other_button"),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cari Lain", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun SkinStatisticsSection(
    response: StalkResponse,
    profile: PlayerProfile,
    groupedSkins: List<Pair<String, List<SkinItem>>>,
    onOpenStats: () -> Unit,
) {
    val seriesStats = remember(response.skinsSummary, groupedSkins) {
        response.skinsSummary?.bySeries
            ?.filter { it.count > 0 }
            ?.sortedByDescending { it.count }
            ?.map { it.name to it.count }
            ?.takeIf { it.isNotEmpty() }
            ?: groupedSkins.map { it.first to it.second.size }
    }
    val totalListedSkins = remember(response.skins, seriesStats) {
        response.skins.size.takeIf { it > 0 } ?: seriesStats.sumOf { it.second }
    }.coerceAtLeast(1)
    val paintedCount = remember(response.skins, response.koleksi) {
        response.koleksi?.paintedSkin?.takeIf { it > 0 } ?: response.skins.count { it.painted }
    }
    val resplendentCount = response.koleksi?.skinResplendent ?: 0
    val topSeries = remember(seriesStats) { seriesStats.take(8) }
    val maxSeriesCount = remember(topSeries) { (topSeries.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = stringResource(R.string.section_skin_stats),
            actionLabel = "Detail",
            onActionClick = onOpenStats,
        )

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_skin_stats_card"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkinStatMiniTile(Icons.Rounded.Style, "Total Skin", formatCount(profile.skinsTotal), Modifier.weight(1f))
                    SkinStatMiniTile(Icons.Rounded.BarChart, "Kategori", "${seriesStats.size}", Modifier.weight(1f))
                    SkinStatMiniTile(Icons.Rounded.Palette, "Painted", "$paintedCount", Modifier.weight(1f))
                    if (resplendentCount > 0) {
                        SkinStatMiniTile(Icons.Rounded.Star, "Resplendent", "$resplendentCount", Modifier.weight(1f))
                    }
                }

                if (topSeries.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        topSeries.forEachIndexed { index, (seriesName, count) ->
                            val ratio = (count.toFloat() / maxSeriesCount).coerceIn(0.05f, 1f)
                            val pct = ((count * 100f) / totalListedSkins).toInt().coerceIn(0, 100)
                            val barColor = statBarSolidColor(seriesName, index)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = seriesName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "$count skin • $pct%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                PixelProgressTrack(progress = ratio, color = barColor, height = 8.dp)
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Belum ada rincian kategori skin untuk akun ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                FilledTonalButton(
                    onClick = onOpenStats,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("home_open_full_stats_button"),
                ) {
                    Icon(Icons.Rounded.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lihat Statistik Lengkap")
                }
            }
        }
    }
}

@Composable
private fun SkinStatMiniTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun IdentityListItem(
    icon: ImageVector,
    label: String,
    value: String,
    highlight: Boolean = false,
) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            PixelIconBadge(
                icon = icon,
                containerColor = if (highlight) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSecondaryContainer,
            )
        },
        headlineContent = {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(text = label)
        },
    )
}
