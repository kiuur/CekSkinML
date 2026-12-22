package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SkinViewMode
import com.example.data.remote.SkinItem
import com.example.data.remote.StalkResponse
import com.example.ui.components.AppTopBar
import com.example.ui.components.CompactSkinViewToggle
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SkinCategoryCarouselSection
import com.example.ui.components.SkinListCategorySection
import com.example.ui.components.groupSkinsByTier
import com.example.ui.poster.PosterGeneratorDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkinsScreen(
    response: StalkResponse?,
    searchQuery: String,
    zoomEffect: Boolean,
    skinViewMode: SkinViewMode,
    onSkinViewModeChange: (SkinViewMode) -> Unit,
    onQueryChange: (String) -> Unit,
    onSkinClick: (SkinItem) -> Unit,
    onBack: () -> Unit,
    onGoToHome: () -> Unit,
    onShowToast: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    if (response == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                AppTopBar(
                    title = stringResource(R.string.home_skins_title),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("skins_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                EmptyStateView(
                    title = stringResource(R.string.skins_empty_title),
                    subtitle = stringResource(R.string.skins_empty_subtitle),
                    actionLabel = stringResource(R.string.nav_home),
                    onAction = onGoToHome,
                )
            }
        }
        return
    }

    val allSkins = response.skins
    val filteredSkins by remember(allSkins, searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) allSkins
            else allSkins.filter { skin ->
                skin.hero.lowercase().contains(q) ||
                    skin.name.lowercase().contains(q) ||
                    skin.series.lowercase().contains(q)
            }
        }
    }

    val groupedSeries = remember(filteredSkins) { groupSkinsByTier(filteredSkins) }
    var showPosterDialog by remember { mutableStateOf(false) }

    if (showPosterDialog && allSkins.isNotEmpty()) {
        PosterGeneratorDialog(
            response = response,
            onDismiss = { showPosterDialog = false },
            onShowMessage = onShowToast,
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.home_skins_title),
                subtitle = "${groupedSeries.size} tier • ${filteredSkins.size} skin",
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("skins_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    CompactSkinViewToggle(
                        selectedMode = skinViewMode,
                        onModeSelected = onSkinViewModeChange,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.skins_search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_clear))
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("skins_search_input"),
            )

            if (allSkins.isNotEmpty()) {
                Button(
                    onClick = { showPosterDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .heightIn(min = 48.dp)
                        .testTag("skins_generate_poster_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate Poster Skin (${allSkins.size} skin)",
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (groupedSeries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                    EmptyStateView(
                        title = stringResource(R.string.skins_no_match),
                        subtitle = "Coba kata kunci hero, nama skin, atau seri lainnya.",
                        imageRes = R.drawable.img_skins_empty,
                        isSticker = true,
                        actionLabel = "Reset",
                        onAction = { onQueryChange("") },
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    when (skinViewMode) {
                        SkinViewMode.CAROUSEL -> {
                            items(
                                items = groupedSeries,
                                key = { "carousel_${it.first}" },
                            ) { (seriesName, seriesSkins) ->
                                SkinCategoryCarouselSection(
                                    seriesName = seriesName,
                                    skins = seriesSkins,
                                    zoomEffect = zoomEffect,
                                    onSkinClick = onSkinClick,
                                )
                            }
                        }

                        SkinViewMode.LIST -> {
                            items(
                                items = groupedSeries,
                                key = { "list_${it.first}" },
                            ) { (seriesName, seriesSkins) ->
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
        }
    }
}
