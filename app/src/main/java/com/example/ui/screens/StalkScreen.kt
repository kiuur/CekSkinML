package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SkinViewMode
import com.example.data.local.StalkHistoryEntity
import com.example.data.remote.KoleksiBreakdown
import com.example.data.remote.PlayerProfile
import com.example.data.remote.SkinItem
import com.example.data.remote.StalkResponse
import com.example.ui.StalkUiState
import com.example.ui.components.CompactSkinViewToggle
import com.example.ui.components.PixelBentoStatTile
import com.example.ui.components.PixelIconBadge
import com.example.ui.components.PixelProgressTrack
import com.example.ui.components.PixelSectionLabel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkinCategoryCarouselSection
import com.example.ui.components.SkinListCategorySection
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatCount
import com.example.ui.components.formatDurationMs
import com.example.ui.components.framedCardSurface
import com.example.ui.components.groupSkinsBySeries
import com.example.ui.components.groupSkinsByTier
import com.example.ui.components.pixelGroupItemShape
import com.example.ui.components.regionFlagEmoji
import com.example.ui.poster.PosterGeneratorDialog
import com.example.ui.theme.TierDeluxeColor
import com.example.ui.theme.TierExquisiteColor
import com.example.ui.theme.TierGrandColor
import com.example.ui.theme.TierLegendColor
import com.example.ui.theme.TierStandardColor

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

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = statusTop + 20.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Minimal clean Home Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState !is StalkUiState.Idle) {
                        FilledTonalIconButton(
                            onClick = onBackToHome,
                            modifier = Modifier.testTag("home_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_art),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (uiState is StalkUiState.Idle) stringResource(R.string.app_name) else "Profil Pemain",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (uiState is StalkUiState.Idle) stringResource(R.string.tagline) else "Ketuk kembali untuk ke Home",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (uiState is StalkUiState.Success || uiState is StalkUiState.Error) {
                    FilledTonalIconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("home_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.btn_refresh),
                        )
                    }
                }
            }
        }

        // Main Home State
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
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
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
            HeroSlide(
                imageRes = R.drawable.img_home_banner,
                contentDescription = "Banner kk6ay",
                alignment = Alignment.Center,
                tag = "KK6AY",
            ),
            HeroSlide(
                imageRes = R.drawable.img_home_slide_manga,
                contentDescription = "Raja Iblis",
                alignment = BiasAlignment(0f, -0.30f),
                tag = "RAJA IBLIS",
            ),
            HeroSlide(
                imageRes = R.drawable.img_home_slide_reze,
                contentDescription = "Reze",
                alignment = BiasAlignment(0f, -0.22f),
                tag = "REZE",
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { heroSlides.size })

    // Smooth auto-slide every 4.2s, pausing while user manually swipes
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
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "subtle_zoom",
    )

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // Subtle editorial top caption
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
                Text(
                    text = "SOROTAN • ${heroSlides[pagerState.currentPage].tag}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "0${pagerState.currentPage + 1} / 0${heroSlides.size}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            )
        }

        // Swipeable auto-advancing Hero Card with cropped portrait-friendly images
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(256.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(28.dp),
                ),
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

            // Smooth atmospheric gradient scrim for crisp readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x3609090C),
                                0.38f to Color(0x1809090C),
                                0.72f to Color(0xAE09090C),
                                1.0f to Color(0xF209090C),
                            ),
                        ),
                    ),
            )

            // Delicate top corner decorative registration marks
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = 14.dp.toPx()
                val arm = 12.dp.toPx()
                val stroke = 1.25.dp.toPx()
                val markColor = Color.White.copy(alpha = 0.38f)
                drawLine(markColor, Offset(inset, inset), Offset(inset + arm, inset), stroke)
                drawLine(markColor, Offset(inset, inset), Offset(inset, inset + arm), stroke)
                drawLine(markColor, Offset(size.width - inset, inset), Offset(size.width - inset - arm, inset), stroke)
                drawLine(markColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke)
            }

            // Top-right expanding slide pill indicator
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.36f))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(heroSlides.size) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (selected) 18.dp else 5.dp,
                        animationSpec = tween(240),
                        label = "hero_dot_width",
                    )
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(
                                if (selected) Color.White
                                else Color.White.copy(alpha = 0.42f),
                            ),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.home_welcome_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(R.string.home_welcome_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onGoToSearch,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_cta_search"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.home_action_search), maxLines = 1)
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(
                                width = 0.75.dp,
                                color = Color.White.copy(alpha = 0.24f),
                                shape = CircleShape,
                            )
                            .clip(CircleShape)
                            .clickable(onClick = onToggleQuickStalk)
                            .testTag("home_cta_stalk"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.home_action_stalk),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Expandable clean ID/Zone form (starts completely empty)
        AnimatedVisibility(visible = showQuickStalkForm) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .framedCardSurface(cornerRadius = 24.dp),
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
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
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
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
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
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("stalk_submit_button"),
                    ) {
                        Text(stringResource(R.string.btn_stalk))
                    }
                }
            }
        }

        // GoPix Bento Metrics Row (zero hairline dividers)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PixelBentoStatTile(
                label = "Riwayat",
                value = formatCount(recentHistory.size),
                icon = Icons.Rounded.History,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                badgeContainerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = onViewAllHistory,
                modifier = Modifier.weight(1f),
            )
            PixelBentoStatTile(
                label = "Favorit",
                value = formatCount(favoriteEntries.size),
                icon = Icons.Rounded.Favorite,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                badgeContainerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = onOpenStats,
                modifier = Modifier.weight(1f),
            )
            PixelBentoStatTile(
                label = "Skin",
                value = formatCompactCount(totalSkinsLogged),
                icon = Icons.Rounded.Style,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                badgeContainerColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = onViewAllHistory,
                modifier = Modifier.weight(1f),
            )
        }

        // Scrollable GoPix Editorial Posters Gallery
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Galeri Poster",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "Geser",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .testTag("home_poster_gallery"),
            ) {
                items(count = Int.MAX_VALUE, key = { it }) { virtualIndex ->
                    val (resId, title, align) = posters[virtualIndex % posters.size]
                    Box(
                        modifier = Modifier
                            .width(136.dp)
                            .aspectRatio(0.76f)
                            .clip(RoundedCornerShape(22.dp))
                            .testTag("home_poster_${title.lowercase().replace(' ', '_')}"),
                    ) {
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
                                            0.54f to Color.Transparent,
                                            1.0f to Color.Black.copy(alpha = 0.80f),
                                        ),
                                    ),
                                ),
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 11.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Refined Recent Search Queries Card
        if (recentSearchQueries.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Pencarian Terakhir",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(
                        onClick = onClearSearchQueries,
                        modifier = Modifier.testTag("home_clear_queries_button"),
                    ) {
                        Text(
                            text = "Hapus",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                val shownQueries = recentSearchQueries.take(5)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp),
                ) {
                    shownQueries.forEachIndexed { index, query ->
                        val shape = pixelGroupItemShape(index, shownQueries.size)
                        Surface(
                            shape = shape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .clickable { onSearchQueryChipClick(query) }
                                .testTag("home_query_${query.lowercase().replace(' ', '_')}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PixelIconBadge(
                                    icon = Icons.Rounded.Search,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    size = 38.dp,
                                    iconSize = 18.dp,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = query,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { onRemoveSearchQuery(query) },
                                    modifier = Modifier.testTag("home_query_remove_${query.lowercase().replace(' ', '_')}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Hapus $query",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Accounts Shelf
        if (recentHistory.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = stringResource(R.string.home_recent_title),
                    actionLabel = stringResource(R.string.nav_history),
                    onActionClick = onViewAllHistory,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(recentHistory.take(8), key = { it.accountKey }) { entry ->
                        RecentProfileCard(
                            entry = entry,
                            onClick = { onOpenHistoryEntry(entry) },
                        )
                    }
                }
            }
        }

        // Favorite Accounts Shelf
        if (favoriteEntries.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Favorit",
                    actionLabel = "Statistik",
                    onActionClick = onOpenStats,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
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

        // GoPix Connected Quick Actions Stack (zero dividers, colorful circular badges)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PixelSectionLabel("Akses Cepat")
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.5.dp),
            ) {
                HomeQuickActionRow(
                    icon = Icons.Rounded.Search,
                    title = "Cari Nickname",
                    subtitle = "Tanpa perlu Zone ID",
                    shape = pixelGroupItemShape(0, 4),
                    iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onGoToSearch,
                )
                HomeQuickActionRow(
                    icon = Icons.Rounded.Tag,
                    title = "Cek ID + Zone",
                    subtitle = "Pindai profil secara langsung",
                    shape = pixelGroupItemShape(1, 4),
                    iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onToggleQuickStalk,
                )
                HomeQuickActionRow(
                    icon = Icons.Rounded.BarChart,
                    title = "Statistik Favorit",
                    subtitle = "Ringkasan koleksi akun favorit",
                    shape = pixelGroupItemShape(2, 4),
                    iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onOpenStats,
                )
                HomeQuickActionRow(
                    icon = Icons.Rounded.History,
                    title = "Riwayat Lokal",
                    subtitle = "${recentHistory.size} akun tersimpan",
                    shape = pixelGroupItemShape(3, 4),
                    iconContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    onClick = onViewAllHistory,
                )
            }
        }
    }
}

@Composable
private fun HomeUnifiedMetric(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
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
            .width(92.dp)
            .clip(RoundedCornerShape(16.dp))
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
                modifier = Modifier.size(64.dp),
                cornerRadiusDp = 18,
            )
            if (showFavoriteBadge || entry.isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = entry.nickname,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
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
private fun HomeQuickActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: androidx.compose.ui.graphics.Shape,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PixelIconBadge(
                icon = icon,
                containerColor = iconContainerColor,
                contentColor = iconTint,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun LoadingRadarCard(
    userId: String,
    zone: String,
    elapsedSeconds: Int,
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    val scanPhaseLabel = when {
        elapsedSeconds < 3 -> "Menghubungkan ke server..."
        elapsedSeconds < 8 -> "Mengambil detail profil pemain..."
        else -> "Memindai koleksi & tier skin..."
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .framedCardSurface(
                cornerRadius = 26.dp,
                accentColor = primaryColor,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 30.dp, horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_scanning_mascot),
                contentDescription = stringResource(R.string.loading_title),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(104.dp),
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.loading_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = scanPhaseLabel,
                style = MaterialTheme.typography.bodySmall,
                color = primaryColor,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = "ID $userId ($zone) • ${elapsedSeconds}s",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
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
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.errorContainer,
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
                    size = 42.dp,
                )
                Text(
                    text = "Gagal Memuat $userId ($zone)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.86f),
            )
            Button(
                onClick = onRetry,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("error_retry_button"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_retry),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                )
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
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val groupedSkins = remember(response.skins) { groupSkinsByTier(response.skins) }
    var showPosterDialog by remember { mutableStateOf(false) }

    if (showPosterDialog && response.skins.isNotEmpty()) {
        PosterGeneratorDialog(
            response = response,
            onDismiss = { showPosterDialog = false },
            onShowMessage = onShowToast,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Redesigned Esports Editorial Player Identity Card
        com.example.ui.components.PlayerIdentityHeroCard(
            response = response,
            profile = profile,
            fromLocalCache = fromLocalCache,
            isFavorite = isFavorite,
            showPlayerBio = showPlayerBio,
            showLatencyBadge = showLatencyBadge,
            onToggleFavorite = onToggleFavorite,
            onShowToast = onShowToast,
        )

        // Official Collector Tier Card (GoPix expressive tonal card)
        response.collector?.takeIf { !it.name.isNullOrBlank() || it.points > 0 }?.let { collector ->
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("profile_collector_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    PixelIconBadge(
                        icon = Icons.Rounded.MilitaryTech,
                        containerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        size = 46.dp,
                        iconSize = 24.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = collector.name?.takeIf { it.isNotBlank() } ?: "Kolektor",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Level ${collector.level} • ${formatCount(collector.points)} poin koleksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    ) {
                        Text(
                            text = "Lv.${collector.level}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Per-Category Skin Gallery with prominent Generate Poster button right above it
        if (groupedSkins.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Button(
                    onClick = { showPosterDialog = true },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(50.dp)
                        .testTag("profile_generate_poster_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate Poster Skin (${response.skins.size} skin)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_skins_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${groupedSkins.size} tier • ${response.skins.size} skin",
                            style = MaterialTheme.typography.labelSmall,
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
                        FilledTonalButton(
                            onClick = onViewAllSkins,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_view_all_skins_button"),
                        ) {
                            Text(
                                text = "Semua",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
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

        // GoPix Expressive Bento Payload Stats Grid + Social Pills (zero hairline dividers)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                    badgeContainerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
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
                    badgeContainerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                    badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PixelBentoStatTile(
                        label = "Pengikut",
                        value = formatCompactCount(profile.followers),
                        subtitle = "Followers",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        cornerRadius = 22.dp,
                        modifier = Modifier.weight(1f),
                    )
                    PixelBentoStatTile(
                        label = "Mengikuti",
                        value = formatCompactCount(profile.following),
                        subtitle = "Following",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        cornerRadius = 22.dp,
                        modifier = Modifier.weight(1f),
                    )
                    PixelBentoStatTile(
                        label = "Battle Likes",
                        value = formatCompactCount(profile.battleLikes),
                        subtitle = "Profil ${formatCompactCount(profile.likes)}",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        cornerRadius = 22.dp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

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
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tierBadges.forEach { (label, count, accent) ->
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.16f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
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
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // GoPix Connected Identity Details Stack (zero dividers)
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
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelSectionLabel(stringResource(R.string.section_identity))
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    identityRows.forEachIndexed { index, (triple, highlight) ->
                        IdentityRow(
                            icon = triple.first,
                            label = triple.second,
                            value = triple.third,
                            shape = pixelGroupItemShape(index, identityRows.size),
                            highlight = highlight,
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Skin Statistics right below Identitas Pemain
            SkinStatisticsSection(
                response = response,
                profile = profile,
                groupedSkins = groupedSkins,
                onOpenStats = onOpenStats,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onBackToHome,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_back_home_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Home", maxLines = 1)
                }
                Button(
                    onClick = onGoToSearch,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_search_other_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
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

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = stringResource(R.string.section_skin_stats),
            actionLabel = "Detail",
            onActionClick = onOpenStats,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .framedCardSurface(cornerRadius = 24.dp)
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
                    SkinStatMiniTile(
                        icon = Icons.Rounded.Style,
                        label = "Total Skin",
                        value = formatCount(profile.skinsTotal),
                        modifier = Modifier.weight(1f),
                    )
                    SkinStatMiniTile(
                        icon = Icons.Rounded.BarChart,
                        label = "Kategori",
                        value = "${seriesStats.size}",
                        modifier = Modifier.weight(1f),
                    )
                    SkinStatMiniTile(
                        icon = Icons.Rounded.Palette,
                        label = "Painted",
                        value = "$paintedCount",
                        modifier = Modifier.weight(1f),
                    )
                    if (resplendentCount > 0) {
                        SkinStatMiniTile(
                            icon = Icons.Rounded.Star,
                            label = "Resplendent",
                            value = "$resplendentCount",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (topSeries.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        topSeries.forEachIndexed { index, (seriesName, count) ->
                            val ratio = (count.toFloat() / maxSeriesCount).coerceIn(0.06f, 1f)
                            val pct = ((count * 100f) / totalListedSkins).toInt().coerceIn(0, 100)
                            val barColor = com.example.ui.theme.statBarSolidColor(seriesName, index)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = seriesName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "$count skin • $pct%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                PixelProgressTrack(
                                    progress = ratio,
                                    color = barColor,
                                    height = 12.dp,
                                )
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
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_open_full_stats_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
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

@Composable
private fun QuickStatCell(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun IdentityRow(
    icon: ImageVector,
    label: String,
    value: String,
    shape: androidx.compose.ui.graphics.Shape,
    highlight: Boolean = false,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PixelIconBadge(
                icon = icon,
                containerColor = if (highlight) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
