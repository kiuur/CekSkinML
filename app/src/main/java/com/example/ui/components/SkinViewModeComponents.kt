package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.SkinViewMode
import com.example.data.remote.SkinItem
import com.example.ui.theme.tierColor

/**
 * Material 3 Expressive Connected Button Group for switching between Kartu & List.
 */
@Composable
fun CompactSkinViewToggle(
    selectedMode: SkinViewMode,
    onModeSelected: (SkinViewMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf(
        QsGroupOption(
            value = SkinViewMode.CAROUSEL,
            label = "",
            icon = Icons.Rounded.ViewCarousel,
            testTag = "skin_mode_carousel",
        ),
        QsGroupOption(
            value = SkinViewMode.LIST,
            label = "",
            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
            testTag = "skin_mode_list",
        ),
    )
    QsConnectedButtonGroup(
        options = options,
        selected = selectedMode,
        onSelect = onModeSelected,
        height = 40.dp,
        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier.size(width = 104.dp, height = 40.dp),
    )
}

@Composable
fun SkinListCategorySection(
    seriesName: String,
    skins: List<SkinItem>,
    onSkinClick: (SkinItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = tierColor(seriesName)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Text(
                    text = seriesName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    text = "${skins.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                skins.forEachIndexed { index, skin ->
                    SkinListItemRow(
                        skin = skin,
                        onClick = { onSkinClick(skin) },
                    )
                    if (index < skins.lastIndex) {
                        QsSegmentGap()
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinListItemRow(
    skin: SkinItem,
    onClick: () -> Unit,
) {
    val seriesLabel = skin.series.trim().takeIf { it.isNotEmpty() }

    ListItem(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("list_skin_${skin.hero}_${skin.name}".lowercase().replace(' ', '_')),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                    modifier = Modifier.size(20.dp),
                )
                if (!skin.img.isNullOrBlank()) {
                    AsyncImage(
                        model = skin.img,
                        contentDescription = "${skin.hero} ${skin.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        },
        headlineContent = {
            Text(
                text = skin.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = if (seriesLabel != null) "${skin.hero} • $seriesLabel" else skin.hero,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (skin.painted) {
                    PixelIconBadge(
                        icon = Icons.Rounded.Palette,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        size = 28.dp,
                        iconSize = 14.dp,
                        contentDescription = "Painted",
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}
