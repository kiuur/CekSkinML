package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.framedCardSurface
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
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text(stringResource(R.string.history_clear_confirm_title)) },
            text = { Text(stringResource(R.string.history_clear_confirm_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryDialog = false
                        onClearAllHistory()
                    },
                ) {
                    Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset semua pengaturan?") },
            text = { Text("Seluruh preferensi tampilan dan pencarian akan dikembalikan ke bawaan awal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetSettings()
                    },
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = statusTop + 20.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Tampilan, pencarian, dan info kk6ay",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Section: Credits (minimalist hairline-grouped list with square avatars)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsGroupLabel("Credits")
                MinimalCreditsGroup(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_credits_card"),
                )
            }
        }

        // Section: Donate (clean minimal single row)
        item {
            MinimalDonateRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_donate_card"),
            )
        }

        // Unified quick overview strip
        item {
            val themeLabel = when (settings.themeMode) {
                ThemeMode.SYSTEM -> "Sistem"
                ThemeMode.DARK -> "Hitam"
                ThemeMode.LIGHT -> "Terang"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .framedCardSurface(cornerRadius = 18.dp)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingsOverviewCell(
                    label = "Tema",
                    value = themeLabel,
                    modifier = Modifier.weight(1f),
                )
                VerticalDivider(
                    modifier = Modifier.height(26.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                SettingsOverviewCell(
                    label = "Palet",
                    value = if (settings.dynamicColor) "Dinamis" else settings.colorPalette.label,
                    modifier = Modifier.weight(1f),
                )
                VerticalDivider(
                    modifier = Modifier.height(26.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                SettingsOverviewCell(
                    label = "Riwayat",
                    value = "$historyCount",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Section: Analisis
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsGroupLabel(stringResource(R.string.settings_section_archive))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .framedCardSurface(cornerRadius = 20.dp),
                ) {
                    SettingsActionRow(
                        icon = Icons.Rounded.BarChart,
                        title = stringResource(R.string.settings_item_stats),
                        subtitle = statsSubtitle,
                        onClick = onOpenStats,
                        testTag = "settings_open_stats",
                    )
                }
            }
        }

        // Section: Tampilan
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsGroupLabel(stringResource(R.string.settings_section_theme))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .framedCardSurface(cornerRadius = 20.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.settings_theme_mode),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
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
                                    modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                                ) {
                                    Text(text = stringResource(labelRes), maxLines = 1)
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Palet Warna",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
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

                    if (supportsDynamicColor) {
                        HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        SettingsSwitchRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = stringResource(R.string.settings_dynamic_color),
                            subtitle = stringResource(R.string.settings_dynamic_color_desc),
                            checked = settings.dynamicColor,
                            onCheckedChange = onSetDynamicColor,
                            testTag = "switch_dynamic_color",
                        )
                    }
                }
            }
        }

        // Section: Pencarian & Data
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsGroupLabel("Pencarian & Tampilan Data")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .framedCardSurface(cornerRadius = 20.dp),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Notes,
                            title = "Tampilkan Bio Pemain",
                            subtitle = "Munculkan bio di hasil pencarian dan profil",
                            checked = settings.showPlayerBio,
                            onCheckedChange = onSetShowPlayerBio,
                            testTag = "switch_show_bio",
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Speed,
                            title = "Status Cache & Waktu",
                            subtitle = "Lencana Cached/Live dan durasi muat",
                            checked = settings.showLatencyBadge,
                            onCheckedChange = onSetShowLatencyBadge,
                            testTag = "switch_show_latency",
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.HistoryToggleOff,
                            title = "Simpan Riwayat Otomatis",
                            subtitle = "Simpan akun yang diperiksa secara lokal",
                            checked = settings.saveHistoryEnabled,
                            onCheckedChange = onSetSaveHistoryEnabled,
                            testTag = "switch_save_history",
                        )
                    }
                }
            }
        }

        // Section: Penyimpanan & Reset
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsGroupLabel("Penyimpanan & Reset")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .framedCardSurface(cornerRadius = 20.dp),
                ) {
                    SettingsActionRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = "Bersihkan Cache Gambar",
                        subtitle = "Hapus cache sementara foto & skin",
                        onClick = onClearImageCache,
                        testTag = "settings_clear_cache",
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = "Hapus Semua Riwayat",
                        subtitle = "$historyCount akun tersimpan secara lokal",
                        onClick = { showClearHistoryDialog = true },
                        destructive = true,
                        enabled = historyCount > 0,
                        testTag = "settings_clear_history",
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = "Tampilkan Info Awal",
                        subtitle = "Lihat kembali kontak owner & tips singkat",
                        onClick = onShowStartupToasts,
                        testTag = "settings_show_startup_toasts",
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = "Reset Pengaturan",
                        subtitle = "Kembalikan seluruh preferensi ke bawaan",
                        onClick = { showResetDialog = true },
                        testTag = "settings_reset_all",
                    )
                }
            }
        }

        // Section: Tentang & Versi
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsGroupLabel("Tentang & Versi")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .framedCardSurface(cornerRadius = 20.dp)
                        .testTag("settings_about_section"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_about),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary,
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

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )

                    SettingsInfoRow(
                        label = "Versi",
                        value = BuildConfig.VERSION_NAME,
                        testTag = "settings_version_name",
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    SettingsInfoRow(
                        label = "Build",
                        value = BuildConfig.VERSION_CODE.toString(),
                        testTag = "settings_version_code",
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    SettingsInfoRow(
                        label = "Package",
                        value = BuildConfig.APPLICATION_ID,
                        testTag = "settings_package_id",
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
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
    CreditEntry("CaliphCloud", "Cloud", avatarUrl = "https://github.com/cabrata.png", link = "https://caliphcloud.web.id/", testTag = "credit_caliphcloud"),
    CreditEntry("weirdsync", "Pemburu Burassa", avatarUrl = "https://github.com/weirdsync.png", link = "https://github.com/weirdsync", testTag = "credit_weirdsync"),
)

@Composable
private fun MinimalCreditsGroup(
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val rows = creditEntries()

    Column(
        modifier = modifier.framedCardSurface(cornerRadius = 20.dp),
    ) {
        rows.forEachIndexed { index, entry ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
            MinimalCreditRow(
                name = entry.name,
                subtitle = entry.subtitle,
                avatarUrl = entry.avatarUrl,
                avatarRes = entry.avatarRes,
                onClick = entry.link?.let<String, () -> Unit> { link ->
                    { runCatching { uriHandler.openUri(link) } }
                },
                testTag = entry.testTag,
            )
        }
    }
}

@Composable
private fun MinimalCreditRow(
    name: String,
    subtitle: String,
    avatarUrl: String?,
    avatarRes: Int?,
    onClick: (() -> Unit)?,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SquareCreditAvatar(
            avatarUrl = avatarUrl,
            avatarRes = avatarRes,
            contentDescription = name,
            sizeDp = 44,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = "Buka $name",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun MinimalDonateRow(
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val donateUrl = "https://trakteer.id/kyuurzy/support"

    Row(
        modifier = modifier
            .framedCardSurface(cornerRadius = 20.dp)
            .clickable { runCatching { uriHandler.openUri(donateUrl) } }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.VolunteerActivism,
                contentDescription = "Donate",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "Donate",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = "trakteer.id/kyuurzy/support",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.OpenInNew,
            contentDescription = "Buka halaman Trakteer",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (destructive && enabled) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (destructive && enabled) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.9f else 0.4f),
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.55f else 0.28f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun ColorPaletteChip(
    palette: AppColorPalette,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val bgColor = if (selected) {
        accentColor.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = if (selected) {
        accentColor.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag("palette_${palette.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color(0xFF0A0A0E),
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
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun SquareCreditAvatar(
    avatarUrl: String?,
    avatarRes: Int?,
    contentDescription: String,
    sizeDp: Int,
) {
    val avatarShape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(avatarShape)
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
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingsOverviewCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun SettingsInfoRow(
    label: String,
    value: String,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
