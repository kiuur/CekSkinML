package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.local.AppColorPalette
import com.example.data.local.AppSettings
import com.example.data.local.ThemeMode
import com.example.ui.components.AppTopBar
import com.example.ui.components.PixelConfirmDialog
import com.example.ui.components.PixelIconBadge
import com.example.ui.components.PixelSectionLabel
import com.example.ui.components.QsConnectedButtonGroup
import com.example.ui.components.QsGroupOption
import com.example.ui.components.QsSegmentGap
import com.example.ui.components.QsToggleTile
import com.example.ui.components.expressiveCookieShape
import com.example.ui.theme.MonoLabelStyle
import com.example.ui.theme.paletteSwatchColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    statsSubtitle: String,
    historyCount: Int,
    onOpenStats: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetColorPalette: (AppColorPalette) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetShowPlayerBio: (Boolean) -> Unit,
    onSetShowLatencyBadge: (Boolean) -> Unit,
    onSetSaveHistoryEnabled: (Boolean) -> Unit,
    onSetSkinCardZoomEffect: (Boolean) -> Unit,
    onClearImageCache: () -> Unit,
    onClearAllHistory: () -> Unit,
    onResetSettings: () -> Unit,
    onShowStartupToasts: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    if (showClearHistoryDialog) {
        PixelConfirmDialog(
            title = stringResource(R.string.history_clear_confirm_title),
            message = stringResource(R.string.history_clear_confirm_msg),
            confirmLabel = stringResource(R.string.btn_delete),
            dismissLabel = stringResource(R.string.btn_cancel),
            icon = Icons.Rounded.DeleteSweep,
            destructive = true,
            onConfirm = {
                showClearHistoryDialog = false
                onClearAllHistory()
            },
            onDismiss = { showClearHistoryDialog = false },
        )
    }

    if (showResetDialog) {
        PixelConfirmDialog(
            title = "Reset semua pengaturan?",
            message = "Seluruh preferensi tampilan dan pencarian akan dikembalikan ke bawaan awal.",
            confirmLabel = "Reset",
            dismissLabel = stringResource(R.string.btn_cancel),
            icon = Icons.Rounded.RestartAlt,
            destructive = false,
            onConfirm = {
                showResetDialog = false
                onResetSettings()
            },
            onDismiss = { showResetDialog = false },
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_title),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Section: Tampilan
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelSectionLabel(stringResource(R.string.settings_section_theme))
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            // Mode Tema with authentic MD3 SingleChoiceSegmentedButtonRow
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    PixelIconBadge(
                                        icon = Icons.Rounded.DarkMode,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_theme_mode),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }

                                val modeOptions = listOf(
                                    QsGroupOption(ThemeMode.SYSTEM, stringResource(R.string.settings_mode_system), testTag = "theme_mode_system"),
                                    QsGroupOption(ThemeMode.DARK, stringResource(R.string.settings_mode_dark), testTag = "theme_mode_dark"),
                                    QsGroupOption(ThemeMode.LIGHT, stringResource(R.string.settings_mode_light), testTag = "theme_mode_light"),
                                )
                                QsConnectedButtonGroup(
                                    options = modeOptions,
                                    selected = settings.themeMode,
                                    onSelect = onSetThemeMode,
                                )
                            }

                            QsSegmentGap()

                            // Palet Warna with MD3 FilterChips
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    PixelIconBadge(
                                        icon = Icons.Rounded.Palette,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = "Palet Warna",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AppColorPalette.entries.forEach { palette ->
                                        val isSelected = !settings.dynamicColor && settings.colorPalette == palette
                                        val accent = paletteSwatchColor(palette)
                                        ColorPaletteChip(
                                            palette = palette,
                                            accentColor = accent,
                                            selected = isSelected,
                                            onClick = { onSetColorPalette(palette) },
                                        )
                                    }
                                }
                            }

                            if (supportsDynamicColor) {
                                QsSegmentGap()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                ) {
                                    QsToggleTile(
                                        title = stringResource(R.string.settings_dynamic_color_desc),
                                        value = stringResource(R.string.settings_dynamic_color),
                                        checked = settings.dynamicColor,
                                        icon = Icons.Rounded.AutoAwesome,
                                        activeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        activeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                        onCheckedChange = onSetDynamicColor,
                                        testTag = "switch_dynamic_color",
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section: Android 16 QS-Style Quick Settings Toggle Tiles (like "07:30 AM / 12:30 PM")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PixelSectionLabel("Preferensi")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QsToggleTile(
                            title = "Bio di hasil cari",
                            value = "Bio Pemain",
                            checked = settings.showPlayerBio,
                            icon = Icons.AutoMirrored.Rounded.Notes,
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            onCheckedChange = onSetShowPlayerBio,
                            testTag = "switch_show_bio",
                            modifier = Modifier.weight(1f),
                        )
                        QsToggleTile(
                            title = "Cache & waktu",
                            value = "Latensi",
                            checked = settings.showLatencyBadge,
                            icon = Icons.Rounded.Speed,
                            activeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            onCheckedChange = onSetShowLatencyBadge,
                            testTag = "switch_show_latency",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QsToggleTile(
                            title = "Simpan otomatis",
                            value = "Riwayat",
                            checked = settings.saveHistoryEnabled,
                            icon = Icons.Rounded.HistoryToggleOff,
                            activeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            onCheckedChange = onSetSaveHistoryEnabled,
                            testTag = "switch_save_history",
                            modifier = Modifier.weight(1f),
                        )
                        QsToggleTile(
                            title = "Efek zoom kartu",
                            value = "Zoom Skin",
                            checked = settings.skinCardZoomEffect,
                            icon = Icons.Rounded.AutoAwesome,
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            onCheckedChange = onSetSkinCardZoomEffect,
                            testTag = "switch_skin_zoom",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Section: Analisis
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelSectionLabel(stringResource(R.string.settings_section_archive))
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SettingsActionListItem(
                            icon = Icons.Rounded.BarChart,
                            title = stringResource(R.string.settings_item_stats),
                            subtitle = statsSubtitle,
                            iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = onOpenStats,
                            testTag = "settings_open_stats",
                        )
                    }
                }
            }

            // Section: Penyimpanan & Reset
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelSectionLabel("Penyimpanan & Reset")
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            SettingsActionListItem(
                                icon = Icons.Rounded.CleaningServices,
                                title = "Bersihkan Cache Gambar",
                                subtitle = "Hapus cache sementara foto & skin",
                                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                onClick = onClearImageCache,
                                testTag = "settings_clear_cache",
                            )
                            QsSegmentGap()
                            SettingsActionListItem(
                                icon = Icons.Rounded.DeleteSweep,
                                title = "Hapus Semua Riwayat",
                                subtitle = "$historyCount akun tersimpan secara lokal",
                                iconContainerColor = MaterialTheme.colorScheme.errorContainer,
                                iconTint = MaterialTheme.colorScheme.onErrorContainer,
                                onClick = { showClearHistoryDialog = true },
                                destructive = true,
                                enabled = historyCount > 0,
                                testTag = "settings_clear_history",
                            )
                            QsSegmentGap()
                            SettingsActionListItem(
                                icon = Icons.Rounded.Info,
                                title = "Tampilkan Info Awal",
                                subtitle = "Lihat kembali kontak owner & tips singkat",
                                iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                                onClick = onShowStartupToasts,
                                testTag = "settings_show_startup_toasts",
                            )
                            QsSegmentGap()
                            SettingsActionListItem(
                                icon = Icons.Rounded.RestartAlt,
                                title = "Reset Pengaturan",
                                subtitle = "Kembalikan seluruh preferensi ke bawaan",
                                iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                                onClick = { showResetDialog = true },
                                testTag = "settings_reset_all",
                            )
                        }
                    }
                }
            }

            // Donate Card
            item {
                MinimalDonateRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_donate_card"),
                )
            }

            // Credits Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PixelSectionLabel("Credits")
                        Text(
                            text = "Geser",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 4.dp),
                        )
                    }
                    MinimalCreditsGroup(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_credits_card"),
                    )
                }
            }

            // Section: Tentang & Versi
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("settings_about_section"),
                ) {
                    PixelSectionLabel("Tentang & Versi")
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                leadingContent = {
                                    PixelIconBadge(
                                        icon = Icons.Rounded.Info,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                },
                                headlineContent = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_about),
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Surface(
                                            shape = MaterialTheme.shapes.small,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                        ) {
                                            Text(
                                                text = "v${BuildConfig.VERSION_NAME}",
                                                style = MonoLabelStyle,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                },
                                supportingContent = {
                                    Text(stringResource(R.string.settings_about_desc))
                                },
                            )
                            QsSegmentGap()
                            SettingsInfoRow("Versi", BuildConfig.VERSION_NAME, "settings_version_name")
                            QsSegmentGap()
                            SettingsInfoRow("Build", BuildConfig.VERSION_CODE.toString(), "settings_version_code")
                            QsSegmentGap()
                            SettingsInfoRow("Package", BuildConfig.APPLICATION_ID, "settings_package_id")
                        }
                    }
                }
            }
        }
    }
}

private data class CreditEntry(
    val name: String,
    val subtitle: String,
    val avatarUrl: String? = null,
    val avatarRes: Int? = null,
    val link: String?,
    val testTag: String,
)

private fun creditEntries(): List<CreditEntry> = listOf(
    CreditEntry("kyuurzy", "Developer", avatarUrl = "https://github.com/kiuur.png", link = "https://github.com/kiuur", testTag = "credit_kyuurzy"),
    CreditEntry("S", "my gurl gwej", avatarRes = R.drawable.img_credit_szee, link = null, testTag = "credit_szee"),
    CreditEntry("sanzy", "Contributor", avatarUrl = "https://github.com/sanzydev.png", link = "https://github.com/sanzydev", testTag = "credit_sanzy"),
    CreditEntry("Daff404", "Contributor", avatarUrl = "https://github.com/Daff404.png", link = "https://github.com/Daff404", testTag = "credit_daff404"),
    CreditEntry("CaliphCloud", "Cloud", avatarUrl = "https://github.com/cabrata.png", link = "https://caliphcloud.web.id/", testTag = "credit_caliphcloud"),
    CreditEntry("weirdsync", "Pemburu Burassa", avatarUrl = "https://github.com/weirdsync.png", link = "https://github.com/weirdsync", testTag = "credit_weirdsync"),
)

@Composable
private fun MinimalCreditsGroup(
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val rows = creditEntries()
    val listState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val activeIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastIdx = (rows.size - 1).coerceAtLeast(0)
            when {
                rows.isEmpty() -> 0
                !listState.canScrollForward && info.totalItemsCount > 0 -> lastIdx
                !listState.canScrollBackward -> 0
                else -> {
                    val visible = info.visibleItemsInfo
                    if (visible.isEmpty()) 0
                    else {
                        val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
                        visible.minByOrNull { item ->
                            kotlin.math.abs((item.offset + item.size / 2) - center)
                        }?.index ?: listState.firstVisibleItemIndex
                    }
                }
            }.coerceIn(0, lastIdx)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LazyRow(
            state = listState,
            flingBehavior = snapBehavior,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(rows, key = { _, entry -> entry.testTag }) { index, entry ->
                val accentIndex = index % 3
                val cardBg = when (accentIndex) {
                    0 -> MaterialTheme.colorScheme.primaryContainer
                    1 -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.tertiaryContainer
                }
                val titleColor = when (accentIndex) {
                    0 -> MaterialTheme.colorScheme.onPrimaryContainer
                    1 -> MaterialTheme.colorScheme.onSecondaryContainer
                    else -> MaterialTheme.colorScheme.onTertiaryContainer
                }

                CreditCarouselCard(
                    name = entry.name,
                    subtitle = entry.subtitle,
                    avatarUrl = entry.avatarUrl,
                    avatarRes = entry.avatarRes,
                    containerColor = cardBg,
                    badgeContainerColor = titleColor,
                    badgeContentColor = cardBg,
                    titleColor = titleColor,
                    onClick = entry.link?.let<String, () -> Unit> { link ->
                        { runCatching { uriHandler.openUri(link) } }
                    },
                    testTag = entry.testTag,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            rows.forEachIndexed { index, _ ->
                val isActive = index == activeIndex
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(if (isActive) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                        ),
                )
            }
        }
    }
}

@Composable
private fun CreditCarouselCard(
    name: String,
    subtitle: String,
    avatarUrl: String?,
    avatarRes: Int?,
    containerColor: Color,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    titleColor: Color,
    onClick: (() -> Unit)?,
    testTag: String,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier
            .width(176.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                CreditCircleAvatar(
                    avatarUrl = avatarUrl,
                    avatarRes = avatarRes,
                    contentDescription = name,
                    sizeDp = 50,
                )
                Icon(
                    imageVector = if (onClick != null) Icons.AutoMirrored.Rounded.OpenInNew else Icons.Rounded.Favorite,
                    contentDescription = if (onClick != null) "Buka $name" else null,
                    tint = titleColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = badgeContainerColor,
                ) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeContentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalDonateRow(
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val donateUrl = "https://trakteer.id/kyuurzy/support"

    Card(
        onClick = { runCatching { uriHandler.openUri(donateUrl) } },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
        modifier = modifier,
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = {
                PixelIconBadge(
                    icon = Icons.Rounded.VolunteerActivism,
                    containerColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    contentDescription = "Donate",
                )
            },
            headlineContent = {
                Text(
                    text = "Donate",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            },
            supportingContent = {
                Text(
                    text = "trakteer.id/kyuurzy/support",
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailingContent = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Buka halaman Trakteer",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            },
        )
    }
}

@Composable
private fun SettingsActionListItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    ListItem(
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            PixelIconBadge(
                icon = icon,
                containerColor = if (enabled) iconContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (enabled) iconTint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            )
        },
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    destructive -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                },
            )
        },
        supportingContent = {
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.35f),
            )
        },
    )
}

@Composable
private fun ColorPaletteChip(
    palette: AppColorPalette,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val swatchShape = if (selected) expressiveCookieShape(lobes = 8, amplitude = 0.11f) else CircleShape
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("palette_${palette.name.lowercase()}"),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(swatchShape)
                .background(if (selected) accentColor else accentColor.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
            }
        }
        Text(
            text = palette.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun CreditCircleAvatar(
    avatarUrl: String?,
    avatarRes: Int?,
    contentDescription: String,
    sizeDp: Int,
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size((sizeDp / 2).dp),
        )
        if (avatarRes != null) {
            Image(
                painter = painterResource(id = avatarRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(
    label: String,
    value: String,
    testTag: String,
) {
    ListItem(
        modifier = Modifier.testTag(testTag),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = value,
                    style = MonoLabelStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        },
    )
}
