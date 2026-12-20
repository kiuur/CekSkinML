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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
                                shape = RoundedCornerShape(16.dp),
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
                .clip(RoundedCornerShape(26.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(26.dp),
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
                        shape = RoundedCornerShape(14.dp),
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
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(
                                width = 0.75.dp,
                                color = Color.White.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clip(RoundedCornerShape(14.dp))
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
                    .framedCardSurface(cornerRadius = 20.dp),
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
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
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
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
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
                        shape = RoundedCornerShape(14.dp),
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

        // Single calm unified metrics strip (hairline separated)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .framedCardSurface(cornerRadius = 20.dp)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeUnifiedMetric(
                label = "Riwayat",
                value = formatCount(recentHistory.size),
                onClick = onViewAllHistory,
                modifier = Modifier.weight(1f),
            )
            VerticalDivider(
                modifier = Modifier.height(30.dp),
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            HomeUnifiedMetric(
                label = "Favorit",
                value = formatCount(favoriteEntries.size),
                onClick = onOpenStats,
                modifier = Modifier.weight(1f),
            )
            VerticalDivider(
                modifier = Modifier.height(30.dp),
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            HomeUnifiedMetric(
                label = "Total Skin",
                value = formatCompactCount(totalSkinsLogged),
                onClick = onViewAllHistory,
                modifier = Modifier.weight(1f),
            )
        }

        // Decorative Editorial Posters Gallery (purely visual, non-interactive)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Galeri Poster",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            val posters = remember {
                listOf(
                    Triple(R.drawable.img_home_slide_reze, "Reze", BiasAlignment(0f, -0.20f)),
                    Triple(R.drawable.img_home_slide_manga, "Raja Iblis", BiasAlignment(0f, -0.28f)),
                    Triple(R.drawable.img_home_banner, "kk6ay", Alignment.Center),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                posters.forEach { (resId, title, align) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.78f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(16.dp),
                            )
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
                                            0.52f to Color.Transparent,
                                            1.0f to Color.Black.copy(alpha = 0.78f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 9.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .framedCardSurface(cornerRadius = 20.dp),
                ) {
                    recentSearchQueries.take(5).forEachIndexed { index, query ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSearchQueryChipClick(query) }
                                .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                .testTag("home_query_${query.lowercase().replace(' ', '_')}"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = query,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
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
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (index < recentSearchQueries.take(5).lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 60.dp, end = 16.dp),
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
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

        // Minimalist grouped Quick Actions list (replaces noisy 2x2 boxes + tips clutter)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Akses Cepat",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .framedCardSurface(cornerRadius = 20.dp),
            ) {
                HomeQuickActionRow(
                    icon = Icons.Rounded.Search,
                    title = "Cari Nickname",
                    subtitle = "Tanpa perlu Zone ID",
                    onClick = onGoToSearch,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                HomeQuickActionRow(
                    icon = Icons.Rounded.Tag,
                    title = "Cek ID + Zone",
                    subtitle = "Pindai profil secara langsung",
                    onClick = onToggleQuickStalk,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                HomeQuickActionRow(
                    icon = Icons.Rounded.BarChart,
                    title = "Statistik Favorit",
                    subtitle = "Ringkasan koleksi akun favorit",
                    onClick = onOpenStats,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                HomeQuickActionRow(
                    icon = Icons.Rounded.History,
                    title = "Riwayat Lokal",
                    subtitle = "${recentHistory.size} akun tersimpan",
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
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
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
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp),
        )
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
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp),
            ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Gagal Memuat $userId ($zone)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onRetry,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("error_retry_button"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.btn_retry))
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
        // Spotlight Hero Profile Card with Large 114dp Avatar & Centered Editorial Payload
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(26.dp),
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_backdrop),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xBD000000),
                                0.45f to Color(0xDF000000),
                                1.0f to Color(0xF6000000),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Large focal Avatar with subtle luminous ring and Level / Live pills
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(122.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                                        Color.White.copy(alpha = 0.35f),
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f),
                                    ),
                                ),
                                shape = RoundedCornerShape(32.dp),
                            ),
                    )
                    PlayerAvatar(
                        url = profile.avatar,
                        contentDescription = stringResource(R.string.cd_avatar),
                        modifier = Modifier.size(114.dp),
                        cornerRadiusDp = 28,
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 8.dp),
                    ) {
                        Text(
                            text = "Lv.${profile.level}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                    if (profile.live) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF16A34A),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-2).dp),
                        ) {
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = profile.nickname,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (profile.verified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Terverifikasi",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val flag = regionFlagEmoji(profile.regionCode)
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                val idText = "${profile.id} (${profile.zone})"
                                clipboard.setText(AnnotatedString(idText))
                                onShowToast("ID disalin: $idText")
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${profile.id} (${profile.zone})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy),
                                tint = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }

                    if (!profile.region.isNullOrBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.11f),
                        ) {
                            Text(
                                text = "$flag ${profile.region}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.90f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    val seasonText = profile.seasonRanked?.takeIf { it.isNotBlank() }
                        ?: profile.season?.takeIf { it.isNotBlank() }
                    if (seasonText != null) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.11f),
                        ) {
                            Text(
                                text = seasonText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    if (showLatencyBadge) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                        ) {
                            Text(
                                text = when {
                                    fromLocalCache -> "Snapshot Lokal"
                                    response.cached -> "Cached • ${formatDurationMs(response.ms)}"
                                    else -> "Live • ${formatDurationMs(response.ms)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                if (showPlayerBio && !profile.bio.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "“${profile.bio}”",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onToggleFavorite)
                            .testTag("hero_favorite_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isFavorite) "Disimpan" else "Favorit",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val summary = buildString {
                                    appendLine("kk6ay • ${profile.nickname}")
                                    appendLine("ID: ${profile.id} (${profile.zone})")
                                    appendLine("Rank: ${profile.rank ?: "-"} | Tertinggi: ${profile.highestRank ?: "-"}")
                                    appendLine("Hero: ${profile.heroes} | Skin: ${profile.skinsTotal} | Match: ${formatCount(profile.matches)}")
                                    response.collector?.name?.takeIf { it.isNotBlank() }?.let { cName ->
                                        appendLine("Kolektor: $cName (Lv.${response.collector.level} • ${formatCount(response.collector.points)} poin)")
                                    }
                                    if (!profile.squad.isNullOrBlank()) appendLine("Squad: ${profile.squad}")
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Profil"))
                            }
                            .testTag("hero_share_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.cd_share),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.cd_share),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        // Official Collector Tier Card
        response.collector?.takeIf { !it.name.isNullOrBlank() || it.points > 0 }?.let { collector ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .framedCardSurface(cornerRadius = 20.dp)
                    .testTag("profile_collector_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MilitaryTech,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = collector.name?.takeIf { it.isNotBlank() } ?: "Kolektor",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Level ${collector.level} • ${formatCount(collector.points)} poin koleksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "Lv.${collector.level}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(48.dp)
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
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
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

        // Expanded 2x2 Payload Stats Grid + Social Metrics + Koleksi Tiers
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .framedCardSurface(cornerRadius = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickStatCell(
                    label = "Rank Saat Ini",
                    value = profile.rank ?: "-",
                    sub = when {
                        profile.stars > 0 -> "★ ${profile.stars}"
                        profile.rankPoints > 0 -> "${profile.rankPoints} pts"
                        else -> profile.rankTier ?: "-"
                    },
                    modifier = Modifier.weight(1f),
                )
                VerticalDivider(
                    modifier = Modifier.height(36.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                QuickStatCell(
                    label = "Rank Tertinggi",
                    value = profile.highestRank ?: "-",
                    sub = if (profile.highestStars > 0) "★ ${profile.highestStars}" else "-",
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickStatCell(
                    label = "Total Skin",
                    value = formatCount(profile.skinsTotal),
                    sub = "${profile.heroes} Hero",
                    modifier = Modifier.weight(1f),
                )
                VerticalDivider(
                    modifier = Modifier.height(36.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                QuickStatCell(
                    label = "Total Match",
                    value = formatCompactCount(profile.matches),
                    sub = "${formatCompactCount(profile.likes)} Likes",
                    modifier = Modifier.weight(1f),
                )
            }

            if (profile.followers > 0 || profile.following > 0 || profile.battleLikes > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QuickStatCell(
                        label = "Pengikut",
                        value = formatCompactCount(profile.followers),
                        sub = "Followers",
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        modifier = Modifier.height(30.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    QuickStatCell(
                        label = "Mengikuti",
                        value = formatCompactCount(profile.following),
                        sub = "Following",
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        modifier = Modifier.height(30.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    QuickStatCell(
                        label = "Battle Likes",
                        value = formatCompactCount(profile.battleLikes),
                        sub = "Profil ${formatCompactCount(profile.likes)}",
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
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.border(
                                width = 0.85.dp,
                                color = accent.copy(alpha = 0.48f),
                                shape = CircleShape,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                )
                                Text(
                                    text = "$label $count",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Identity Details Card
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionHeader(title = stringResource(R.string.section_identity))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .framedCardSurface(cornerRadius = 20.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!profile.highestRank.isNullOrBlank()) {
                        val highestLabel = if (profile.highestStars > 0) {
                            "${profile.highestRank} (★ ${profile.highestStars})"
                        } else {
                            profile.highestRank
                        }
                        IdentityRow(
                            icon = Icons.Rounded.Star,
                            label = "Rank Tertinggi",
                            value = highestLabel,
                            highlight = true,
                        )
                    }
                    if (!profile.title.isNullOrBlank()) {
                        IdentityRow(
                            icon = Icons.Rounded.MilitaryTech,
                            label = "Gelar / Title",
                            value = profile.title,
                        )
                    }
                    if (!profile.squad.isNullOrBlank()) {
                        IdentityRow(
                            icon = Icons.Rounded.Groups,
                            label = "Squad",
                            value = profile.squad,
                        )
                    }
                    if (!profile.lane.isNullOrBlank()) {
                        IdentityRow(
                            icon = Icons.Rounded.Shield,
                            label = "Lane Favorit",
                            value = profile.lane,
                        )
                    }
                    if (!profile.gender.isNullOrBlank()) {
                        IdentityRow(
                            icon = Icons.Rounded.Person,
                            label = "Gender",
                            value = profile.gender,
                        )
                    }
                    if (!profile.location.isNullOrBlank()) {
                        IdentityRow(
                            icon = Icons.Rounded.LocationOn,
                            label = "Lokasi",
                            value = profile.location,
                        )
                    }
                    val seasonVal = profile.seasonRanked?.takeIf { it.isNotBlank() }
                        ?: profile.season?.takeIf { it.isNotBlank() }
                    if (seasonVal != null) {
                        IdentityRow(
                            icon = Icons.Rounded.Schedule,
                            label = "Season Ranked",
                            value = seasonVal,
                        )
                    }
                    if (!profile.avatarSource.isNullOrBlank()) {
                        IdentityRow(
                            icon = Icons.Rounded.SportsEsports,
                            label = "Sumber Avatar",
                            value = profile.avatarSource,
                        )
                    }
                }
            }

            // Skin Statistics right below Identitas Pemain
            Spacer(modifier = Modifier.height(8.dp))
            SkinStatisticsSection(
                response = response,
                profile = profile,
                groupedSkins = groupedSkins,
                onOpenStats = onOpenStats,
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onBackToHome,
                    shape = RoundedCornerShape(16.dp),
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
                    shape = RoundedCornerShape(16.dp),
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
                .framedCardSurface(cornerRadius = 20.dp)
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
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(barColor),
                                    )
                                }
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
                    shape = RoundedCornerShape(14.dp),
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
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (highlight) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
