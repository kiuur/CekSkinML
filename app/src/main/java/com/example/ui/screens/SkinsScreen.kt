package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SkinViewMode
import com.example.data.remote.SkinItem
import com.example.data.remote.StalkResponse
import com.example.ui.components.CompactSkinViewToggle
import com.example.ui.components.EdgeBlurPosition
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ScrollEdgeBlurOverlay
import com.example.ui.components.SkinCategoryCarouselSection
import com.example.ui.components.SkinListCategorySection
import com.example.ui.components.groupSkinsByTier
import com.example.ui.poster.PosterGeneratorDialog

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
    if (response == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("skins_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Galeri Skin",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                FilledTonalIconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("skins_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Galeri Skin",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${groupedSeries.size} tier • ${filteredSkins.size} skin",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            CompactSkinViewToggle(
                selectedMode = skinViewMode,
                onModeSelected = onSkinViewModeChange,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            placeholder = { Text(stringResource(R.string.skins_search_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_clear))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("skins_search_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (allSkins.isNotEmpty()) {
            Button(
                onClick = { showPosterDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp)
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
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (groupedSeries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
            val listLayer = rememberGraphicsLayer()
            var listOffsetInRoot by remember { mutableStateOf(Offset.Zero) }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { listOffsetInRoot = it.positionInRoot() }
                        .drawWithContent {
                            listLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(listLayer)
                        },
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

                ScrollEdgeBlurOverlay(
                    position = EdgeBlurPosition.TOP,
                    height = 42.dp,
                    backdropLayer = listLayer,
                    backdropOffsetInRoot = listOffsetInRoot,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}
