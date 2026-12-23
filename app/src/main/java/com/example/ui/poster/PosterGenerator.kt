package com.example.ui.poster

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.R
import com.example.data.remote.SkinItem
import com.example.data.remote.StalkResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PosterTheme(
    val label: String,
    val swatchBgArgb: Long,
    val swatchAccentArgb: Long,
) {
    DARK("Gelap", 0xFF131315, 0xFFE2E2E2),
    PUTIH("Putih", 0xFFFFFFFF, 0xFF181A20),
    BIRU_PUTIH("Biru Putih", 0xFFEEF5FF, 0xFF1D63ED),
    BIRU("Biru", 0xFF0C1D3D, 0xFF60A5FA),
}

data class PosterOptions(
    val theme: PosterTheme = PosterTheme.DARK,
    val selectedTiers: Set<String> = emptySet(),
    val selectedSeries: Set<String> = emptySet(),
    val selectedSkinKeys: Set<String>? = null,
    val maxSkins: Int = 40,
    val showLabels: Boolean = true,
)

data class PosterProgress(
    val message: String,
    val fraction: Float,
)

private data class PosterPalette(
    val isLight: Boolean,
    val ink: Int,
    val muted: Int,
    val dim: Int,
    val line: Int,
    val bgTop: Int,
    val bgBot: Int,
    val panel: Int,
    val panelSoft: Int,
    val border: Int,
    val borderSoft: Int,
    val card: Int,
    val accent: Int,
    val meshColor: Int,
    val haloColor: Int,
    val scrimR: Int,
    val scrimG: Int,
    val scrimB: Int,
    val vBlendR: Int,
    val vBlendG: Int,
    val vBlendB: Int,
    val headerFallbackTop: Int,
    val headerFallbackBot: Int,
    val headerNameShadow: Int,
    val headerMetaInk: Int,
    val avatarBorder: Int,
    val avatarGradTop: Int,
    val avatarGradBot: Int,
    val tierCardFill: Int,
    val tierTopAccent: Int,
    val tierNameInk: Int,
    val chipInk: Int,
    val chipDot: Int,
    val mountainFill: Int,
    val mountainStroke: Int,
    val cardFallbackTop: Int,
    val cardFallbackBot: Int,
    val heroLabelInk: Int,
    val footerBrandInk: Int,
)

object PosterGenerator {
    // Exact geometry constants from poster.py
    private const val W = 2160
    private const val M = 40
    private const val GM = 22
    private const val HEADER_H = 700
    private const val BAR_Y = 726
    private const val GRID_Y = 796

    val TIER_PRIORITY = listOf(
        "legend",
        "grand",
        "exquisite",
        "deluxe",
        "supreme",
        "exceptional",
        "common",
    )

    /** Collapsed Moonton tag family (Season, MSC, Neobeast, Collector, ...). */
    fun skinTag(skin: SkinItem): String =
        skin.group.trim().ifBlank { skin.series.trim().ifBlank { "Lainnya" } }

    fun skinSelectionKey(skin: SkinItem): String =
        "${skin.hero.trim()}::${skin.name.trim()}::${skin.tier.trim().lowercase(Locale.ROOT)}"

    fun sortedSkins(response: StalkResponse): List<SkinItem> =
        response.skins.sortedWith(
            compareBy<SkinItem> { skin ->
                val idx = TIER_PRIORITY.indexOf(skin.tier.trim().lowercase(Locale.ROOT))
                if (idx >= 0) idx else TIER_PRIORITY.size
            }.thenByDescending { it.painted }
                .thenBy { it.hero.lowercase(Locale.ROOT) }
                .thenBy { it.name.lowercase(Locale.ROOT) },
        )

    fun selectSkinsForPoster(response: StalkResponse, options: PosterOptions): List<SkinItem> {
        val sorted = sortedSkins(response)
        val filtered = when {
            options.selectedSkinKeys != null -> {
                val chosen = sorted.filter { skinSelectionKey(it) in options.selectedSkinKeys }
                if (chosen.isNotEmpty()) chosen else sorted
            }
            options.selectedTiers.isNotEmpty() -> {
                val normalized = options.selectedTiers.map { it.trim().lowercase(Locale.ROOT) }.toSet()
                val byTier = sorted.filter { it.tier.trim().lowercase(Locale.ROOT) in normalized }
                if (byTier.isNotEmpty()) byTier else sorted
            }
            else -> sorted
        }
        val bySeries = if (options.selectedSeries.isEmpty()) {
            filtered
        } else {
            val normalized = options.selectedSeries.map { it.trim().lowercase(Locale.ROOT) }.toSet()
            val tagged = filtered.filter { skinTag(it).lowercase(Locale.ROOT) in normalized }
            if (tagged.isNotEmpty()) tagged else filtered
        }
        return if (options.selectedSkinKeys == null && options.maxSkins > 0) {
            bySeries.take(options.maxSkins)
        } else {
            bySeries
        }
    }

    private fun paletteFor(theme: PosterTheme): PosterPalette = when (theme) {
        PosterTheme.DARK -> PosterPalette(
            isLight = false,
            ink = Color.rgb(241, 241, 241),
            muted = Color.rgb(154, 154, 154),
            dim = Color.rgb(112, 112, 112),
            line = Color.rgb(38, 38, 38),
            bgTop = Color.rgb(19, 19, 19),
            bgBot = Color.rgb(10, 10, 10),
            panel = Color.argb(238, 23, 23, 23),
            panelSoft = Color.rgb(30, 30, 30),
            border = Color.rgb(44, 44, 44),
            borderSoft = Color.rgb(38, 38, 38),
            card = Color.rgb(30, 30, 30),
            accent = Color.rgb(226, 226, 226),
            meshColor = Color.argb(9, 255, 255, 255),
            haloColor = Color.argb(54, 72, 72, 72),
            scrimR = 10,
            scrimG = 10,
            scrimB = 10,
            vBlendR = 13,
            vBlendG = 13,
            vBlendB = 13,
            headerFallbackTop = Color.rgb(34, 34, 34),
            headerFallbackBot = Color.rgb(16, 16, 16),
            headerNameShadow = Color.argb(145, 0, 0, 0),
            headerMetaInk = Color.rgb(208, 208, 208),
            avatarBorder = Color.rgb(84, 84, 84),
            avatarGradTop = Color.rgb(52, 52, 52),
            avatarGradBot = Color.rgb(26, 26, 26),
            tierCardFill = Color.rgb(26, 26, 26),
            tierTopAccent = Color.rgb(94, 94, 94),
            tierNameInk = Color.rgb(198, 198, 198),
            chipInk = Color.rgb(214, 214, 214),
            chipDot = Color.rgb(150, 150, 150),
            mountainFill = Color.argb(26, 255, 255, 255),
            mountainStroke = Color.rgb(150, 150, 150),
            cardFallbackTop = Color.rgb(46, 46, 46),
            cardFallbackBot = Color.rgb(22, 22, 22),
            heroLabelInk = Color.rgb(158, 158, 158),
            footerBrandInk = Color.rgb(196, 196, 196),
        )

        PosterTheme.PUTIH -> PosterPalette(
            isLight = true,
            ink = Color.rgb(18, 19, 24),
            muted = Color.rgb(92, 97, 110),
            dim = Color.rgb(122, 128, 142),
            line = Color.rgb(224, 227, 234),
            bgTop = Color.rgb(252, 252, 254),
            bgBot = Color.rgb(241, 243, 247),
            panel = Color.argb(244, 255, 255, 255),
            panelSoft = Color.rgb(244, 246, 250),
            border = Color.rgb(216, 220, 228),
            borderSoft = Color.rgb(226, 229, 236),
            card = Color.rgb(235, 238, 244),
            accent = Color.rgb(24, 26, 32),
            meshColor = Color.argb(12, 18, 22, 32),
            haloColor = Color.argb(46, 200, 206, 220),
            scrimR = 252,
            scrimG = 252,
            scrimB = 254,
            vBlendR = 250,
            vBlendG = 251,
            vBlendB = 253,
            headerFallbackTop = Color.rgb(232, 235, 242),
            headerFallbackBot = Color.rgb(248, 249, 252),
            headerNameShadow = Color.argb(125, 255, 255, 255),
            headerMetaInk = Color.rgb(58, 62, 72),
            avatarBorder = Color.rgb(198, 203, 214),
            avatarGradTop = Color.rgb(225, 229, 237),
            avatarGradBot = Color.rgb(241, 243, 248),
            tierCardFill = Color.rgb(246, 247, 251),
            tierTopAccent = Color.rgb(74, 80, 96),
            tierNameInk = Color.rgb(66, 70, 82),
            chipInk = Color.rgb(42, 46, 56),
            chipDot = Color.rgb(92, 97, 110),
            mountainFill = Color.argb(28, 36, 40, 52),
            mountainStroke = Color.rgb(98, 104, 120),
            cardFallbackTop = Color.rgb(228, 232, 240),
            cardFallbackBot = Color.rgb(242, 244, 249),
            heroLabelInk = Color.rgb(96, 102, 116),
            footerBrandInk = Color.rgb(48, 52, 62),
        )

        PosterTheme.BIRU_PUTIH -> PosterPalette(
            isLight = true,
            ink = Color.rgb(11, 30, 61),
            muted = Color.rgb(65, 96, 145),
            dim = Color.rgb(96, 124, 168),
            line = Color.rgb(206, 224, 250),
            bgTop = Color.rgb(244, 248, 255),
            bgBot = Color.rgb(230, 240, 255),
            panel = Color.argb(244, 255, 255, 255),
            panelSoft = Color.rgb(236, 244, 255),
            border = Color.rgb(186, 212, 249),
            borderSoft = Color.rgb(202, 222, 252),
            card = Color.rgb(218, 233, 254),
            accent = Color.rgb(29, 99, 237),
            meshColor = Color.argb(14, 29, 99, 237),
            haloColor = Color.argb(60, 59, 130, 246),
            scrimR = 244,
            scrimG = 248,
            scrimB = 255,
            vBlendR = 241,
            vBlendG = 247,
            vBlendB = 255,
            headerFallbackTop = Color.rgb(214, 230, 255),
            headerFallbackBot = Color.rgb(242, 247, 255),
            headerNameShadow = Color.argb(135, 255, 255, 255),
            headerMetaInk = Color.rgb(34, 68, 122),
            avatarBorder = Color.rgb(138, 180, 248),
            avatarGradTop = Color.rgb(198, 221, 255),
            avatarGradBot = Color.rgb(230, 241, 255),
            tierCardFill = Color.rgb(240, 246, 255),
            tierTopAccent = Color.rgb(29, 99, 237),
            tierNameInk = Color.rgb(36, 76, 140),
            chipInk = Color.rgb(24, 62, 124),
            chipDot = Color.rgb(37, 110, 242),
            mountainFill = Color.argb(38, 29, 99, 237),
            mountainStroke = Color.rgb(37, 110, 242),
            cardFallbackTop = Color.rgb(206, 224, 252),
            cardFallbackBot = Color.rgb(232, 241, 255),
            heroLabelInk = Color.rgb(72, 102, 150),
            footerBrandInk = Color.rgb(29, 99, 237),
        )

        PosterTheme.BIRU -> PosterPalette(
            isLight = false,
            ink = Color.rgb(238, 245, 255),
            muted = Color.rgb(148, 179, 230),
            dim = Color.rgb(104, 140, 198),
            line = Color.rgb(28, 56, 104),
            bgTop = Color.rgb(13, 29, 59),
            bgBot = Color.rgb(6, 14, 33),
            panel = Color.argb(238, 16, 36, 72),
            panelSoft = Color.rgb(21, 46, 91),
            border = Color.rgb(38, 74, 134),
            borderSoft = Color.rgb(31, 63, 118),
            card = Color.rgb(22, 49, 96),
            accent = Color.rgb(96, 165, 250),
            meshColor = Color.argb(13, 147, 197, 253),
            haloColor = Color.argb(66, 59, 130, 246),
            scrimR = 8,
            scrimG = 19,
            scrimB = 42,
            vBlendR = 10,
            vBlendG = 23,
            vBlendB = 49,
            headerFallbackTop = Color.rgb(26, 56, 112),
            headerFallbackBot = Color.rgb(10, 24, 52),
            headerNameShadow = Color.argb(150, 4, 10, 26),
            headerMetaInk = Color.rgb(198, 222, 255),
            avatarBorder = Color.rgb(74, 128, 212),
            avatarGradTop = Color.rgb(34, 72, 138),
            avatarGradBot = Color.rgb(15, 34, 70),
            tierCardFill = Color.rgb(19, 42, 84),
            tierTopAccent = Color.rgb(96, 165, 250),
            tierNameInk = Color.rgb(186, 212, 252),
            chipInk = Color.rgb(214, 232, 255),
            chipDot = Color.rgb(96, 165, 250),
            mountainFill = Color.argb(42, 96, 165, 250),
            mountainStroke = Color.rgb(112, 178, 255),
            cardFallbackTop = Color.rgb(32, 66, 128),
            cardFallbackBot = Color.rgb(14, 32, 68),
            heroLabelInk = Color.rgb(144, 176, 228),
            footerBrandInk = Color.rgb(147, 197, 253),
        )
    }

    suspend fun generate(
        context: Context,
        response: StalkResponse,
        options: PosterOptions,
        onProgress: (PosterProgress) -> Unit,
    ): Bitmap = withContext(Dispatchers.IO) {
        val pal = paletteFor(options.theme)
        val profile = response.profile
        val skins = selectSkinsForPoster(response, options)
        require(skins.isNotEmpty()) { "Pilih minimal satu skin untuk dibuat poster." }

        val boldTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans)
                ?.let { Typeface.create(it, Typeface.BOLD) }
        }.getOrNull() ?: Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

        val regTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans)
                ?.let { Typeface.create(it, Typeface.NORMAL) }
        }.getOrNull() ?: Typeface.SANS_SERIF

        // 1. Download avatar + featured art + skin images concurrently (bounded)
        val featuredSkin = skins.firstOrNull { !it.img.isNullOrBlank() }
        val uniqueUrls = linkedSetOf<String>()
        profile?.avatar?.takeIf { it.isNotBlank() }?.let(uniqueUrls::add)
        featuredSkin?.img?.takeIf { it.isNotBlank() }?.let(uniqueUrls::add)
        skins.forEach { it.img?.takeIf { u -> u.isNotBlank() }?.let(uniqueUrls::add) }

        val totalUrls = max(1, uniqueUrls.size)
        var loadedCount = 0
        val lock = Any()
        val semaphore = Semaphore(6)
        val bitmaps = HashMap<String, Bitmap>()

        onProgress(PosterProgress("Memuat gambar (0/$totalUrls)…", 0.05f))

        coroutineScope {
            uniqueUrls.map { url ->
                async {
                    val bmp = semaphore.withPermit {
                        fetchBitmap(context, url, maxDim = if (url == featuredSkin?.img) 1280 else 640)
                    }
                    synchronized(lock) {
                        if (bmp != null) bitmaps[url] = bmp
                        loadedCount++
                        val frac = 0.05f + 0.70f * (loadedCount.toFloat() / totalUrls)
                        onProgress(PosterProgress("Memuat gambar ($loadedCount/$totalUrls)…", frac))
                    }
                }
            }.awaitAll()
        }

        onProgress(PosterProgress("Menyusun tata letak poster…", 0.80f))

        // 2. Compute grid geometry faithfully matching poster.py
        val n = skins.size
        val gap = 10
        val vgap = 10
        val probe = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTypeface }

        fun geom(c: Int): GridGeom {
            val cw = (W - GM * 2 - gap * (c - 1)) / c
            val ch = (cw * 1.5f).roundToInt()
            val rows = max(1, ceil(n.toFloat() / c).toInt())
            if (!options.showLabels) {
                return GridGeom(cw, ch, rows, 0f, 0f, 0, rows * ch + (rows - 1) * vgap, 0f)
            }
            val boxW = (cw - 6).toFloat()
            val maxStart = min(24, max(12, (boxW / 5f).toInt()))
            var nameSize = 12f
            for (sz in maxStart downTo 12) {
                if (skins.all { s -> nameFits(probe, s.name.ifBlank { "-" }, sz.toFloat(), boxW) }) {
                    nameSize = sz.toFloat()
                    break
                }
            }
            val lineH = (nameSize * 1.26f)
            val heroSize = max(10f, (nameSize * 0.60f))
            val labelH = (2f * lineH + 5f + heroSize + 10f).roundToInt()
            val total = rows * (ch + labelH) + (rows - 1) * vgap
            return GridGeom(cw, ch, rows, nameSize, heroSize, labelH, total, lineH)
        }

        val cols = pickColumns(n)
        val g = geom(cols)
        val rawH = GRID_Y + g.total + 92

        // Guard memory: keep width up to 2160px when height is reasonable, else scale cleanly
        val scale = min(1f, min(1f, 4400f / rawH.toFloat()))
        val outW = (W * scale).roundToInt()
        val outH = (rawH * scale).roundToInt()

        val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        canvas.scale(scale, scale)

        // 3. Background vertical gradient + subtle mesh + top-right halo
        drawBackground(canvas, rawH, pal)

        // 4. Header backdrop + feathered featured hero + scrims + title/meta/sub
        val featuredBmp = featuredSkin?.img?.let { bitmaps[it] }
        drawHeader(canvas, response, featuredBmp, boldTypeface, regTypeface, pal)

        // Hairline divider under header
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.border
            strokeWidth = 1f
        }
        canvas.drawLine(M.toFloat(), (HEADER_H - 2).toFloat(), (W - M).toFloat(), (HEADER_H - 2).toFloat(), linePaint)

        // 5. Left panel (avatar + collector tier)
        val avatarBmp = profile?.avatar?.let { bitmaps[it] }
        drawLeftPanel(canvas, response, avatarBmp, boldTypeface, regTypeface, pal)

        // 6. Middle panel (2x2 stats + role/tier mountain charts + record chips)
        drawMiddlePanel(canvas, response, boldTypeface, regTypeface, pal)

        // 7. Right panel (Top 8 skin series with signature mountain spark-peak charts)
        drawRightPanel(canvas, response, boldTypeface, regTypeface, pal)

        // 8. Section Bar
        val barTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 33f
            color = pal.ink
        }
        val barTitle = when {
            options.selectedSkinKeys != null -> "KOLEKSI SKIN PILIHAN"
            options.selectedSeries.isNotEmpty() -> {
                val joined = options.selectedSeries
                    .sorted()
                    .joinToString(" · ") { it.uppercase(Locale.ROOT) }
                "KOLEKSI TAG $joined"
            }
            options.selectedTiers.isNotEmpty() -> {
                val joined = options.selectedTiers
                    .sortedBy { t -> TIER_PRIORITY.indexOf(t).let { if (it >= 0) it else 99 } }
                    .joinToString(" · ") { it.uppercase(Locale.ROOT) }
                "KOLEKSI $joined"
            }
            else -> "KOLEKSI SKIN LENGKAP"
        }
        val barEndX = drawSpaced(canvas, M.toFloat(), BAR_Y.toFloat(), barTitle, barTitlePaint, 4f)
        val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTypeface
            textSize = 21f
            color = pal.muted
        }
        canvas.drawText(
            "${skins.size} skin",
            barEndX + 20f,
            BAR_Y + 9f + textBaselineOffset(countPaint),
            countPaint,
        )
        val thinLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.line
            strokeWidth = 1f
        }
        canvas.drawLine(M.toFloat(), (BAR_Y + 54).toFloat(), (W - M).toFloat(), (BAR_Y + 54).toFloat(), thinLine)

        // 9. Skin card grid (centered tail row!)
        onProgress(PosterProgress("Merender ${skins.size} kartu skin…", 0.90f))
        val tailStart = (g.rows - 1) * cols
        val tailReal = (n - tailStart).coerceIn(0, cols)

        skins.forEachIndexed { i, skin ->
            val r = i / cols
            val c = i % cols
            val offset = if (r == g.rows - 1 && tailReal < cols) {
                ((cols - tailReal) * (g.cw + gap)) / 2
            } else {
                0
            }
            val bx = GM + offset + c * (g.cw + gap)
            val by = GRID_Y + r * (g.ch + g.labelH + vgap)

            drawSkinCard(canvas, bx, by, g.cw, g.ch, skin.img?.let { bitmaps[it] }, pal)
            if (options.showLabels) {
                drawCardLabel(
                    canvas = canvas,
                    x = (bx + 2).toFloat(),
                    y = (by + g.ch + 7).toFloat(),
                    maxW = (g.cw - 4).toFloat(),
                    skin = skin,
                    boldTf = boldTypeface,
                    regTf = regTypeface,
                    nameSize = g.nameSize,
                    heroSize = g.heroSize,
                    lineH = g.lineH,
                    pal = pal,
                )
            }
        }

        // 10. Footer
        val fy = (rawH - 70).toFloat()
        canvas.drawLine(M.toFloat(), fy - 18f, (W - M).toFloat(), fy - 18f, thinLine)

        val totalOwned = max(response.profile?.skinsTotal ?: 0, response.skins.size)
        val idInfo = if (profile != null && profile.id > 0L) {
            " · ID ${profile.id} (${profile.zone})"
        } else {
            ""
        }
        val leftTxt = "Menampilkan ${skins.size} dari $totalOwned skin$idInfo"
        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTypeface
            textSize = 20f
            color = pal.dim
        }
        canvas.drawText(
            clipText(leftPaint, leftTxt, 1450f),
            M.toFloat(),
            fy + textBaselineOffset(leftPaint),
            leftPaint,
        )

        val rightTxt = "Powered by kyuurzy"
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 19f
            color = pal.footerBrandInk
        }
        canvas.drawText(
            rightTxt,
            W - M - rightPaint.measureText(rightTxt),
            fy + 1f + textBaselineOffset(rightPaint),
            rightPaint,
        )

        onProgress(PosterProgress("Poster siap!", 1.0f))
        result
    }

    suspend fun saveToGallery(context: Context, bitmap: Bitmap, nickname: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeName = nickname.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "player" }
                val fileName = "MLFinder_poster_${safeName}_${System.currentTimeMillis()}.png"
                val resolver = context.contentResolver

                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MLFinder")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }

                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Tidak bisa membuat file di Galeri.")

                resolver.openOutputStream(uri)?.use { stream ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        "Gagal menyimpan gambar PNG."
                    }
                } ?: error("Tidak bisa menulis file gambar.")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                fileName
            }
        }

    suspend fun sharePoster(context: Context, bitmap: Bitmap, nickname: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "posters").apply { mkdirs() }
                // Clean old cached posters
                dir.listFiles()?.forEach { old -> old.delete() }
                val safeName = nickname.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "player" }
                val file = File(dir, "MLFinder_poster_${safeName}.png")
                FileOutputStream(file).use { out ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        "Gagal menyiapkan file bagikan."
                    }
                }
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "Poster koleksi skin $nickname • MLFinder")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(shareIntent, "Bagikan Poster Skin").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }
        }

    private fun drawBackground(canvas: Canvas, h: Int, pal: PosterPalette) {
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                h.toFloat(),
                pal.bgTop,
                pal.bgBot,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, W.toFloat(), h.toFloat(), bgPaint)

        // Subtle mesh grid (step = 54)
        val meshPaint = Paint().apply {
            color = pal.meshColor
            strokeWidth = 1f
        }
        var x = 0f
        while (x < W) {
            canvas.drawLine(x, 0f, x, h.toFloat(), meshPaint)
            x += 54f
        }
        var y = 0f
        while (y < h) {
            canvas.drawLine(0f, y, W.toFloat(), y, meshPaint)
            y += 54f
        }

        // Top-right soft ambient halo
        val cx = W * 1.01f
        val cy = h * 0.05f
        val rx = W * 0.72f
        val haloPaint = Paint().apply {
            shader = RadialGradient(
                cx,
                cy,
                rx,
                pal.haloColor,
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, W.toFloat(), min(h.toFloat(), HEADER_H * 1.6f), haloPaint)
    }

    private fun drawHeader(
        canvas: Canvas,
        response: StalkResponse,
        featured: Bitmap?,
        boldTf: Typeface,
        regTf: Typeface,
        pal: PosterPalette,
    ) {
        val profile = response.profile
        if (featured == null) {
            val fallback = Paint().apply {
                shader = LinearGradient(
                    0f,
                    0f,
                    0f,
                    HEADER_H.toFloat(),
                    pal.headerFallbackTop,
                    pal.headerFallbackBot,
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(0f, 0f, W.toFloat(), HEADER_H.toFloat(), fallback)
        } else {
            // Desaturated blurred backdrop
            val smallW = 180
            val smallH = max(48, (smallW * HEADER_H / W.toFloat()).roundToInt())
            val tiny = coverBitmap(featured, smallW, smallH)
            val blurred = fastBlur(tiny, radius = 8)
            val backPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(
                    if (pal.isLight) satBrightMatrix(sat = 0.42f, bright = 1.06f)
                    else satBrightMatrix(sat = 0.38f, bright = 0.44f),
                )
                if (pal.isLight) alpha = 96
            }
            canvas.drawBitmap(blurred, null, Rect(0, 0, W, HEADER_H), backPaint)
            if (tiny != featured) tiny.recycle()
            if (blurred != tiny) blurred.recycle()

            // Centered taller hero cutout with feathered left/right edges
            val fh = (HEADER_H * 1.3f).roundToInt()
            val fw = min(W, max(1, (featured.width * fh.toFloat() / featured.height).roundToInt()))
            val heroLayer = Bitmap.createBitmap(fw, fh, Bitmap.Config.ARGB_8888)
            val hc = Canvas(heroLayer)
            val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(
                    if (pal.isLight) satBrightMatrix(sat = 0.90f, bright = 1.02f)
                    else satBrightMatrix(sat = 0.86f, bright = 0.86f),
                )
            }
            hc.drawBitmap(featured, null, Rect(0, 0, fw, fh), heroPaint)

            // Feather left & right 12% edges using DST_IN horizontal alpha gradient
            val featherPaint = Paint().apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                shader = LinearGradient(
                    0f,
                    0f,
                    fw.toFloat(),
                    0f,
                    intArrayOf(Color.TRANSPARENT, Color.WHITE, Color.WHITE, Color.TRANSPARENT),
                    floatArrayOf(0f, 0.12f, 0.88f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            hc.drawRect(0f, 0f, fw.toFloat(), fh.toFloat(), featherPaint)

            canvas.save()
            canvas.clipRect(0, 0, W, HEADER_H)
            canvas.drawBitmap(heroLayer, ((W - fw) / 2).toFloat(), ((HEADER_H - fh) / 2).toFloat(), null)
            canvas.restore()
            heroLayer.recycle()
        }

        // Left-to-right shade gradient
        val hShade = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                W * 0.62f,
                0f,
                Color.argb(252, pal.scrimR, pal.scrimG, pal.scrimB),
                Color.argb(if (pal.isLight) 42 else 70, pal.scrimR, pal.scrimG, pal.scrimB),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, W.toFloat(), HEADER_H.toFloat(), hShade)

        // Vertical bottom blend (alpha 24..250 from 0.18, curve t^1.5)
        val vColors = IntArray(8) { i ->
            val pos = i / 7f
            val t = max(0f, (pos - 0.18f) / 0.82f).pow(1.5f)
            Color.argb((26 + (224 * t)).roundToInt(), pal.vBlendR, pal.vBlendG, pal.vBlendB)
        }
        val vBlend = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, HEADER_H.toFloat(), vColors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, W.toFloat(), HEADER_H.toFloat(), vBlend)

        // Additional left scrim
        val scrim = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                W * 0.60f,
                0f,
                Color.argb(214, pal.scrimR, pal.scrimG, pal.scrimB),
                Color.argb(30, pal.scrimR, pal.scrimG, pal.scrimB),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, W.toFloat(), HEADER_H.toFloat(), scrim)

        // Player name + meta + sub
        val x = M.toFloat()
        val name = profile?.nickname?.trim().orEmpty().ifBlank { "-" }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            color = pal.ink
            setShadowLayer(8f, 0f, 3f, pal.headerNameShadow)
        }
        val (fitName, nSize) = fitTextAndSize(namePaint, name, 58f, 880f, 30f)
        namePaint.textSize = nSize
        canvas.drawText(fitName, x, 40f + textBaselineOffset(namePaint), namePaint)

        val metaParts = buildList {
            if (profile != null && profile.id > 0L) add("ID ${profile.id} (${profile.zone})")
            profile?.region?.takeIf { it.isNotBlank() }?.let(::add)
            profile?.rank?.takeIf { it.isNotBlank() }?.let { r ->
                add(if (profile.stars > 0) "$r • ${profile.stars}★" else r)
            }
        }
        val meta = metaParts.joinToString("  •  ").ifBlank { "Mobile Legends Profile" }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTf
            color = pal.headerMetaInk
        }
        val (fitMeta, mSize) = fitTextAndSize(metaPaint, meta, 24f, 1180f, 15f)
        metaPaint.textSize = mSize
        canvas.drawText(fitMeta, x, 112f + textBaselineOffset(metaPaint), metaPaint)

        val subParts = buildList {
            profile?.squad?.takeIf { it.isNotBlank() }?.let { add("Squad: $it") }
            profile?.lane?.takeIf { it.isNotBlank() }?.let { add("Lane: $it") }
            profile?.season?.takeIf { it.isNotBlank() }?.let { add("Season $it") }
            profile?.title?.takeIf { it.isNotBlank() }?.let(::add)
        }
        val sub = subParts.joinToString("  •  ").ifBlank { "MLFinder Skin Archive" }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTf
            color = pal.dim
        }
        val (fitSub, sSize) = fitTextAndSize(subPaint, sub, 20f, 1180f, 14f)
        subPaint.textSize = sSize
        canvas.drawText(fitSub, x, 152f + textBaselineOffset(subPaint), subPaint)
    }

    private fun drawLeftPanel(
        canvas: Canvas,
        response: StalkResponse,
        avatar: Bitmap?,
        boldTf: Typeface,
        regTf: Typeface,
        pal: PosterPalette,
    ) {
        val top = 238f
        val bottom = (HEADER_H - 16).toFloat()
        val side = 300
        val ax = M.toFloat()

        // Rounded avatar
        val avatarBmp = if (avatar != null) {
            coverBitmap(avatar, side, side)
        } else {
            gradientBitmap(side, side, pal.avatarGradTop, pal.avatarGradBot)
        }
        drawRoundedBitmap(canvas, avatarBmp, ax, top, side.toFloat(), side.toFloat(), 22f)
        avatarBmp.recycle()

        val avBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = pal.avatarBorder
            strokeWidth = 2f
        }
        canvas.drawRoundRect(ax, top, ax + side, top + side, 22f, 22f, avBorder)

        // Collector tier card
        val cy0 = top + side + 18f
        val rect = RectF(M.toFloat(), cy0, (M + side).toFloat(), bottom)
        drawPanel(canvas, rect, 20f, pal)
        val pad = 16f
        val inner = side - pad * 2f

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 12f
            color = pal.dim
        }
        drawSpaced(canvas, M + pad, cy0 + 14f, "COLLECTOR TIER", labelPaint, 4f)

        val collectorName = response.collector?.name?.takeIf { it.isNotBlank() } ?: "-"
        val collPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            color = pal.ink
        }
        val (fitColl, cSize) = fitTextAndSize(collPaint, collectorName, 26f, inner, 17f)
        collPaint.textSize = cSize
        canvas.drawText(fitColl, M + pad, cy0 + 34f + textBaselineOffset(collPaint), collPaint)

        val linePaint = Paint().apply { color = pal.line; strokeWidth = 1f }
        canvas.drawLine(M + pad, cy0 + 70f, M + side - pad, cy0 + 70f, linePaint)

        val ptsVal = response.collector?.points ?: 0
        val ptsTxt = formatDots(ptsVal) + " pts"
        val ptsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 21f
            color = pal.accent
        }
        canvas.drawText(ptsTxt, M + pad, cy0 + 82f + textBaselineOffset(ptsPaint), ptsPaint)

        val lvlTxt = "Lv ${response.collector?.level ?: 0}"
        val lvlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTf
            textSize = 13f
            color = pal.muted
        }
        canvas.drawText(
            lvlTxt,
            M + side - pad - lvlPaint.measureText(lvlTxt),
            cy0 + 87f + textBaselineOffset(lvlPaint),
            lvlPaint,
        )
    }

    private fun drawMiddlePanel(
        canvas: Canvas,
        response: StalkResponse,
        boldTf: Typeface,
        regTf: Typeface,
        pal: PosterPalette,
    ) {
        val profile = response.profile
        val x0 = (M + 318).toFloat()
        val x1 = (W - M - 920).toFloat()
        val pw = x1 - x0
        val y0 = 238f
        val y1 = (HEADER_H - 16).toFloat()
        drawPanel(canvas, RectF(x0, y0, x1, y1), 20f, pal)
        val pad = 16f
        val bw = (pw - pad * 2f - 12f) / 2f

        val statCards = listOf(
            StatBox("RANK", profile?.rank ?: "Unranked", if ((profile?.stars ?: 0) > 0) "${profile?.stars}★" else null),
            StatBox(
                "TOTAL SKIN",
                formatDots(max(profile?.skinsTotal ?: 0, response.skins.size)),
                "${profile?.heroes ?: 0} hero",
            ),
            StatBox("MATCH", formatDots(profile?.matches ?: 0), "${formatDots(profile?.likes ?: 0)} likes"),
            StatBox(
                "HIGHEST",
                profile?.highestRank ?: "-",
                if ((profile?.highestStars ?: 0) > 0) "${profile?.highestStars}★" else null,
            ),
        )

        val boxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.panelSoft }
        val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = pal.borderSoft
            strokeWidth = 1f
        }
        val labelP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 14f
            color = pal.dim
        }
        val noteP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTf
            textSize = 14f
            color = pal.muted
        }

        statCards.forEachIndexed { i, item ->
            val r = i / 2
            val c = i % 2
            val bx = x0 + pad + c * (bw + 12f)
            val by = y0 + pad + r * 108f
            val rect = RectF(bx, by, bx + bw, by + 94f)
            canvas.drawRoundRect(rect, 12f, 12f, boxFill)
            canvas.drawRoundRect(rect, 12f, 12f, boxStroke)
            canvas.drawText(item.label, bx + 18f, by + 12f + textBaselineOffset(labelP), labelP)

            val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = boldTf
                color = pal.ink
            }
            val (fitV, vSize) = fitTextAndSize(valP, item.value, 32f, bw - 34f, 16f)
            valP.textSize = vSize
            canvas.drawText(fitV, bx + 18f, by + 34f + textBaselineOffset(valP), valP)

            if (!item.note.isNullOrBlank()) {
                canvas.drawText(
                    item.note,
                    bx + bw - noteP.measureText(item.note) - 16f,
                    by + 64f + textBaselineOffset(noteP),
                    noteP,
                )
            }
        }

        // Tier breakdown mountain chart row
        val ry = y0 + 234f
        drawSpaced(canvas, x0 + pad, ry, "STATISTIK TIER SKIN", labelP, 4f)

        val kol = response.koleksi
        val tierCounts = if (kol != null && (kol.legend + kol.grand + kol.exquisite + kol.deluxe + kol.exceptional + kol.common) > 0) {
            listOf(
                "LEGEND" to kol.legend,
                "GRAND" to kol.grand,
                "EXQUISITE" to kol.exquisite,
                "DELUXE" to kol.deluxe,
                "LAINNYA" to (kol.exceptional + kol.common),
            )
        } else {
            val map = response.skins.groupingBy { it.tier.trim().lowercase(Locale.ROOT) }.eachCount()
            listOf(
                "LEGEND" to (map["legend"] ?: 0),
                "GRAND" to (map["grand"] ?: 0),
                "EXQUISITE" to (map["exquisite"] ?: 0),
                "DELUXE" to (map["deluxe"] ?: 0),
                "LAINNYA" to map.entries
                    .filterNot { it.key in setOf("legend", "grand", "exquisite", "deluxe") }
                    .sumOf { it.value },
            )
        }
        val totalTier = max(1, tierCounts.sumOf { it.second }).toFloat()
        val rw = (pw - pad * 2f - (tierCounts.size - 1) * 8f) / tierCounts.size

        val tierCardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.tierCardFill }
        val topAccentP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.tierTopAccent
            strokeWidth = 2f
        }
        val tierNameP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 13f
            color = pal.tierNameInk
        }
        val tierValP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 21f
            color = pal.ink
        }

        tierCounts.forEachIndexed { i, (label, count) ->
            val bx = x0 + pad + i * (rw + 8f)
            val by = ry + 24f
            val rect = RectF(bx, by, bx + rw, by + 102f)
            canvas.drawRoundRect(rect, 10f, 10f, tierCardFill)
            canvas.drawRoundRect(rect, 10f, 10f, boxStroke)
            canvas.drawLine(bx + 12f, by + 1f, bx + rw - 12f, by + 1f, topAccentP)
            canvas.drawText(clipText(tierNameP, label, rw - 20f), bx + 10f, by + 12f + textBaselineOffset(tierNameP), tierNameP)
            canvas.drawText("$count", bx + 10f, by + 32f + textBaselineOffset(tierValP), tierValP)
            drawMountain(
                canvas,
                RectF(bx + 9f, by + 66f, bx + rw - 9f, by + 94f),
                value = (count / totalTier).coerceIn(0f, 1f),
                seed = i * 0.8f,
                peaks = 3,
                pal = pal,
            )
        }

        // Highlights / Rekor chips row
        val highlights = buildList {
            val painted = kol?.paintedSkin?.takeIf { it > 0 } ?: response.skins.count { it.painted }
            if (painted > 0) add("$painted Painted")
            val resplendent = kol?.skinResplendent ?: 0
            if (resplendent > 0) add("$resplendent Resplendent")
            if ((profile?.followers ?: 0) > 0) add("${formatDots(profile?.followers ?: 0)} Followers")
            if ((profile?.battleLikes ?: 0) > 0) add("${formatDots(profile?.battleLikes ?: 0)} Battle Likes")
        }
        if (highlights.isNotEmpty()) {
            val ryy = y0 + 378f
            drawSpaced(canvas, x0 + pad, ryy, "SOROTAN AKUN", labelP, 4f)
            var tx = x0 + pad
            val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = boldTf
                textSize = 15f
                color = pal.chipInk
            }
            val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.chipDot }
            highlights.take(4).forEach { chip ->
                val chipW = chipPaint.measureText(chip) + 32f
                if (tx + chipW <= x1 - pad + 2f) {
                    val cr = RectF(tx, ryy + 22f, tx + chipW, ryy + 56f)
                    canvas.drawRoundRect(cr, 9f, 9f, tierCardFill)
                    canvas.drawRoundRect(cr, 9f, 9f, boxStroke)
                    canvas.drawCircle(tx + 15f, ryy + 39f, 4f, dotP)
                    canvas.drawText(chip, tx + 27f, ryy + 27f + textBaselineOffset(chipPaint), chipPaint)
                    tx += chipW + 8f
                }
            }
        }
    }

    private fun drawRightPanel(
        canvas: Canvas,
        response: StalkResponse,
        boldTf: Typeface,
        regTf: Typeface,
        pal: PosterPalette,
    ) {
        val x0 = (W - M - 900).toFloat()
        val x1 = (W - M).toFloat()
        val y0 = 238f
        val y1 = (HEADER_H - 16).toFloat()
        drawPanel(canvas, RectF(x0, y0, x1, y1), 20f, pal)

        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 14f
            color = pal.dim
        }
        val title = "SERI SKIN · TOP 8"
        val tw = spacedWidth(title, headPaint, 5f)
        drawSpaced(canvas, (x0 + x1) / 2f - tw / 2f, y0 + 20f, title, headPaint, 5f)

        val seriesList: List<Pair<String, Int>> = response.skins
            .groupingBy { skinTag(it) }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
            .ifEmpty {
                response.skinsSummary?.bySeries
                    ?.filter { it.count > 0 }
                    ?.sortedByDescending { it.count }
                    ?.map { it.name to it.count }
                    .orEmpty()
            }

        val maxCount = max(1, seriesList.maxOfOrNull { it.second } ?: 1).toFloat()
        val pad = 16f
        val gap = 9f
        val cw = (900f - pad * 2f - gap) / 2f
        val ch = 78f

        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.tierCardFill }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = pal.borderSoft
            strokeWidth = 1f
        }
        val idxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 13f
            color = pal.dim
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTf
            textSize = 13f
            color = pal.muted
        }

        seriesList.take(8).forEachIndexed { i, (name, count) ->
            val r = i / 2
            val c = i % 2
            val bx = x0 + pad + c * (cw + gap)
            val by = y0 + 46f + r * (ch + gap)
            val rect = RectF(bx, by, bx + cw, by + ch)
            canvas.drawRoundRect(rect, 10f, 10f, cardFill)
            canvas.drawRoundRect(rect, 10f, 10f, cardStroke)

            canvas.drawText("#${i + 1}", bx + 12f, by + 16f + textBaselineOffset(idxPaint), idxPaint)
            val nameP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = boldTf
                color = pal.ink
            }
            val (fitN, nSize) = fitTextAndSize(nameP, name, 19f, cw - 160f, 13f)
            nameP.textSize = nSize
            canvas.drawText(fitN, bx + 46f, by + 13f + textBaselineOffset(nameP), nameP)
            canvas.drawText("$count skin", bx + 46f, by + 40f + textBaselineOffset(subPaint), subPaint)

            drawMountain(
                canvas,
                RectF(bx + cw - 112f, by + 18f, bx + cw - 14f, by + 60f),
                value = (count / maxCount).coerceIn(0f, 1f),
                seed = i * 1.1f,
                peaks = 4,
                pal = pal,
            )
        }
    }

    private fun drawMountain(
        canvas: Canvas,
        box: RectF,
        value: Float,
        seed: Float = 0f,
        peaks: Int = 5,
        pal: PosterPalette,
    ) {
        val w = box.width()
        val h = box.height()
        if (w <= 4f || h <= 4f) return
        val v = value.coerceIn(0f, 1f)

        val fillPath = Path().apply { moveTo(box.left, box.bottom) }
        val strokePath = Path()
        for (i in 0 until peaks) {
            val t1 = (i + 1).toFloat() / peaks
            val cx = box.left + w * (i + 0.5f) / peaks
            val amp = 0.28f + 0.66f * v
            val hgt = amp * (0.55f + 0.45f * abs(sin(i * 1.9f + seed)))
            val px = cx
            val py = box.bottom - h * hgt
            val ex = box.left + w * t1
            val ey = box.bottom - h * (0.08f + 0.10f * abs(cos(i * 1.3f + seed)))
            fillPath.lineTo(px, py)
            fillPath.lineTo(ex, ey)
            if (i == 0) strokePath.moveTo(px, py) else strokePath.lineTo(px, py)
            strokePath.lineTo(ex, ey)
        }
        fillPath.lineTo(box.right, box.bottom)
        fillPath.close()

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.mountainFill
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.mountainStroke
            style = Paint.Style.STROKE
            strokeWidth = 2f
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(strokePath, strokePaint)
    }

    private fun drawSkinCard(
        canvas: Canvas,
        x: Int,
        y: Int,
        w: Int,
        h: Int,
        art: Bitmap?,
        pal: PosterPalette,
    ) {
        val radius = 12f
        val rect = RectF(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat())
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.card }
        canvas.drawRoundRect(rect, radius, radius, cardPaint)

        if (art != null) {
            // Splash art is wide: zoom into head/torso so skin cards match the old close-up cards.
            val cropped = if (art.width > art.height * 1.2f) {
                coverBitmap(art, w, h, zoom = 1.5f, focusY = 0.26f)
            } else {
                coverBitmap(art, w, h)
            }
            drawRoundedBitmap(canvas, cropped, x.toFloat(), y.toFloat(), w.toFloat(), h.toFloat(), radius)
            cropped.recycle()
        } else {
            val grad = gradientBitmap(w, h, pal.cardFallbackTop, pal.cardFallbackBot)
            drawRoundedBitmap(canvas, grad, x.toFloat(), y.toFloat(), w.toFloat(), h.toFloat(), radius)
            grad.recycle()
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = pal.border
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
    }

    private fun drawCardLabel(
        canvas: Canvas,
        x: Float,
        y: Float,
        maxW: Float,
        skin: SkinItem,
        boldTf: Typeface,
        regTf: Typeface,
        nameSize: Float,
        heroSize: Float,
        lineH: Float,
        pal: PosterPalette,
    ) {
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = nameSize
            color = pal.ink
        }
        val lines = wrapLines(namePaint, skin.name.ifBlank { "-" }, maxW, maxLines = 2).first
        val block = lines.size * lineH
        var ty = y + max(0f, 2f * lineH - block)
        lines.forEach { ln ->
            canvas.drawText(clipText(namePaint, ln, maxW), x, ty + textBaselineOffset(namePaint), namePaint)
            ty += lineH
        }
        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regTf
            textSize = heroSize
            color = pal.heroLabelInk
        }
        canvas.drawText(
            clipText(heroPaint, skin.hero, maxW),
            x,
            y + 2f * lineH + 5f + textBaselineOffset(heroPaint),
            heroPaint,
        )
    }

    private fun drawPanel(canvas: Canvas, rect: RectF, radius: Float, pal: PosterPalette) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.panel }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = pal.border
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, radius, radius, fill)
        canvas.drawRoundRect(rect, radius, radius, stroke)
    }

    private fun drawRoundedBitmap(
        canvas: Canvas,
        bmp: Bitmap,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        radius: Float,
    ) {
        val save = canvas.save()
        val path = Path().apply { addRoundRect(RectF(x, y, x + w, y + h), radius, radius, Path.Direction.CW) }
        canvas.clipPath(path)
        canvas.drawBitmap(bmp, null, RectF(x, y, x + w, y + h), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        canvas.restoreToCount(save)
    }

    private fun drawSpaced(canvas: Canvas, startX: Float, topY: Float, text: String, paint: Paint, gap: Float): Float {
        var x = startX
        val base = topY + textBaselineOffset(paint)
        for (ch in text) {
            val s = ch.toString()
            canvas.drawText(s, x, base, paint)
            x += paint.measureText(s) + gap
        }
        return x
    }

    private fun spacedWidth(text: String, paint: Paint, gap: Float): Float {
        var total = 0f
        for (ch in text) total += paint.measureText(ch.toString())
        return total + gap * max(0, text.length - 1)
    }

    private fun textBaselineOffset(paint: Paint): Float = -paint.fontMetrics.ascent

    private fun fitTextAndSize(paint: Paint, text: String, startSize: Float, maxW: Float, minSize: Float): Pair<String, Float> {
        var s = startSize
        while (s >= minSize) {
            paint.textSize = s
            if (paint.measureText(text) <= maxW) return text to s
            s -= 1f
        }
        paint.textSize = minSize
        return clipText(paint, text, maxW) to minSize
    }

    private fun clipText(paint: Paint, text: String, maxW: Float): String {
        if (paint.measureText(text) <= maxW) return text
        var cur = text
        while (cur.isNotEmpty() && paint.measureText("$cur…") > maxW) {
            cur = cur.dropLast(1)
        }
        return if (cur.isEmpty()) "" else "$cur…"
    }

    private fun nameFits(probe: Paint, text: String, size: Float, maxW: Float): Boolean {
        probe.textSize = size
        val (lines, cut) = wrapLines(probe, text, maxW, maxLines = 2)
        return !cut && lines.size <= 2
    }

    private fun wrapLines(paint: Paint, text: String, maxW: Float, maxLines: Int = 2): Pair<List<String>, Boolean> {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return listOf("-") to false
        val lines = mutableListOf<String>()
        var cur = ""
        var i = 0
        while (i < words.size) {
            val w = words[i]
            val trial = if (cur.isEmpty()) w else "$cur $w"
            if (paint.measureText(trial) <= maxW || cur.isEmpty()) {
                cur = trial
                i++
                continue
            }
            lines.add(cur)
            cur = ""
            if (lines.size == maxLines - 1) {
                val rest = words.subList(i, words.size).joinToString(" ")
                val tail = clipText(paint, rest, maxW)
                lines.add(tail)
                return lines to (tail != rest)
            }
        }
        if (cur.isNotEmpty()) lines.add(cur)
        return lines to false
    }

    private fun pickColumns(n: Int): Int {
        if (n <= 4) return max(1, n)
        var bestScore = Double.MAX_VALUE
        var bestCols = 6
        for (cols in 6..10) {
            val rows = ceil(n.toDouble() / cols).toInt()
            val empty = cols * rows - n
            val score = empty * 3.0 + rows * 0.35 + abs(cols - 7.5) * 0.8
            if (score < bestScore) {
                bestScore = score
                bestCols = cols
            }
        }
        return bestCols
    }

    /**
     * Port of poster.py cover() + focus_x() head/detail-biased crop.
     */
    private fun coverBitmap(src: Bitmap, targetW: Int, targetH: Int, zoom: Float = 1f, focusY: Float = 0.5f): Bitmap {
        val ratio = max(targetW.toFloat() / src.width, targetH.toFloat() / src.height) * zoom.coerceAtLeast(1f)
        val nw = max(targetW, (src.width * ratio + 0.5f).toInt())
        val nh = max(targetH, (src.height * ratio + 0.5f).toInt())
        val scaled = Bitmap.createScaledBitmap(src, nw, nh, true)
        val cropX = if (nw > targetW + 6) focusX(scaled, targetW) else (nw - targetW) / 2
        val cropY = if (nh > targetH + 6) {
            ((nh - targetH) * focusY.coerceIn(0f, 1f)).toInt()
        } else {
            (nh - targetH) / 2
        }
        val out = Bitmap.createBitmap(
            scaled,
            cropX.coerceIn(0, max(0, nw - targetW)),
            cropY.coerceIn(0, max(0, nh - targetH)),
            targetW,
            targetH,
        )
        if (scaled != src && scaled != out) scaled.recycle()
        return out
    }

    private fun focusX(im: Bitmap, targetW: Int): Int {
        val nw = im.width
        val nh = im.height
        val span = nw - targetW
        if (span <= 0) return 0
        val k = max(24, min(96, nw / 8))
        val th = max(8, k * nh / max(1, nw))
        val topCropH = max(1, (nh * 0.72f).toInt())
        val topCrop = Bitmap.createBitmap(im, 0, 0, nw, topCropH)
        val small = Bitmap.createScaledBitmap(topCrop, k, th, true)
        if (topCrop != im) topCrop.recycle()

        val pixels = IntArray(k * th)
        small.getPixels(pixels, 0, k, 0, 0, k, th)
        small.recycle()

        val lum = FloatArray(k * th) { idx ->
            val p = pixels[idx]
            0.299f * Color.red(p) + 0.587f * Color.green(p) + 0.114f * Color.blue(p)
        }
        val col = FloatArray(k)
        for (yy in 1 until th) {
            val wy = 1f + (1f - yy.toFloat() / th) * 1.4f
            val rowOff = yy * k
            val prevOff = (yy - 1) * k
            for (xx in 1 until k) {
                val d = abs(lum[rowOff + xx] - lum[rowOff + xx - 1]) +
                    abs(lum[rowOff + xx] - lum[prevOff + xx])
                col[xx] += d * wy
            }
        }
        val win = max(1, (targetW * k.toFloat() / nw).roundToInt()).coerceAtMost(k)
        val cx = k / 2.0
        val sigma = max(1.0, k * 0.42)
        val count = max(1, k - win)
        var acc = 0.0
        for (i in 0 until win) acc += col[i]
        var best = 0
        var bestScore = acc * exp(-(((win / 2.0) - cx) / sigma).let { it * it })
        for (i in 1 until count) {
            acc += col[i + win - 1] - col[i - 1]
            val prior = exp(-(((i + win / 2.0) - cx) / sigma).let { it * it })
            val score = acc * prior
            if (score > bestScore) {
                bestScore = score
                best = i
            }
        }
        val center = best + win / 2.0
        return (center * nw / k - targetW / 2.0).roundToInt().coerceIn(0, span)
    }

    private fun gradientBitmap(w: Int, h: Int, top: Int, bot: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, h.toFloat(), top, bot, Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return bmp
    }

    private fun satBrightMatrix(sat: Float, bright: Float): ColorMatrix {
        val cm = ColorMatrix().apply { setSaturation(sat) }
        val bm = ColorMatrix(
            floatArrayOf(
                bright, 0f, 0f, 0f, 0f,
                0f, bright, 0f, 0f, 0f,
                0f, 0f, bright, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        cm.postConcat(bm)
        return cm
    }

    private fun fastBlur(src: Bitmap, radius: Int): Bitmap {
        val w = src.width
        val h = src.height
        val pix = IntArray(w * h)
        src.getPixels(pix, 0, w, 0, 0, w, h)
        val out = IntArray(w * h)
        val r = radius.coerceIn(1, 16)
        // Two-pass horizontal + vertical box blur approximating Gaussian
        for (pass in 0 until 2) {
            val input = if (pass == 0) pix else out.copyOf()
            for (y in 0 until h) {
                var sr = 0
                var sg = 0
                var sb = 0
                var cnt = 0
                val rowOff = y * w
                for (dx in -r..r) {
                    val xx = dx.coerceIn(0, w - 1)
                    val p = input[rowOff + xx]
                    sr += Color.red(p)
                    sg += Color.green(p)
                    sb += Color.blue(p)
                    cnt++
                }
                for (x in 0 until w) {
                    out[rowOff + x] = Color.rgb(sr / cnt, sg / cnt, sb / cnt)
                    val removeX = (x - r).coerceIn(0, w - 1)
                    val addX = (x + r + 1).coerceIn(0, w - 1)
                    val pr = input[rowOff + removeX]
                    val pa = input[rowOff + addX]
                    sr += Color.red(pa) - Color.red(pr)
                    sg += Color.green(pa) - Color.green(pr)
                    sb += Color.blue(pa) - Color.blue(pr)
                }
            }
            val tmp = out.copyOf()
            for (x in 0 until w) {
                var sr = 0
                var sg = 0
                var sb = 0
                var cnt = 0
                for (dy in -r..r) {
                    val yy = dy.coerceIn(0, h - 1)
                    val p = tmp[yy * w + x]
                    sr += Color.red(p)
                    sg += Color.green(p)
                    sb += Color.blue(p)
                    cnt++
                }
                for (y in 0 until h) {
                    out[y * w + x] = Color.rgb(sr / cnt, sg / cnt, sb / cnt)
                    val removeY = (y - r).coerceIn(0, h - 1)
                    val addY = (y + r + 1).coerceIn(0, h - 1)
                    val pr = tmp[removeY * w + x]
                    val pa = tmp[addY * w + x]
                    sr += Color.red(pa) - Color.red(pr)
                    sg += Color.green(pa) - Color.green(pr)
                    sb += Color.blue(pa) - Color.blue(pr)
                }
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    private suspend fun fetchBitmap(context: Context, url: String, maxDim: Int): Bitmap? {
        return try {
            val req = ImageRequest.Builder(context)
                .data(url)
                .size(maxDim)
                .allowHardware(false)
                .build()
            val result = context.imageLoader.execute(req)
            if (result is SuccessResult) {
                (result.drawable as? BitmapDrawable)?.bitmap
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun formatDots(value: Int): String {
        val raw = value.toString()
        val sb = StringBuilder()
        var count = 0
        for (i in raw.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0 && raw[i] != '-') sb.append('.')
            sb.append(raw[i])
            count++
        }
        return sb.reverse().toString()
    }

    private data class StatBox(val label: String, val value: String, val note: String?)

    private data class GridGeom(
        val cw: Int,
        val ch: Int,
        val rows: Int,
        val nameSize: Float,
        val heroSize: Float,
        val labelH: Int,
        val total: Int,
        val lineH: Float,
    )
}
