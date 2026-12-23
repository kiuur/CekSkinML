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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    var hideForFiveDays by remember(visible) { mutableStateOf(false) }

    val items = remember(primary, tertiary) {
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
                body = "Kata kunci pencarian tersimpan langsung di tab Search agar cepat diulang.",
                icon = Icons.Rounded.Search,
                accent = primary,
            ),
            StartupToastItem(
                id = "support_app",
                title = "Dukung MLFinder",
                body = "Ganti palet warna di Settings atau dukung lewat Trakteer.",
                icon = Icons.Rounded.Favorite,
                accent = tertiary,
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
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.42f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = confirmClose,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(initialScale = 0.92f, animationSpec = ExpressiveMotion.spatialSpring()) + fadeIn(tween(180)),
                exit = scaleOut(targetScale = 0.95f, animationSpec = tween(150)) + fadeOut(tween(140)),
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 360.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag("startup_toast_dialog"),
                ) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Info ${pagerState.currentPage + 1}/${items.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    repeat(items.size) { index ->
                                        val selected = pagerState.currentPage == index
                                        val width by animateDpAsState(
                                            targetValue = if (selected) 18.dp else 6.dp,
                                            animationSpec = ExpressiveMotion.spatialSpring(),
                                            label = "toast_dot_w",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(6.dp)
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
                            IconButton(
                                onClick = confirmClose,
                                modifier = Modifier.testTag("startup_toast_close"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup",
                                )
                            }
                        }

                        // Badge, gaps and button are fixed; the two-line body grows with the font scale.
                        val pageHeight = with(LocalDensity.current) { 116.dp + 48.sp.toDp() }
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(pageHeight),
                        ) { index ->
                            val item = items[index]
                            val actionUrl = item.primaryUrl
                            val actionLabel = item.primaryLabel
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp, vertical = 6.dp),
                                verticalArrangement = if (actionUrl != null && actionLabel != null) {
                                    Arrangement.SpaceBetween
                                } else {
                                    Arrangement.Center
                                },
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        PixelIconBadge(
                                            icon = item.icon,
                                            containerColor = item.accent.copy(alpha = 0.16f),
                                            contentColor = item.accent,
                                            size = 42.dp,
                                        )
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Text(
                                        text = item.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (actionUrl != null && actionLabel != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Button(
                                            onClick = { runCatching { uriHandler.openUri(actionUrl) } },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("toast_action_${item.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = actionLabel, maxLines = 1)
                                        }
                                        val copyVal = item.copyValue
                                        if (copyVal != null) {
                                            FilledTonalIconButton(
                                                onClick = {
                                                    copyToClipboard(context, "contact", copyVal)
                                                    onShowFeedback("$copyVal disalin")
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

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { hideForFiveDays = !hideForFiveDays }
                                    .testTag("toast_snooze_5d_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = hideForFiveDays,
                                    onCheckedChange = { hideForFiveDays = it },
                                )
                                Text(
                                    text = "Sembunyikan 5 hari",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            FilledTonalButton(
                                onClick = confirmClose,
                                modifier = Modifier.testTag("toast_done_button"),
                            ) {
                                Text(text = if (hideForFiveDays) "Simpan" else "Tutup")
                            }
                        }
                    }
                }
            }
        }
    }
}
