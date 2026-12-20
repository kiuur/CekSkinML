package com.example.ui.poster

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
                .background(Color(0xFF040406))
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("poster_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = Color.White,
                        )
                    }
                    Column {
                        Text(
                            text = "Poster Skin",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            text = "$nickname • ${options.theme.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                IconButton(
                    onClick = { renderTrigger++ },
                    enabled = !isGenerating,
                    modifier = Modifier.testTag("poster_regenerate_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Render ulang",
                        tint = if (isGenerating) Color.White.copy(alpha = 0.35f) else Color.White,
                    )
                }
            }

            HorizontalDivider(thickness = 0.75.dp, color = Color.White.copy(alpha = 0.10f))

            // Preview area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isGenerating -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Text(
                                text = progress.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                            )
                            LinearProgressIndicator(
                                progress = { progress.fraction.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape),
                            )
                            Text(
                                text = "${(progress.fraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.6f),
                            )
                        }
                    }

                    errorMsg != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = errorMsg ?: "Terjadi kesalahan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            OutlinedButton(
                                onClick = { renderTrigger++ },
                                shape = RoundedCornerShape(12.dp),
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
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                .background(Color(0xFF09090C))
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
                        color = Color(0xEC16161B),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                            .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Bottom options & export bar
            val activeSelectionCount = remember(options, response) {
                PosterGenerator.selectSkinsForPoster(response, options).size
            }
            Surface(
                color = Color(0xFF0A0A0E),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.75.dp, Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Row 1: Color palette capsule pills (Gelap, Putih, Biru Putih, Biru)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PosterTheme.entries.forEach { theme ->
                            PosterThemeChip(
                                theme = theme,
                                selected = options.theme == theme,
                                enabled = !isGenerating,
                                onClick = { options = options.copy(theme = theme) },
                                testTag = "poster_theme_${theme.name.lowercase()}",
                            )
                        }
                    }

                    // Section label for tier & card selection
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "FILTER TIER SKIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.9.sp,
                            ),
                            color = Color.White.copy(alpha = 0.48f),
                        )
                        Text(
                            text = "$activeSelectionCount skin tampil",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                        )
                    }

                    // Row 2: Redesigned tier skin capsule selector & custom card picker
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PosterPickerActionButton(
                            customCount = options.selectedSkinKeys?.size,
                            enabled = !isGenerating && allSortedSkins.isNotEmpty(),
                            onClick = { showSkinPicker = true },
                            testTag = "poster_opt_pick_cards",
                        )

                        val isAllMode = options.selectedSkinKeys == null &&
                            options.selectedTiers.isEmpty() &&
                            options.selectedSeries.isEmpty()
                        PosterTierPill(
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
                            PosterTierPill(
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val visibleSeries = if (showAllTags) availableSeries else availableSeries.take(14)
                            visibleSeries.forEach { (series, count) ->
                                val isSelected = options.selectedSkinKeys == null && series in options.selectedSeries
                                PosterTierPill(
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
                                PosterOptionChip(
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

                    // Row 3: Limit & label capsule pills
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
                                PosterOptionChip(
                                    label = lbl,
                                    selected = options.maxSkins == limit,
                                    enabled = !isGenerating,
                                    onClick = { options = options.copy(maxSkins = limit) },
                                    testTag = "poster_opt_limit_$limit",
                                )
                            }
                        }
                        PosterOptionChip(
                            label = if (options.showLabels) "Label: Ya" else "Label: Tidak",
                            selected = options.showLabels,
                            enabled = !isGenerating,
                            onClick = { options = options.copy(showLabels = !options.showLabels) },
                            testTag = "poster_opt_labels",
                        )
                    }

                    // Export buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val bmp = posterBitmap ?: return@OutlinedButton
                                scope.launch {
                                    isSaving = true
                                    val res = PosterGenerator.saveToGallery(context, bmp, nickname)
                                    isSaving = false
                                    res.fold(
                                        onSuccess = {
                                            localFeedback = "Poster tersimpan di Pictures/kk6ay"
                                            onShowMessage("Poster tersimpan di Pictures/kk6ay")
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
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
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
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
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
                .background(Color(0xFF060609))
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("poster_picker_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = Color.White,
                        )
                    }
                    Column {
                        Text(
                            text = "Pilih Kartu Skin",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                        Text(
                            text = "${selectedKeys.size} dari ${allSkins.size} skin dipilih",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    }
                }

                Button(
                    onClick = { onConfirm(selectedKeys) },
                    enabled = selectedKeys.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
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
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                    focusedContainerColor = Color(0xFF121216),
                    unfocusedContainerColor = Color(0xFF121216),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("poster_picker_search"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PosterTierPill(
                    label = "Semua",
                    count = allSkins.size,
                    accentColor = MaterialTheme.colorScheme.primary,
                    selected = activeTierFilter == null,
                    enabled = true,
                    onClick = { activeTierFilter = null },
                    testTag = "poster_picker_filter_all",
                )
                availableTiers.forEach { (tier, count) ->
                    val displayName = tier.replaceFirstChar { it.uppercase(Locale.ROOT) }
                    PosterTierPill(
                        label = displayName,
                        count = count,
                        accentColor = tierColor(tier),
                        selected = activeTierFilter == tier,
                        enabled = true,
                        onClick = { activeTierFilter = if (activeTierFilter == tier) null else tier },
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
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF16161C))
                            .border(
                                width = if (checked) 2.dp else 1.dp,
                                color = if (checked) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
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
                                .padding(6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (checked) MaterialTheme.colorScheme.primary
                                    else Color.Black.copy(alpha = 0.56f),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (checked) Color.White else Color.White.copy(alpha = 0.45f),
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

@Composable
private fun PosterThemeChip(
    theme: PosterTheme,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
        else Color(0xFF15151C),
        animationSpec = tween(180),
        label = "theme_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        else Color.White.copy(alpha = 0.12f),
        animationSpec = tween(180),
        label = "theme_border",
    )

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .height(34.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.1.dp, borderColor, CircleShape)
                .padding(horizontal = 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(Color(theme.swatchBgArgb))
                    .border(1.25.dp, Color(theme.swatchAccentArgb), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .background(Color(theme.swatchAccentArgb)),
                )
            }
            Text(
                text = theme.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PosterPickerActionButton(
    customCount: Int?,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val active = customCount != null
    val primary = MaterialTheme.colorScheme.primary
    val containerBrush = if (active) {
        Brush.horizontalGradient(
            colors = listOf(primary.copy(alpha = 0.34f), primary.copy(alpha = 0.18f)),
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF1F212C), Color(0xFF181922)),
        )
    }

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .height(36.dp)
                .clip(CircleShape)
                .background(containerBrush)
                .border(
                    width = 1.25.dp,
                    color = if (active) primary.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.20f),
                    shape = CircleShape,
                )
                .padding(horizontal = 13.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.GridView,
                contentDescription = null,
                tint = if (active) Color.White else primary,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "Pilih Kartu",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = Color.White,
                maxLines = 1,
            )
            if (customCount != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(primary)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$customCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PosterTierPill(
    label: String,
    count: Int,
    accentColor: Color,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.12f),
        animationSpec = tween(180),
        label = "tier_pill_border",
    )
    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.28f),
                accentColor.copy(alpha = 0.14f),
            ),
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF14141B), Color(0xFF14141B)),
        )
    }

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .height(36.dp)
                .clip(CircleShape)
                .background(bgBrush)
                .border(
                    width = if (selected) 1.35.dp else 1.dp,
                    color = borderColor,
                    shape = CircleShape,
                )
                .padding(start = 10.dp, end = 9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(if (selected) 15.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (selected) accentColor else accentColor.copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else Color.White.copy(alpha = 0.80f),
                maxLines = 1,
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (selected) accentColor.copy(alpha = 0.30f)
                        else Color.White.copy(alpha = 0.08f),
                    )
                    .padding(horizontal = 6.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PosterOptionChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
        else Color(0xFF15151C),
        animationSpec = tween(180),
        label = "opt_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
        else Color.White.copy(alpha = 0.11f),
        animationSpec = tween(180),
        label = "opt_border",
    )

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(32.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, borderColor, CircleShape)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else Color.White.copy(alpha = 0.74f),
                maxLines = 1,
            )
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
