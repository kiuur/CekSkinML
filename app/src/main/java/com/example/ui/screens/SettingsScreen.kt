package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.PixelBentoStatTile
import com.example.ui.components.PixelConfirmDialog
import com.example.ui.components.PixelIconBadge
import com.example.ui.components.PixelSectionLabel
import com.example.ui.components.PixelSwitch
import com.example.ui.components.pixelGroupItemShape
import com.example.ui.theme.paletteSwatchColor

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

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = statusTop + 20.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 6.dp)) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Tampilan, pencarian, dan info kk6ay",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // GoPix Bento Overview Strip (3 separate rounded tonal tiles, zero dividers)
        item {
            val themeLabel = when (settings.themeMode) {
                ThemeMode.SYSTEM -> "Sistem"
                ThemeMode.DARK -> "Gelap"
                ThemeMode.LIGHT -> "Terang"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelBentoStatTile(
                    label = "Tema",
                    value = themeLabel,
                    icon = Icons.Rounded.DarkMode,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                    badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                PixelBentoStatTile(
                    label = "Palet",
                    value = if (settings.dynamicColor) "Auto" else settings.colorPalette.label,
                    icon = Icons.Rounded.Palette,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                    badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                PixelBentoStatTile(
                    label = "Riwayat",
                    value = "$historyCount",
                    icon = Icons.Rounded.History,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    badgeContainerColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                    badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Section: Credits (Swipeable GoPix Carousel)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PixelSectionLabel("Credits")
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.padding(end = 6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Geser",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
                MinimalCreditsGroup(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_credits_card"),
                )
            }
        }

        // Section: Donate (GoPix expressive accent row)
        item {
            MinimalDonateRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_donate_card"),
            )
        }

        // Section: Analisis
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelSectionLabel(stringResource(R.string.settings_section_archive))
                SettingsActionRow(
                    icon = Icons.Rounded.BarChart,
                    title = stringResource(R.string.settings_item_stats),
                    subtitle = statsSubtitle,
                    shape = pixelGroupItemShape(0, 1),
                    iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onOpenStats,
                    testTag = "settings_open_stats",
                )
            }
        }

        // Section: Tampilan (Connected stack with expressive tiles)
        item {
            val appearanceItemsCount = if (supportsDynamicColor) 3 else 2
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelSectionLabel(stringResource(R.string.settings_section_theme))
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    // Tile 1: Mode Tema
                    Surface(
                        shape = pixelGroupItemShape(0, appearanceItemsCount),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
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
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            val modes = listOf(
                                ThemeMode.SYSTEM to R.string.settings_mode_system,
                                ThemeMode.DARK to R.string.settings_mode_dark,
                                ThemeMode.LIGHT to R.string.settings_mode_light,
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                modes.forEachIndexed { index, (mode, labelRes) ->
                                    SegmentedButton(
                                        selected = settings.themeMode == mode,
                                        onClick = { onSetThemeMode(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            activeBorderColor = Color.Transparent,
                                            inactiveBorderColor = Color.Transparent,
                                        ),
                                        modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                                    ) {
                                        Text(text = stringResource(labelRes), maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // Tile 2: Palet Warna
                    Surface(
                        shape = pixelGroupItemShape(1, appearanceItemsCount),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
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
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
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
                    }

                    // Tile 3: Dynamic Color (Android 12+)
                    if (supportsDynamicColor) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = stringResource(R.string.settings_dynamic_color),
                            subtitle = stringResource(R.string.settings_dynamic_color_desc),
                            checked = settings.dynamicColor,
                            shape = pixelGroupItemShape(2, appearanceItemsCount),
                            iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                            onCheckedChange = onSetDynamicColor,
                            testTag = "switch_dynamic_color",
                        )
                    }
                }
            }
        }

        // Section: Pencarian & Data (Connected stack)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelSectionLabel("Pencarian & Tampilan Data")
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Notes,
                        title = "Tampilkan Bio Pemain",
                        subtitle = "Munculkan bio di hasil pencarian dan profil",
                        checked = settings.showPlayerBio,
                        shape = pixelGroupItemShape(0, 3),
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onCheckedChange = onSetShowPlayerBio,
                        testTag = "switch_show_bio",
                    )
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Speed,
                        title = "Status Cache & Waktu",
                        subtitle = "Lencana Cached/Live dan durasi muat",
                        checked = settings.showLatencyBadge,
                        shape = pixelGroupItemShape(1, 3),
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onCheckedChange = onSetShowLatencyBadge,
                        testTag = "switch_show_latency",
                    )
                    SettingsSwitchRow(
                        icon = Icons.Rounded.HistoryToggleOff,
                        title = "Simpan Riwayat Otomatis",
                        subtitle = "Simpan akun yang diperiksa secara lokal",
                        checked = settings.saveHistoryEnabled,
                        shape = pixelGroupItemShape(2, 3),
                        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        onCheckedChange = onSetSaveHistoryEnabled,
                        testTag = "switch_save_history",
                    )
                }
            }
        }

        // Section: Penyimpanan & Reset (Connected stack)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelSectionLabel("Penyimpanan & Reset")
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = "Bersihkan Cache Gambar",
                        subtitle = "Hapus cache sementara foto & skin",
                        shape = pixelGroupItemShape(0, 4),
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onClearImageCache,
                        testTag = "settings_clear_cache",
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = "Hapus Semua Riwayat",
                        subtitle = "$historyCount akun tersimpan secara lokal",
                        shape = pixelGroupItemShape(1, 4),
                        iconContainerColor = MaterialTheme.colorScheme.errorContainer,
                        iconTint = MaterialTheme.colorScheme.onErrorContainer,
                        onClick = { showClearHistoryDialog = true },
                        destructive = true,
                        enabled = historyCount > 0,
                        testTag = "settings_clear_history",
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = "Tampilkan Info Awal",
                        subtitle = "Lihat kembali kontak owner & tips singkat",
                        shape = pixelGroupItemShape(2, 4),
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onShowStartupToasts,
                        testTag = "settings_show_startup_toasts",
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = "Reset Pengaturan",
                        subtitle = "Kembalikan seluruh preferensi ke bawaan",
                        shape = pixelGroupItemShape(3, 4),
                        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = { showResetDialog = true },
                        testTag = "settings_reset_all",
                    )
                }
            }
        }

        // Section: Tentang & Versi (Connected stack)
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("settings_about_section"),
            ) {
                PixelSectionLabel("Tentang & Versi")
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    Surface(
                        shape = pixelGroupItemShape(0, 4),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            PixelIconBadge(
                                icon = Icons.Rounded.Info,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_about),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.settings_about_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    SettingsInfoRow(
                        label = "Versi",
                        value = BuildConfig.VERSION_NAME,
                        shape = pixelGroupItemShape(1, 4),
                        testTag = "settings_version_name",
                    )
                    SettingsInfoRow(
                        label = "Build",
                        value = BuildConfig.VERSION_CODE.toString(),
                        shape = pixelGroupItemShape(2, 4),
                        testTag = "settings_version_code",
                    )
                    SettingsInfoRow(
                        label = "Package",
                        value = BuildConfig.APPLICATION_ID,
                        shape = pixelGroupItemShape(3, 4),
                        testTag = "settings_package_id",
                    )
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
    CreditEntry("Szee", "my my my", avatarRes = R.drawable.img_credit_szee, link = null, testTag = "credit_szee"),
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
            contentPadding = PaddingValues(start = 2.dp, end = 6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(rows, key = { _, entry -> entry.testTag }) { index, entry ->
                val accentIndex = index % 3
                val cardBg = when (accentIndex) {
                    0 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    1 -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                    else -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.68f)
                }
                val badgeBg = when (accentIndex) {
                    0 -> MaterialTheme.colorScheme.primary
                    1 -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.tertiary
                }
                val badgeFg = when (accentIndex) {
                    0 -> MaterialTheme.colorScheme.onPrimary
                    1 -> MaterialTheme.colorScheme.onSecondary
                    else -> MaterialTheme.colorScheme.onTertiary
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
                    badgeContainerColor = badgeBg,
                    badgeContentColor = badgeFg,
                    titleColor = titleColor,
                    onClick = entry.link?.let<String, () -> Unit> { link ->
                        { runCatching { uriHandler.openUri(link) } }
                    },
                    testTag = entry.testTag,
                )
            }
        }

        // Expressive dot/capsule indicator matching current scroll position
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
                        .width(if (isActive) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                            },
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
    val shape = RoundedCornerShape(28.dp)
    Surface(
        shape = shape,
        color = containerColor,
        modifier = Modifier
            .width(188.dp)
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(badgeContainerColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CreditCircleAvatar(
                        avatarUrl = avatarUrl,
                        avatarRes = avatarRes,
                        contentDescription = name,
                        sizeDp = 54,
                    )
                }

                if (onClick != null) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(titleColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = "Buka $name",
                            tint = titleColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(titleColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = titleColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = CircleShape,
                    color = badgeContainerColor,
                ) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeContentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable { runCatching { uriHandler.openUri(donateUrl) } },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PixelIconBadge(
                icon = Icons.Rounded.VolunteerActivism,
                containerColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                size = 44.dp,
                iconSize = 22.dp,
                contentDescription = "Donate",
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "Donate",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = "trakteer.id/kyuurzy/support",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = "Buka halaman Trakteer",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: Shape,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PixelIconBadge(
                icon = icon,
                containerColor = if (enabled) iconContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (enabled) iconTint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = when {
                        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        destructive -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.5f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.9f else 0.35f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ColorPaletteChip(
    palette: AppColorPalette,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    val bgColor = if (selected) {
        accentColor.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val borderColor = if (selected) accentColor else Color.Transparent

    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag("palette_${palette.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color(0xFF141821),
                    startAngle = 90f,
                    sweepAngle = 180f,
                    useCenter = true,
                )
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        Text(
            text = palette.label,
            style = MaterialTheme.typography.labelLarge.copy(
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
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    shape: Shape,
    iconContainerColor: Color,
    iconTint: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PixelIconBadge(
                icon = icon,
                containerColor = if (checked) iconContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (checked) iconTint else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PixelSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(
    label: String,
    value: String,
    shape: Shape,
    testTag: String,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }
    }
}
