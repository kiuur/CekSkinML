package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.example.R
import com.example.data.remote.SearchPlayerItem
import com.example.ui.SearchUiState
import com.example.ui.components.AppTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.expressiveCookieShape
import com.example.ui.components.formatCount
import com.example.ui.components.formatDurationMs
import com.example.ui.components.pixelGroupItemShape
import com.example.ui.components.regionFlagEmoji
import com.example.ui.theme.MonoLabelStyle

private const val SEARCH_PAGE_SIZE = 10

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    zoneInput: String,
    currentPage: Int,
    showPlayerBio: Boolean,
    showLatencyBadge: Boolean,
    uiState: SearchUiState,
    recentSearchQueries: List<String> = emptyList(),
    onQueryChange: (String) -> Unit,
    onZoneChange: (String) -> Unit,
    onPageChange: (Int) -> Unit,
    onSubmit: () -> Unit,
    onPlayerClick: (SearchPlayerItem) -> Unit,
    onRecentQueryClick: (String) -> Unit = {},
    onRemoveRecentQuery: (String) -> Unit = {},
    onClearRecentQueries: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val trimmedQuery = query.trim()
    val isUidMode = trimmedQuery.isNotEmpty() && trimmedQuery.all { it.isDigit() }
    val willDirectStalk = isUidMode && zoneInput.isNotBlank()
    val canSubmit = trimmedQuery.isNotEmpty() && uiState !is SearchUiState.Loading
    val submit = {
        if (canSubmit) {
            keyboard?.hide()
            onSubmit()
        }
    }
    // An emptied field returns to the recent searches instead of stale results.
    val visibleState = if (trimmedQuery.isEmpty() && uiState !is SearchUiState.Loading) SearchUiState.Idle else uiState

    LaunchedEffect(currentPage, uiState) {
        if (uiState is SearchUiState.Success) {
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.search_title),
                subtitle = stringResource(R.string.search_subtitle),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            SearchField(
                query = query,
                isUidMode = isUidMode,
                submitDescription = if (willDirectStalk) "Buka profil" else stringResource(R.string.search_button),
                canSubmit = canSubmit,
                onQueryChange = onQueryChange,
                onSubmit = submit,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )

            AnimatedVisibility(visible = isUidMode) {
                OutlinedTextField(
                    value = zoneInput,
                    onValueChange = onZoneChange,
                    label = { Text(stringResource(R.string.search_zone_optional_hint)) },
                    supportingText = { Text("Isi Zone ID untuk langsung membuka profilnya") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(onSearch = { submit() }),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                        .testTag("search_optional_zone_input"),
                )
            }

            AnimatedContent(
                targetState = visibleState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "search_content",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { state ->
                when (state) {
                    is SearchUiState.Idle -> SearchStart(
                        recentQueries = recentSearchQueries,
                        onQueryClick = { q ->
                            keyboard?.hide()
                            onRecentQueryClick(q)
                        },
                        onRemoveQuery = onRemoveRecentQuery,
                        onClearQueries = onClearRecentQueries,
                    )

                    is SearchUiState.Loading -> SearchLoading(query = trimmedQuery)

                    is SearchUiState.Error -> SearchError(message = state.message, onRetry = submit)

                    is SearchUiState.Success -> if (state.payload.results.isEmpty()) {
                        SearchNotFound(
                            query = state.payload.query.ifBlank { trimmedQuery },
                            onClear = { onQueryChange("") },
                        )
                    } else {
                        SearchResults(
                            state = state,
                            currentPage = currentPage,
                            showBio = showPlayerBio,
                            showLatency = showLatencyBadge,
                            listState = listState,
                            onPageChange = onPageChange,
                            onPlayerClick = onPlayerClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    isUidMode: Boolean,
    submitDescription: String,
    canSubmit: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(stringResource(R.string.search_input_hint), maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        // The icon tells how the text will be read: digits are a User ID, anything else a nickname.
        leadingIcon = {
            Icon(
                imageVector = if (isUidMode) Icons.Rounded.Tag else Icons.Rounded.Person,
                contentDescription = if (isUidMode) "User ID" else "Nickname",
                modifier = Modifier.padding(start = 8.dp),
            )
        },
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_clear))
                    }
                }
                FilledIconButton(
                    onClick = onSubmit,
                    enabled = canSubmit,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("player_search_button"),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = submitDescription)
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            imeAction = if (isUidMode) ImeAction.Next else ImeAction.Search,
        ),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag("player_search_input"),
    )
}

@Composable
private fun SearchStart(
    recentQueries: List<String>,
    onQueryClick: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onClearQueries: () -> Unit,
) {
    if (recentQueries.isEmpty()) {
        CenteredScroll {
            EmptyStateView(
                title = stringResource(R.string.search_empty_title),
                subtitle = stringResource(R.string.search_empty_subtitle),
                imageRes = R.drawable.img_chibi_excited,
                isSticker = true,
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "recent_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_recent_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                TextButton(
                    onClick = onClearQueries,
                    modifier = Modifier.testTag("search_clear_history_button"),
                ) {
                    Text("Hapus semua")
                }
            }
        }
        itemsIndexed(recentQueries, key = { _, q -> "recent_$q" }) { index, q ->
            val tag = q.lowercase().replace(' ', '_')
            Surface(
                onClick = { onQueryClick(q) },
                shape = pixelGroupItemShape(index, recentQueries.size, outerCorner = 24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
                    .testTag("search_history_item_$tag"),
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 56.dp)
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = q,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { onRemoveQuery(q) },
                        modifier = Modifier.testTag("search_history_remove_$tag"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Hapus $q",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchLoading(query: String) {
    CenteredScroll {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            SearchingAnimation(modifier = Modifier.size(144.dp))
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.search_loading),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "“$query”",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Magnifier roaming over the badge; colors come from the theme, not from the JSON. */
@Composable
private fun SearchingAnimation(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.search_loading))
    val badge = MaterialTheme.colorScheme.primaryContainer.toArgb()
    val line = MaterialTheme.colorScheme.onPrimaryContainer.toArgb()
    val accent = MaterialTheme.colorScheme.primary.toArgb()
    LottieAnimation(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        dynamicProperties = rememberLottieDynamicProperties(
            rememberLottieDynamicProperty(LottieProperty.COLOR, badge, "cookie", "**"),
            rememberLottieDynamicProperty(LottieProperty.STROKE_COLOR, line, "glass", "**"),
            rememberLottieDynamicProperty(LottieProperty.COLOR, accent, "dot", "**"),
        ),
        modifier = modifier,
    )
}

@Composable
private fun SearchError(message: String, onRetry: () -> Unit) {
    CenteredScroll {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, modifier = Modifier.size(32.dp))
                Text(text = "Pencarian Gagal", style = MaterialTheme.typography.headlineSmall)
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("search_retry_button"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_retry))
                }
            }
        }
    }
}

@Composable
private fun SearchNotFound(query: String, onClear: () -> Unit) {
    CenteredScroll {
        EmptyStateView(
            title = "Pemain Tidak Ditemukan",
            subtitle = "Akun “$query” tidak ada atau belum terdaftar. Coba periksa ejaan nickname atau gunakan User ID.",
            imageRes = R.drawable.img_player_not_found,
            isSticker = true,
            actionLabel = "Cari Nama Lain",
            onAction = onClear,
            modifier = Modifier.testTag("search_not_found_view"),
        )
    }
}

@Composable
private fun CenteredScroll(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun SearchResults(
    state: SearchUiState.Success,
    currentPage: Int,
    showBio: Boolean,
    showLatency: Boolean,
    listState: LazyListState,
    onPageChange: (Int) -> Unit,
    onPlayerClick: (SearchPlayerItem) -> Unit,
) {
    val allResults = state.payload.results
    val totalPages = (allResults.size + SEARCH_PAGE_SIZE - 1) / SEARCH_PAGE_SIZE
    val safePage = currentPage.coerceIn(1, totalPages)
    val pageItems = remember(allResults, safePage) {
        allResults.drop((safePage - 1) * SEARCH_PAGE_SIZE).take(SEARCH_PAGE_SIZE)
    }
    val topMatch = pageItems.first().takeIf { safePage == 1 }
    val rows = if (topMatch != null) pageItems.drop(1) else pageItems

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "result_header") {
            ResultHeader(
                shown = allResults.size,
                totalFound = state.payload.totalFound,
                detail = buildList {
                    if (totalPages > 1) add("Hal $safePage/$totalPages")
                    if (showLatency) add(formatDurationMs(state.payload.ms))
                }.joinToString(" • "),
            )
        }

        if (!state.fallbackFrom.isNullOrBlank() && !state.fallbackUsed.isNullOrBlank()) {
            item(key = "fallback_notice") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                        .testTag("search_fallback_banner"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Hasil serupa untuk “${state.fallbackUsed}”.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (topMatch != null) {
            item(key = topMatch.listKey) {
                TopMatchCard(
                    player = topMatch,
                    showBio = showBio,
                    onClick = { onPlayerClick(topMatch) },
                    modifier = Modifier.padding(bottom = 9.dp),
                )
            }
        }

        itemsIndexed(rows, key = { _, player -> player.listKey }) { index, player ->
            PlayerRow(
                player = player,
                showBio = showBio,
                shape = pixelGroupItemShape(index, rows.size, outerCorner = 24.dp),
                onClick = { onPlayerClick(player) },
            )
        }

        if (totalPages > 1) {
            item(key = "pagination_bar") {
                PaginationBar(
                    currentPage = safePage,
                    totalPages = totalPages,
                    onPageSelected = onPageChange,
                    modifier = Modifier.padding(top = 13.dp),
                )
            }
        }
    }
}

private val SearchPlayerItem.listKey: String get() = "${playerId}_$resolvedZone"

private val SearchPlayerItem.displayName: String
    get() = "${regionFlagEmoji(countryCode)} $nickname".trim()

private val SearchPlayerItem.squadLabel: String?
    get() = squad?.takeIf { it.hasSquad && !it.name.isNullOrBlank() }
        ?.let { it.tag?.takeIf { tag -> tag.isNotBlank() } ?: it.name }

@Composable
private fun ResultHeader(shown: Int, totalFound: Int, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (totalFound > shown) {
                "${formatCount(shown)} dari ${formatCount(totalFound)} akun"
            } else {
                "${formatCount(shown)} akun cocok"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Text(
            text = detail,
            style = MonoLabelStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The first hit gets the only accent container on the page, since it is the likeliest tap. */
@Composable
private fun TopMatchCard(
    player: SearchPlayerItem,
    showBio: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = MaterialTheme.colorScheme.onPrimaryContainer
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = content,
        modifier = modifier
            .fillMaxWidth()
            .testTag("search_result_${player.listKey}"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PlayerAvatar(
                    url = player.resolvedAvatar,
                    contentDescription = player.nickname,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(expressiveCookieShape()),
                    cornerRadiusDp = 0,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Paling cocok", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = player.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${player.playerId} (${player.resolvedZone})",
                        style = MonoLabelStyle,
                    )
                }
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TopMatchStat("Rank", player.currentRank ?: "Unranked", Modifier.weight(1.4f))
                TopMatchStat("Skin", formatCount(player.skinCount), Modifier.weight(0.8f))
                TopMatchStat("Level", "${player.level}", Modifier.weight(0.8f))
            }
            val footer = listOfNotNull(
                player.squadLabel?.let { "Squad $it" },
                player.lastActiveAgo?.takeIf { it.isNotBlank() }?.let { "Aktif $it" },
            ).joinToString(" • ")
            if (footer.isNotEmpty()) {
                Text(text = footer, style = MaterialTheme.typography.bodySmall)
            }
            PlayerBio(player, showBio)
        }
    }
}

@Composable
private fun TopMatchStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 22.sp, stepSize = 1.sp),
        )
        Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun PlayerRow(
    player: SearchPlayerItem,
    showBio: Boolean,
    shape: Shape,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_result_${player.listKey}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PlayerAvatar(
                url = player.resolvedAvatar,
                contentDescription = player.nickname,
                modifier = Modifier.size(52.dp),
                cornerRadiusDp = 50,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = player.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${player.playerId} (${player.resolvedZone})",
                    style = MonoLabelStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = listOfNotNull(
                        player.currentRank ?: "Unranked",
                        "${formatCount(player.skinCount)} skin",
                        "Lv.${player.level}",
                        player.squadLabel,
                        player.lastActiveAgo?.takeIf { it.isNotBlank() },
                    // Non-breaking spaces keep each fact whole when the line wraps.
                    ).joinToString(" • ") { it.replace(' ', '\u00A0') },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                PlayerBio(player, showBio, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PlayerBio(player: SearchPlayerItem, show: Boolean, color: Color = LocalContentColor.current) {
    if (show && !player.bio.isNullOrBlank()) {
        Text(
            text = "“${player.bio}”",
            style = MaterialTheme.typography.bodySmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PaginationBar(
    currentPage: Int,
    totalPages: Int,
    onPageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = { onPageSelected(currentPage - 1) },
                enabled = currentPage > 1,
                modifier = Modifier.testTag("pagination_prev"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Halaman sebelumnya",
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 2.dp),
            ) {
                items((1..totalPages).toList(), key = { it }) { page ->
                    val selected = page == currentPage
                    if (selected) {
                        FilledIconButton(
                            onClick = { onPageSelected(page) },
                            modifier = Modifier.testTag("pagination_page_$page"),
                        ) {
                            Text(
                                text = "$page",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { onPageSelected(page) },
                            modifier = Modifier.testTag("pagination_page_$page"),
                        ) {
                            Text(
                                text = "$page",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = { onPageSelected(currentPage + 1) },
                enabled = currentPage < totalPages,
                modifier = Modifier.testTag("pagination_next"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Halaman berikutnya",
                )
            }
        }
    }
}
