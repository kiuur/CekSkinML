package com.example.ui.poster

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.remote.SkinItem
import com.example.data.remote.StalkResponse
import com.example.ui.theme.tierColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun PosterGeneratorDialog(
    response: StalkResponse,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val nickname = response.profile?.nickname?.ifBlank { "Player" } ?: "Player"
    val allSortedSkins = remember(response.skins) { PosterGenerator.sortedSkins(response) }

    val availableTiers = remember(allSortedSkins) {
        val counts = allSortedSkins.groupingBy { it.tier.trim().lowercase(Locale.ROOT) }.eachCount()
        val known = PosterGenerator.TIER_PRIORITY.filter { (counts[it] ?: 0) > 0 }
        val rest = counts.keys
            .filter { it.isNotBlank() && it !in known }
            .sorted()
        (known + rest).map { it to (counts[it] ?: 0) }
    }

    val availableSeries = remember(allSortedSkins) {
        val counts = allSortedSkins
            .groupingBy { PosterGenerator.skinTag(it) }
            .eachCount()
            .filterKeys { it.isNotBlank() && !it.equals("Lainnya", ignoreCase = true) }
        counts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key to it.value }
    }

    val defaultTiers = remember(availableTiers) {
        val featured = setOf("legend", "grand", "exquisite", "deluxe")
        val presentFeatured = availableTiers.map { it.first }.filter { it in featured }.toSet()
        if (presentFeatured.isNotEmpty()) presentFeatured else availableTiers.map { it.first }.toSet()
    }

    var options by remember(response) {
        mutableStateOf(
            PosterOptions(
                theme = PosterTheme.DARK,
                selectedTiers = defaultTiers,
                selectedSkinKeys = null,
                maxSkins = 40,
                showLabels = true,
            ),
        )
    }
    var showSkinPicker by remember { mutableStateOf(false) }
    var showAllTags by remember { mutableStateOf(false) }
    var renderTrigger by remember { mutableIntStateOf(0) }
    var isGenerating by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(PosterProgress("Menyiapkan…", 0f)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var posterBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var localFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(localFeedback) {
        if (localFeedback != null) {
            delay(2600L)
            localFeedback = null
        }
    }

    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(options, renderTrigger) {
        isGenerating = true
        errorMsg = null
        zoom = 1f
        offsetX = 0f
        offsetY = 0f
        try {
            val bmp = PosterGenerator.generate(
                context = context,
                response = response,
                options = options,
                onProgress = { progress = it },
            )
            posterBitmap = bmp
        } catch (e: Exception) {
            errorMsg = e.message ?: "Gagal membuat poster."
        } finally {
            isGenerating = false
        }
    }

    if (showSkinPicker) {
        val currentActiveKeys = remember(options, response) {
            PosterGenerator.selectSkinsForPoster(response, options)
                .mapTo(linkedSetOf()) { PosterGenerator.skinSelectionKey(it) }
        }
        PosterSkinPickerDialog(
            allSkins = allSortedSkins,
            availableTiers = availableTiers,
            initialSelectedKeys = options.selectedSkinKeys ?: currentActiveKeys,
            onDismiss = { showSkinPicker = false },
            onConfirm = { pickedKeys ->
                options = options.copy(
                    selectedSkinKeys = pickedKeys,
                )
                showSkinPicker = false
            },
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Google Pixel / M3 Expressive Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    FilledTonalIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("poster_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                        )
                    }
                    Column {
                        Text(
                            text = "Poster Skin",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "$nickname • ${options.theme.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = { renderTrigger++ },
                    enabled = !isGenerating,
                    modifier = Modifier.testTag("poster_regenerate_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Render ulang",
                    )
                }
            }

            // Preview Canvas Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isGenerating -> {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 28.dp, vertical = 32.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                                Text(
                                    text = progress.message,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                LinearProgressIndicator(
                                    progress = { progress.fraction.coerceIn(0f, 1f) },
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                )
                                Text(
                                    text = "${(progress.fraction * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    errorMsg != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = errorMsg ?: "Terjadi kesalahan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FilledTonalButton(
                                onClick = { renderTrigger++ },
                                shape = CircleShape,
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Coba Lagi")
                            }
                        }
                    }

                    posterBitmap != null -> {
                        val imageBmp = remember(posterBitmap) { posterBitmap!!.asImageBitmap() }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .pointerInput(posterBitmap) {
                                    detectTransformGestures { _, pan, gestureZoom, _ ->
                                        val nextZoom = (zoom * gestureZoom).coerceIn(1f, 4f)
                                        zoom = nextZoom
                                        if (nextZoom > 1f) {
                                            offsetX += pan.x
                                            offsetY += pan.y
                                        } else {
                                            offsetX = 0f
                                            offsetY = 0f
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                bitmap = imageBmp,
                                contentDescription = "Poster koleksi skin $nickname",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = zoom
                                        scaleY = zoom
                                        translationX = offsetX
                                        translationY = offsetY
                                    },
                            )
                        }
                    }
                }

                localFeedback?.let { msg ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.inverseSurface,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // Bottom GoPix / M3 Expressive options & export dock
            val activeSelectionCount = remember(options, response) {
                PosterGenerator.selectSkinsForPoster(response, options).size
            }
            PosterPixelDock(
                cornerRadius = 28.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Row 1: Poster theme selector with spring-gliding tonal pill indicator
                    PosterPixelFilterRail(
                        selectedKey = options.theme,
                        pillHeight = 34.dp,
                    ) { registerItem ->
                        PosterTheme.entries.forEach { theme ->
                            PixelPosterThemeChip(
                                theme = theme,
                                selected = options.theme == theme,
                                enabled = !isGenerating,
                                onClick = { options = options.copy(theme = theme) },
                                onPositioned = { left, width -> registerItem(theme, left, width) },
                                testTag = "poster_theme_${theme.name.lowercase()}",
                            )
                        }
                    }

                    // Section header for tier & card selection
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Filter Tier Skin",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "$activeSelectionCount skin tampil",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }

                    // Row 2: Tier multi-select filter rail & custom card picker
                    PosterPixelFilterRail(
                        selectedKey = null,
                        pillHeight = 36.dp,
                    ) { _ ->
                        PixelPosterPickerActionButton(
                            customCount = options.selectedSkinKeys?.size,
                            enabled = !isGenerating && allSortedSkins.isNotEmpty(),
                            onClick = { showSkinPicker = true },
                            testTag = "poster_opt_pick_cards",
                        )

                        val isAllMode = options.selectedSkinKeys == null &&
                            options.selectedTiers.isEmpty() &&
                            options.selectedSeries.isEmpty()
                        PixelPosterTierPill(
                            label = "Semua",
                            count = allSortedSkins.size,
                            accentColor = MaterialTheme.colorScheme.primary,
                            selected = isAllMode,
                            enabled = !isGenerating,
                            onClick = {
                                options = options.copy(
                                    selectedTiers = emptySet(),
                                    selectedSeries = emptySet(),
                                    selectedSkinKeys = null,
                                )
                            },
                            testTag = "poster_opt_tier_all",
                        )

                        availableTiers.forEach { (tier, count) ->
                            val isSelected = options.selectedSkinKeys == null && tier in options.selectedTiers
                            val displayName = tier.replaceFirstChar { it.uppercase(Locale.ROOT) }
                            PixelPosterTierPill(
                                label = displayName,
                                count = count,
                                accentColor = tierColor(tier),
                                selected = isSelected,
                                enabled = !isGenerating,
                                onClick = {
                                    val base = if (options.selectedSkinKeys != null) emptySet() else options.selectedTiers
                                    val next = if (tier in base) base - tier else base + tier
                                    options = options.copy(
                                        selectedTiers = next,
                                        selectedSeries = emptySet(),
                                        selectedSkinKeys = null,
                                    )
                                },
                                testTag = "poster_opt_tier_$tier",
                            )
                        }
                    }

                    // Row 2b: Moonton skin tags (Epic, StarLight, Collector, Neobeast, KOF, ...)
                    if (availableSeries.isNotEmpty()) {
                        PosterPixelFilterRail(
                            selectedKey = null,
                            pillHeight = 36.dp,
                        ) { _ ->
                            val visibleSeries = if (showAllTags) availableSeries else availableSeries.take(14)
                            visibleSeries.forEach { (series, count) ->
                                val isSelected = options.selectedSkinKeys == null && series in options.selectedSeries
                                PixelPosterTierPill(
                                    label = series,
                                    count = count,
                                    accentColor = seriesAccent(series),
                                    selected = isSelected,
                                    enabled = !isGenerating,
                                    onClick = {
                                        val base = if (options.selectedSkinKeys != null) emptySet() else options.selectedSeries
                                        val next = if (series in base) base - series else base + series
                                        options = options.copy(
                                            selectedSeries = next,
                                            selectedTiers = emptySet(),
                                            selectedSkinKeys = null,
                                        )
                                    },
                                    testTag = "poster_opt_series_${series.lowercase(Locale.ROOT).replace(' ', '_')}",
                                )
                            }
                            if (availableSeries.size > 14) {
                                PixelPosterOptionChip(
                                    label = if (showAllTags) {
                                        "Sedikitkan Tag"
                                    } else {
                                        "Semua Tag (+${availableSeries.size - 14})"
                                    },
                                    selected = showAllTags,
                                    enabled = !isGenerating,
                                    onClick = { showAllTags = !showAllTags },
                                    testTag = "poster_opt_series_more",
                                )
                            }
                        }
                    }

                    // Row 3: Limit & label options with shape-morphing GoPix pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (options.selectedSkinKeys == null) {
                            listOf(24, 40, 64, 0).forEach { limit ->
                                val lbl = if (limit == 0) "Tanpa Batas" else "$limit Skin"
                                PixelPosterOptionChip(
                                    label = lbl,
                                    selected = options.maxSkins == limit,
                                    enabled = !isGenerating,
                                    onClick = { options = options.copy(maxSkins = limit) },
                                    testTag = "poster_opt_limit_$limit",
                                )
                            }
                        }
                        PixelPosterOptionChip(
                            label = if (options.showLabels) "Label: Ya" else "Label: Tidak",
                            selected = options.showLabels,
                            enabled = !isGenerating,
                            onClick = { options = options.copy(showLabels = !options.showLabels) },
                            testTag = "poster_opt_labels",
                        )
                    }

                    // Export buttons: Expressive pill tonal + primary pair
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilledTonalButton(
                            onClick = {
                                val bmp = posterBitmap ?: return@FilledTonalButton
                                scope.launch {
                                    isSaving = true
                                    val res = PosterGenerator.saveToGallery(context, bmp, nickname)
                                    isSaving = false
                                    res.fold(
                                        onSuccess = {
                                            localFeedback = "Poster tersimpan di Pictures/MLFinder"
                                            onShowMessage("Poster tersimpan di Pictures/MLFinder")
                                        },
                                        onFailure = {
                                            val err = it.message ?: "Gagal menyimpan poster"
                                            localFeedback = err
                                            onShowMessage(err)
                                        },
                                    )
                                }
                            },
                            enabled = posterBitmap != null && !isGenerating && !isSaving,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("poster_save_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSaving) "Menyimpan…" else "Simpan", maxLines = 1)
                        }

                        Button(
                            onClick = {
                                val bmp = posterBitmap ?: return@Button
                                scope.launch {
                                    isSharing = true
                                    val res = PosterGenerator.sharePoster(context, bmp, nickname)
                                    isSharing = false
                                    res.onFailure {
                                        val err = it.message ?: "Gagal membagikan poster"
                                        localFeedback = err
                                        onShowMessage(err)
                                    }
                                }
                            },
                            enabled = posterBitmap != null && !isGenerating && !isSharing,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("poster_share_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSharing) "Menyiapkan…" else "Bagikan", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterSkinPickerDialog(
    allSkins: List<SkinItem>,
    availableTiers: List<Pair<String, Int>>,
    initialSelectedKeys: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var activeTierFilter by remember { mutableStateOf<String?>(null) }
    var selectedKeys by remember { mutableStateOf(initialSelectedKeys) }

    val filteredSkins by remember(allSkins, search, activeTierFilter) {
        derivedStateOf {
            val q = search.trim().lowercase(Locale.ROOT)
            allSkins.filter { skin ->
                val matchesTier = activeTierFilter == null ||
                    skin.tier.trim().lowercase(Locale.ROOT) == activeTierFilter
                val matchesQuery = q.isEmpty() ||
                    skin.name.lowercase(Locale.ROOT).contains(q) ||
                    skin.hero.lowercase(Locale.ROOT).contains(q)
                matchesTier && matchesQuery
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    FilledTonalIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("poster_picker_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                        )
                    }
                    Column {
                        Text(
                            text = "Pilih Kartu Skin",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${selectedKeys.size} dari ${allSkins.size} skin dipilih",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Button(
                    onClick = { onConfirm(selectedKeys) },
                    enabled = selectedKeys.isNotEmpty(),
                    shape = CircleShape,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("poster_picker_apply"),
                ) {
                    Text("Terapkan (${selectedKeys.size})")
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari nama hero atau skin…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Bersihkan")
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("poster_picker_search"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            val pickerFilterAccent = activeTierFilter?.let { tierColor(it) } ?: MaterialTheme.colorScheme.primary

            PosterPixelFilterRail(
                selectedKey = activeTierFilter ?: "__ALL__",
                pillHeight = 36.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                indicatorColor = pickerFilterAccent.copy(alpha = 0.22f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) { registerItem ->
                PixelPosterTierPill(
                    label = "Semua",
                    count = allSkins.size,
                    accentColor = MaterialTheme.colorScheme.primary,
                    selected = activeTierFilter == null,
                    enabled = true,
                    onClick = { activeTierFilter = null },
                    drawOwnSurface = false,
                    onPositioned = { left, width -> registerItem("__ALL__", left, width) },
                    testTag = "poster_picker_filter_all",
                )
                availableTiers.forEach { (tier, count) ->
                    val displayName = tier.replaceFirstChar { it.uppercase(Locale.ROOT) }
                    PixelPosterTierPill(
                        label = displayName,
                        count = count,
                        accentColor = tierColor(tier),
                        selected = activeTierFilter == tier,
                        enabled = true,
                        onClick = { activeTierFilter = if (activeTierFilter == tier) null else tier },
                        drawOwnSurface = false,
                        onPositioned = { left, width -> registerItem(tier, left, width) },
                        testTag = "poster_picker_filter_$tier",
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        val visibleKeys = filteredSkins.map { PosterGenerator.skinSelectionKey(it) }
                        selectedKeys = selectedKeys + visibleKeys
                    },
                    modifier = Modifier.testTag("poster_picker_select_visible"),
                ) {
                    Text("Pilih yang Tampil (${filteredSkins.size})")
                }
                TextButton(
                    onClick = {
                        val visibleKeys = filteredSkins.mapTo(hashSetOf()) { PosterGenerator.skinSelectionKey(it) }
                        selectedKeys = selectedKeys - visibleKeys
                    },
                    modifier = Modifier.testTag("poster_picker_clear_visible"),
                ) {
                    Text("Lepas yang Tampil")
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                items(
                    items = filteredSkins,
                    key = { skin -> PosterGenerator.skinSelectionKey(skin) + "_" + skin.img.orEmpty() },
                ) { skin ->
                    val key = PosterGenerator.skinSelectionKey(skin)
                    val checked = key in selectedKeys
                    val cardShape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.68f)
                            .clip(cardShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(
                                width = if (checked) 2.5.dp else 0.dp,
                                color = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = cardShape,
                            )
                            .clickable {
                                selectedKeys = if (checked) selectedKeys - key else selectedKeys + key
                            }
                            .testTag("poster_picker_card_${skin.name}"),
                    ) {
                        if (!skin.img.isNullOrBlank()) {
                            AsyncImage(
                                model = skin.img,
                                contentDescription = skin.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.55f to Color.Transparent,
                                            1.0f to Color.Black.copy(alpha = 0.88f),
                                        ),
                                    ),
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(7.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (checked) MaterialTheme.colorScheme.primary
                                    else Color.Black.copy(alpha = 0.56f),
                                )
                                .border(
                                    width = 1.25.dp,
                                    color = if (checked) MaterialTheme.colorScheme.onPrimary else Color.White.copy(alpha = 0.55f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (checked) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Dipilih",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp),
                        ) {
                            Text(
                                text = skin.name.ifBlank { "-" },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = skin.hero,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

private val SeriesAccents = listOf(
    Color(0xFF7C9CFF),
    Color(0xFF4FD1C5),
    Color(0xFFF6AD55),
    Color(0xFFF687B3),
    Color(0xFF9F7AEA),
    Color(0xFF68D391),
    Color(0xFF63B3ED),
    Color(0xFFFBBF24),
)

/** Stable accent per Moonton tag so every series pill has its own colour. */
private fun seriesAccent(name: String): Color {
    var hash = 0
    for (ch in name.lowercase(Locale.ROOT)) hash = hash * 31 + ch.code
    val idx = ((hash % SeriesAccents.size) + SeriesAccents.size) % SeriesAccents.size
    return SeriesAccents[idx]
}
