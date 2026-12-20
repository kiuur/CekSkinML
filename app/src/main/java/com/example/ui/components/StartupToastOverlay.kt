package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    cursorPosition: Offset = Offset.Unspecified,
    isCursorPressed: Boolean = false,
    isCursorDragging: Boolean = false,
    cursorPulseCount: Int = 0,
    backdropLayer: GraphicsLayer? = null,
    backdropOffsetInRoot: Offset = Offset.Zero,
) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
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
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = confirmClose,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                UnifiedLiquidGlassOverlay(
                    targetLayer = 1,
                    drawCursor = true,
                    cursorPosition = cursorPosition,
                    isPressed = isCursorPressed,
                    isDragging = isCursorDragging,
                    pulseCount = cursorPulseCount,
                    backdropLayer = backdropLayer,
                    backdropOffsetInRoot = backdropOffsetInRoot,
                    scrimAlpha = 0.28f,
                )
            }

            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(initialScale = 0.94f, animationSpec = tween(220)) + fadeIn(tween(180)),
                exit = scaleOut(targetScale = 0.96f, animationSpec = tween(150)) + fadeOut(tween(140)),
                modifier = Modifier.padding(horizontal = 28.dp),
            ) {
                LiquidGlassContainer(
                    shape = RoundedCornerShape(20.dp),
                    cornerRadius = 20.dp,
                    glassLayer = 1,
                    backdropLayer = backdropLayer,
                    backdropOffsetInRoot = backdropOffsetInRoot,
                    blurRadius = 22.dp,
                    elevation = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 290.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag("startup_toast_dialog"),
                ) {
                    val glassDividerColor = if (isDark) {
                        Color.White.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    }
                    val glassTextPrimary = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                    val glassTextSecondary = if (isDark) {
                        Color.White.copy(alpha = 0.74f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        // Ultra-slim header strip with inline page dots
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Info ${pagerState.currentPage + 1}/${items.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = glassTextSecondary,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    repeat(items.size) { index ->
                                        val selected = pagerState.currentPage == index
                                        val width by animateDpAsState(
                                            targetValue = if (selected) 12.dp else 4.dp,
                                            animationSpec = tween(200),
                                            label = "toast_dot_w",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(3.5.dp)
                                                .width(width)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) primary
                                                    else glassTextSecondary.copy(alpha = 0.35f),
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
                                    tint = glassTextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        // Fixed-height pager so all 4 toast cards keep the exact same size
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp),
                        ) { index ->
                            val item = items[index]
                            val hasActionButtons = item.primaryUrl != null && item.primaryLabel != null
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp, vertical = 2.dp),
                                verticalArrangement = if (hasActionButtons) Arrangement.SpaceBetween else Arrangement.Center,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(item.accent.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = item.accent,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = glassTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Text(
                                        text = item.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glassTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (hasActionButtons) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { runCatching { uriHandler.openUri(item.primaryUrl!!) } }
                                                .testTag("toast_action_${item.id}"),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(primary),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = item.primaryLabel!!,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                        if (item.copyValue != null) {
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        clipboard.setText(AnnotatedString(item.copyValue))
                                                        onShowFeedback("${item.copyValue} disalin")
                                                    }
                                                    .testTag("toast_copy_${item.id}"),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .height(34.dp)
                                                        .width(40.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            if (isDark) Color.White.copy(alpha = 0.08f)
                                                            else Color.Black.copy(alpha = 0.05f),
                                                        )
                                                        .border(
                                                            width = 1.dp,
                                                            color = glassDividerColor,
                                                            shape = RoundedCornerShape(10.dp),
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.ContentCopy,
                                                        contentDescription = "Salin",
                                                        tint = glassTextPrimary,
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            thickness = 0.75.dp,
                            color = glassDividerColor,
                        )

                        // Thin footer: single 5-day checkbox + Tutup
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { hideForFiveDays = !hideForFiveDays }
                                    .testTag("toast_snooze_5d_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = hideForFiveDays,
                                    onCheckedChange = { hideForFiveDays = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = primary,
                                        uncheckedColor = glassTextSecondary.copy(alpha = 0.75f),
                                    ),
                                )
                                Text(
                                    text = "Sembunyikan 5 hari",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glassTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            TextButton(
                                onClick = confirmClose,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.testTag("toast_done_button"),
                            ) {
                                Text(
                                    text = if (hideForFiveDays) "Simpan" else "Tutup",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
