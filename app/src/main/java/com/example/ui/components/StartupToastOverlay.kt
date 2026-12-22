package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.TierDeluxeColor

private data class StartupToastItem(
    val id: String,
    val title: String,
    val body: String,
    val icon: ImageVector,
    val accent: Color,
    val primaryLabel: String? = null,
    val primaryUrl: String? = null,
    val copyValue: String? = null,
)

@Composable
fun StartupToastOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    onSnoozeFiveDays: () -> Unit,
    onShowFeedback: (String) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val primary = MaterialTheme.colorScheme.primary
    var hideForFiveDays by remember(visible) { mutableStateOf(false) }

    val items = remember(primary) {
        listOf(
            StartupToastItem(
                id = "owner_telegram",
                title = "Kontak Owner",
                body = "Ada saran atau kendala? Hubungi @yth_kurth lewat Telegram.",
                icon = Icons.AutoMirrored.Rounded.Send,
                accent = primary,
                primaryLabel = "Telegram",
                primaryUrl = "https://t.me/yth_kurth",
                copyValue = "@yth_kurth",
            ),
            StartupToastItem(
                id = "deluxe_support",
                title = "Tier Deluxe Aktif",
                body = "Galeri skin dan statistik sekarang ikut menampilkan tier Deluxe.",
                icon = Icons.Rounded.AutoAwesome,
                accent = TierDeluxeColor,
            ),
            StartupToastItem(
                id = "search_tips",
                title = "Riwayat Pencarian",
                body = "Kata kunci pencarian tersimpan langsung di tab Cari agar cepat diulang.",
                icon = Icons.Rounded.Search,
                accent = primary,
            ),
            StartupToastItem(
                id = "support_app",
                title = "Dukung kk6ay",
                body = "Ganti palet warna di Pengaturan atau dukung lewat Trakteer.",
                icon = Icons.Rounded.Favorite,
                accent = Color(0xFFED5564),
                primaryLabel = "Trakteer",
                primaryUrl = "https://trakteer.id/kyuurzy/support",
            ),
        )
    }

    val confirmClose: () -> Unit = {
        if (hideForFiveDays) {
            onSnoozeFiveDays()
            onShowFeedback("Info disembunyikan selama 5 hari")
        } else {
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(160)),
    ) {
        val pagerState = rememberPagerState(pageCount = { items.size })

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.44f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = confirmClose,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(initialScale = 0.90f, animationSpec = ExpressiveMotion.spatialSpring()) + fadeIn(tween(180)),
                exit = scaleOut(targetScale = 0.94f, animationSpec = tween(150)) + fadeOut(tween(140)),
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 336.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag("startup_toast_dialog"),
                ) {
                    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    val textPrimary = MaterialTheme.colorScheme.onSurface
                    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        // Clean M3 Expressive header with pill progress indicator
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Info ${pagerState.currentPage + 1}/${items.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = textSecondary,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    repeat(items.size) { index ->
                                        val selected = pagerState.currentPage == index
                                        val width by animateDpAsState(
                                            targetValue = if (selected) 16.dp else 5.dp,
                                            animationSpec = ExpressiveMotion.spatialSpring(),
                                            label = "toast_dot_w",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(5.dp)
                                                .width(width)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) primary
                                                    else MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                        )
                                    }
                                }
                            }
                            FilledTonalIconButton(
                                onClick = confirmClose,
                                modifier = Modifier.testTag("startup_toast_close"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp),
                        ) { index ->
                            val item = items[index]
                            val hasActionButtons = item.primaryUrl != null && item.primaryLabel != null
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp, vertical = 4.dp),
                                verticalArrangement = if (hasActionButtons) Arrangement.SpaceBetween else Arrangement.Center,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(item.accent.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = item.accent,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Text(
                                        text = item.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (hasActionButtons) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = primary,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(CircleShape)
                                                .clickable { runCatching { uriHandler.openUri(item.primaryUrl!!) } }
                                                .testTag("toast_action_${item.id}"),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = item.primaryLabel!!,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                        if (item.copyValue != null) {
                                            FilledTonalIconButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(item.copyValue))
                                                    onShowFeedback("${item.copyValue} disalin")
                                                },
                                                modifier = Modifier.testTag("toast_copy_${item.id}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = "Salin",
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable { hideForFiveDays = !hideForFiveDays }
                                    .testTag("toast_snooze_5d_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = hideForFiveDays,
                                    onCheckedChange = { hideForFiveDays = it },
                                    colors = CheckboxDefaults.colors(checkedColor = primary),
                                )
                                Text(
                                    text = "Sembunyikan 5 hari",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            androidx.compose.material3.FilledTonalButton(
                                onClick = confirmClose,
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("toast_done_button"),
                            ) {
                                Text(
                                    text = if (hideForFiveDays) "Simpan" else "Tutup",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
