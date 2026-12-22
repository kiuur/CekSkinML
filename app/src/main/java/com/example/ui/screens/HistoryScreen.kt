package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StalkHistoryEntity
import com.example.ui.components.AppTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PixelConfirmDialog
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.QsConnectedButtonGroup
import com.example.ui.components.QsGroupOption
import com.example.ui.components.QsMetricBlock
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.pixelGroupItemShape
import com.example.ui.components.regionFlagEmoji
import com.example.ui.theme.MonoLabelStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    items: List<StalkHistoryEntity>,
    favOnly: Boolean,
    totalCount: Int,
    onSetFavOnly: (Boolean) -> Unit,
    onOpenEntry: (StalkHistoryEntity) -> Unit,
    onToggleFavorite: (StalkHistoryEntity) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    onGoToSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showClearDialog by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    if (showClearDialog) {
        PixelConfirmDialog(
            title = stringResource(R.string.history_clear_confirm_title),
            message = stringResource(R.string.history_clear_confirm_msg),
            confirmLabel = stringResource(R.string.btn_delete),
            dismissLabel = stringResource(R.string.btn_cancel),
            icon = Icons.Rounded.DeleteSweep,
            destructive = true,
            confirmTestTag = "confirm_clear_history_button",
            onConfirm = {
                showClearDialog = false
                onClearAll()
            },
            onDismiss = { showClearDialog = false },
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.history_title),
                subtitle = "$totalCount akun tersimpan lokal",
                actions = {
                    if (totalCount > 0) {
                        TextButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.testTag("clear_all_history_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.history_clear_all),
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 1,
                            )
                        }
                    }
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
            QsConnectedButtonGroup(
                options = listOf(
                    QsGroupOption(value = false, label = stringResource(R.string.history_filter_all), testTag = "history_chip_all"),
                    QsGroupOption(value = true, label = stringResource(R.string.history_filter_fav), icon = Icons.Rounded.Favorite, testTag = "history_chip_fav"),
                ),
                selected = favOnly,
                onSelect = onSetFavOnly,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )

            if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                    EmptyStateView(
                        title = if (favOnly) "Belum Ada Akun Favorit" else stringResource(R.string.history_empty_title),
                        subtitle = if (favOnly) {
                            "Kamu belum menambahkan favorit pada akun."
                        } else {
                            stringResource(R.string.history_empty_subtitle)
                        },
                        imageRes = if (favOnly) R.drawable.img_chibi_excited else R.drawable.img_history_empty,
                        isSticker = true,
                        actionLabel = stringResource(R.string.home_action_search),
                        onAction = onGoToSearch,
                    )
                }
            } else {
                val favCount = remember(items) { items.count { it.isFavorite } }
                val skinSum = remember(items) { items.sumOf { it.skinsTotal } }
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(key = "summary") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QsMetricBlock(
                                label = if (favOnly) "Tampil" else "Akun",
                                value = formatCount(items.size),
                                icon = Icons.Rounded.Group,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            QsMetricBlock(
                                label = "Favorit",
                                value = formatCount(favCount),
                                icon = Icons.Rounded.Favorite,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            QsMetricBlock(
                                label = "Skin",
                                value = formatCompactCount(skinSum),
                                icon = Icons.Rounded.Style,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    itemsIndexed(items, key = { _, entry -> entry.accountKey }) { index, entry ->
                        Surface(
                            shape = pixelGroupItemShape(index, items.size, outerCorner = 24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                        ) {
                            HistoryRow(
                                entry = entry,
                                onClick = { onOpenEntry(entry) },
                                onToggleFavorite = { onToggleFavorite(entry) },
                                onDelete = { onDeleteEntry(entry.accountKey) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: StalkHistoryEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
) {
    ListItem(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("history_item_${entry.accountKey}"),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Box {
                PlayerAvatar(
                    url = entry.avatarUrl,
                    contentDescription = entry.nickname,
                    modifier = Modifier.size(48.dp),
                    cornerRadiusDp = 50,
                )
                if (entry.isFavorite) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(10.dp),
                        )
                    }
                }
            }
        },
        headlineContent = {
            Text(
                text = "${regionFlagEmoji(entry.regionCode)} ${entry.nickname}".trim(),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Column {
                Text(
                    text = "${entry.userId} (${entry.zone}) • Lv.${entry.level}",
                    style = MonoLabelStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.rank ?: "Unranked"} • ${formatCount(entry.skinsTotal)} skin • ${formatRelativeTime(entry.lastCheckedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("history_fav_${entry.accountKey}"),
                ) {
                    Icon(
                        imageVector = if (entry.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (entry.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("history_del_${entry.accountKey}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    )
}
