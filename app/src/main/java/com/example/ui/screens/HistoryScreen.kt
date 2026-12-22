package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StalkHistoryEntity
import com.example.ui.components.EdgeScrimPosition
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ExpressiveEdgeScrim
import com.example.ui.components.PixelBentoStatTile
import com.example.ui.components.PixelConfirmDialog
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.pixelGroupItemShape
import com.example.ui.components.regionFlagEmoji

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 18.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$totalCount akun tersimpan secara lokal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (totalCount > 0) {
                FilledTonalButton(
                    onClick = { showClearDialog = true },
                    shape = CircleShape,
                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    modifier = Modifier.testTag("clear_all_history_button"),
                ) {
                    Text(text = stringResource(R.string.history_clear_all), maxLines = 1)
                }
            }
        }

        if (totalCount > 0) {
            val favCount = remember(items, favOnly) { items.count { it.isFavorite } }
            val skinSum = remember(items) { items.sumOf { it.skinsTotal } }
            Spacer(modifier = Modifier.height(16.dp))
            // GoPix Bento stat row (zero dividers)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelBentoStatTile(
                    label = if (favOnly) "Tampil" else "Akun",
                    value = formatCount(items.size),
                    icon = Icons.Rounded.Group,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                    badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                PixelBentoStatTile(
                    label = "Favorit",
                    value = formatCount(favCount),
                    icon = Icons.Rounded.Favorite,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                    badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                PixelBentoStatTile(
                    label = "Skin",
                    value = formatCompactCount(skinSum),
                    icon = Icons.Rounded.Style,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                    badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = !favOnly,
                onClick = { onSetFavOnly(false) },
                label = { Text(stringResource(R.string.history_filter_all)) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                border = null,
                modifier = Modifier.testTag("history_chip_all"),
            )
            FilterChip(
                selected = favOnly,
                onClick = { onSetFavOnly(true) },
                label = { Text(stringResource(R.string.history_filter_fav)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                border = null,
                modifier = Modifier.testTag("history_chip_fav"),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 180.dp),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(items, key = { _, e -> e.accountKey }) { index, entry ->
                        HistoryRow(
                            entry = entry,
                            shape = pixelGroupItemShape(index, items.size),
                            onClick = { onOpenEntry(entry) },
                            onToggleFavorite = { onToggleFavorite(entry) },
                            onDelete = { onDeleteEntry(entry.accountKey) },
                        )
                    }
                }

                ExpressiveEdgeScrim(
                    position = EdgeScrimPosition.TOP,
                    height = 24.dp,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: StalkHistoryEntity,
    shape: Shape,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("history_item_${entry.accountKey}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                PlayerAvatar(
                    url = entry.avatarUrl,
                    contentDescription = entry.nickname,
                    modifier = Modifier.size(52.dp),
                    cornerRadiusDp = 50,
                )
                if (entry.isFavorite) {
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
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${regionFlagEmoji(entry.regionCode)} ${entry.nickname}".trim(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.userId} (${entry.zone}) • Lv.${entry.level}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.rank ?: "Unranked"} • ${formatCount(entry.skinsTotal)} skin • ${formatRelativeTime(entry.lastCheckedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("history_fav_${entry.accountKey}"),
            ) {
                Icon(
                    imageVector = if (entry.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = if (entry.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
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
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
