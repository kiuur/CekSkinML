package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StalkHistoryEntity
import com.example.data.remote.StalkResponse
import com.example.ui.components.AppTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PixelIconBadge
import com.example.ui.components.PixelProgressTrack
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.QsMetricBlock
import com.example.ui.components.SectionHeader
import com.example.ui.components.expressiveCookieShape
import com.example.ui.components.formatCount
import com.example.ui.components.groupSkinsBySeries
import com.example.ui.theme.statBarSolidColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    favoriteAccounts: List<StalkHistoryEntity>,
    parseSnapshot: (StalkHistoryEntity) -> StalkResponse?,
    onOpenFavoriteInHome: (StalkHistoryEntity) -> Unit,
    onBack: () -> Unit,
    onGoToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    if (favoriteAccounts.isEmpty()) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                AppTopBar(
                    title = stringResource(R.string.settings_item_stats),
                    subtitle = "Statistik khusus akun favorit",
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("stats_back_button"),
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
                    title = "Belum Ada Akun Favorit",
                    subtitle = "Kamu belum menambahkan favorit pada akun.",
                    imageRes = R.drawable.img_chibi_excited,
                    isSticker = true,
                    actionLabel = stringResource(R.string.nav_home),
                    onAction = onGoToHome,
                )
            }
        }
        return
    }

    var selectedKey by remember(favoriteAccounts) {
        mutableStateOf(favoriteAccounts.first().accountKey)
    }

    LaunchedEffect(favoriteAccounts) {
        if (favoriteAccounts.none { it.accountKey == selectedKey }) {
            selectedKey = favoriteAccounts.first().accountKey
        }
    }

    val selectedEntry = favoriteAccounts.firstOrNull { it.accountKey == selectedKey }
        ?: favoriteAccounts.first()
    val response = remember(selectedEntry) { parseSnapshot(selectedEntry) }
    val profile = response?.profile

    val groupedSkins = remember(response?.skins) {
        if (response != null) groupSkinsBySeries(response.skins) else emptyList()
    }
    val seriesList = remember(response?.skinsSummary, groupedSkins) {
        response?.skinsSummary?.bySeries
            ?.filter { it.count > 0 }
            ?.sortedByDescending { it.count }
            ?.map { it.name to it.count }
            ?.takeIf { it.isNotEmpty() }
            ?: groupedSkins.map { it.first to it.second.size }
    }
    val totalListedSkins = remember(response?.skins, seriesList) {
        (response?.skins?.size?.takeIf { it > 0 } ?: seriesList.sumOf { it.second }).coerceAtLeast(1)
    }
    val paintedCount = remember(response?.skins) { response?.skins?.count { it.painted } ?: 0 }
    val maxSeriesCount = remember(seriesList) { (seriesList.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_item_stats),
                subtitle = "${favoriteAccounts.size} akun favorit tersimpan",
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("stats_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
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
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(favoriteAccounts, key = { it.accountKey }) { entry ->
                        val selected = entry.accountKey == selectedEntry.accountKey
                        FilterChip(
                            selected = selected,
                            onClick = { selectedKey = entry.accountKey },
                            leadingIcon = {
                                PlayerAvatar(
                                    url = entry.avatarUrl,
                                    contentDescription = entry.nickname,
                                    modifier = Modifier.size(22.dp),
                                    cornerRadiusDp = 50,
                                )
                            },
                            label = {
                                Text(
                                    text = entry.nickname,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag("fav_stats_chip_${entry.accountKey}"),
                        )
                    }
                }
            }

            if (profile == null) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateView(
                            title = "Snapshot Tidak Tersedia",
                            subtitle = "Buka akun ini di Home agar data statistik terbaru dimuat.",
                            actionLabel = "Buka di Home",
                            onAction = { onOpenFavoriteInHome(selectedEntry) },
                        )
                    }
                }
                return@LazyColumn
            }

            // Rank Spotlight Card (MD3 primaryContainer)
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${profile.nickname} • ID ${profile.id} (${profile.zone})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = profile.rank ?: "Unranked",
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(expressiveCookieShape(lobes = 10, amplitude = 0.09f))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RankPill(icon = Icons.Rounded.Star, text = "${profile.stars} Bintang")
                            RankPill(icon = Icons.Rounded.Shield, text = "${formatCount(profile.rankPoints)} Poin")
                        }

                        if (!profile.highestRank.isNullOrBlank()) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.10f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.stats_highest_rank)}: ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f),
                                    )
                                    Text(
                                        text = profile.highestRank,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.stats_account_metrics),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QsMetricBlock("Hero Dimiliki", formatCount(profile.heroes), icon = Icons.Rounded.Shield, containerColor = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.weight(1f))
                        QsMetricBlock("Total Skin", formatCount(profile.skinsTotal), icon = Icons.Rounded.Style, containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QsMetricBlock("Pertandingan", formatCount(profile.matches), icon = Icons.Rounded.SportsEsports, containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                        QsMetricBlock("Likes Profil", formatCount(profile.likes), icon = Icons.Rounded.Favorite, containerColor = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QsMetricBlock("Battle Likes", formatCount(profile.battleLikes), icon = Icons.Rounded.ThumbUp, containerColor = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.weight(1f))
                        QsMetricBlock("Pengikut", formatCount(profile.followers), icon = Icons.Rounded.Group, containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QsMetricBlock("Mengikuti", formatCount(profile.following), icon = Icons.Rounded.PersonAdd, containerColor = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.weight(1f))
                        QsMetricBlock("Bintang Tertinggi", formatCount(profile.highestStars), icon = Icons.Rounded.Star, containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Statistik Skin",
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FavSkinPill(Icons.Rounded.Style, "Total Skin", formatCount(profile.skinsTotal), Modifier.weight(1f))
                            FavSkinPill(Icons.Rounded.BarChart, "Kategori", "${seriesList.size}", Modifier.weight(1f))
                            FavSkinPill(Icons.Rounded.Palette, "Painted", "$paintedCount", Modifier.weight(1f))
                        }

                        if (seriesList.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                seriesList.take(12).forEachIndexed { index, (seriesName, count) ->
                                    val ratio = (count.toFloat() / maxSeriesCount).coerceIn(0.05f, 1f)
                                    val pct = ((count * 100f) / totalListedSkins).toInt().coerceIn(0, 100)
                                    val barColor = statBarSolidColor(seriesName, index)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = seriesName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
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
                                text = "Belum ada rincian kategori skin pada snapshot akun ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { onOpenFavoriteInHome(selectedEntry) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(min = 48.dp)
                        .testTag("stats_open_fav_home_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Profil ${profile.nickname} di Home")
                }
            }
        }
    }
}

@Composable
private fun FavSkinPill(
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
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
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
private fun RankPill(
    icon: ImageVector,
    text: String,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelIconBadge(
                icon = icon,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 38.dp,
                iconSize = 18.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
