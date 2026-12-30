package com.example.ui.card

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.FortuneCardModel
import com.example.domain.OracleCatalog
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

object FortuneCardRenderer {

    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1440

    fun exportToShareUri(
        context: Context,
        card: FortuneCardModel,
        language: AppLanguage,
        rankLabel: String? = null
    ): Result<Uri> = runCatching {
        val bitmap = renderCardBitmap(context, card, language, rankLabel)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "oracle_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
        }
        bitmap.recycle()
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun renderCardBitmap(
        context: Context,
        card: FortuneCardModel,
        language: AppLanguage,
        rankLabel: String?
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val theme = card.cardTheme

        val bgArgb = theme.backgroundColor.toArgb()
        val secondaryBgArgb = theme.secondaryBgColor.toArgb()
        val textArgb = theme.textColor.toArgb()
        val accentArgb = theme.accentColor.toArgb()
        val mutedArgb = theme.mutedTextColor.toArgb()

        // 1. Base background (artwork drawable or procedural velvet radial)
        canvas.drawColor(bgArgb)
        val drawableRes = theme.backgroundDrawableRes
        if (drawableRes != null) {
            val rawBg = BitmapFactory.decodeResource(context.resources, drawableRes)
            if (rawBg != null) {
                val src = Rect(0, 0, rawBg.width, rawBg.height)
                val dst = computeCenterCropRect(rawBg.width, rawBg.height, CARD_WIDTH, CARD_HEIGHT)
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(rawBg, src, dst, bgPaint)
                rawBg.recycle()
            }
            // Subtle readable center vignette over artwork
            val vignette = Paint().apply {
                shader = RadialGradient(
                    CARD_WIDTH / 2f,
                    CARD_HEIGHT / 2f,
                    CARD_WIDTH * 0.62f,
                    Color.argb(if (theme.isDark) 130 else 105, Color.red(bgArgb), Color.green(bgArgb), Color.blue(bgArgb)),
                    Color.argb(if (theme.isDark) 40 else 18, Color.red(bgArgb), Color.green(bgArgb), Color.blue(bgArgb)),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), vignette)
        } else {
            // Procedural Lunar Amethyst celestial background
            val gradient = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(),
                    secondaryBgArgb, bgArgb, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), gradient)

            val glow = Paint().apply {
                shader = RadialGradient(
                    CARD_WIDTH / 2f, CARD_HEIGHT * 0.42f, 520f,
                    Color.argb(90, Color.red(accentArgb), Color.green(accentArgb), Color.blue(accentArgb)),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), glow)

            val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentArgb
                alpha = 110
            }
            val seedStars = listOf(
                0.15f to 0.14f, 0.84f to 0.13f, 0.22f to 0.26f, 0.78f to 0.23f,
                0.12f to 0.52f, 0.88f to 0.49f, 0.17f to 0.77f, 0.82f to 0.74f,
                0.28f to 0.88f, 0.73f to 0.86f, 0.50f to 0.11f, 0.45f to 0.90f
            )
            seedStars.forEachIndexed { idx, (fx, fy) ->
                val r = if (idx % 3 == 0) 4.2f else 2.5f
                canvas.drawCircle(CARD_WIDTH * fx, CARD_HEIGHT * fy, r, starPaint)
            }
            val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentArgb
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
                alpha = 65
            }
            canvas.drawCircle(CARD_WIDTH / 2f, CARD_HEIGHT / 2f, 380f, arcPaint)
            canvas.drawCircle(CARD_WIDTH / 2f, CARD_HEIGHT / 2f, 430f, arcPaint)
        }

        // 2. Refined double hairline frame (highlighted on EPIC/LEGENDARY)
        val hasRareGlow = card.maxRarity.sortOrder >= 2
        val frameColorArgb = if (hasRareGlow) card.maxRarity.accent.toArgb() else accentArgb
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frameColorArgb
            style = Paint.Style.STROKE
            strokeWidth = if (hasRareGlow) 5f else 2.6f
            alpha = if (hasRareGlow) 225 else (theme.frameAlpha * 255).toInt()
        }
        val outerFrame = RectF(64f, 64f, CARD_WIDTH - 64f, CARD_HEIGHT - 64f)
        canvas.drawRoundRect(outerFrame, 32f, 32f, framePaint)

        val innerFramePaint = Paint(framePaint).apply {
            strokeWidth = 1.4f
            alpha = (theme.frameAlpha * 175).toInt()
        }
        val innerFrame = RectF(82f, 82f, CARD_WIDTH - 82f, CARD_HEIGHT - 82f)
        canvas.drawRoundRect(innerFrame, 24f, 24f, innerFramePaint)

        // Load full-Cyrillic bundled fonts safely
        val serifBase = ResourcesCompat.getFont(context, R.font.lora_regular) ?: Typeface.SERIF
        val sansBase = ResourcesCompat.getFont(context, R.font.inter) ?: Typeface.SANS_SERIF
        val serifSemiBold = Typeface.create(serifBase, Typeface.NORMAL)
        val sansMedium = Typeface.create(sansBase, Typeface.NORMAL)

        // 3. Top Oracle Seal & Star Emblem
        drawStarEmblem(canvas, CARD_WIDTH / 2f, 185f, 30f, frameColorArgb)

        val brandLabel = if (language == AppLanguage.RU) "ОРАКУЛ  ·  ПРЕДСКАЗАНИЕ" else "ORACLE  ·  PROPHECY"
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frameColorArgb
            textSize = 24f
            letterSpacing = 0.24f
            typeface = sansMedium
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(brandLabel, CARD_WIDTH / 2f, 256f, brandPaint)

        // 4. Omen Title (+ combo if active)
        val omenTitle = card.localizedTitle(language).uppercase(Locale.getDefault())
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedArgb
            textSize = 27f
            letterSpacing = 0.14f
            typeface = sansMedium
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(omenTitle, CARD_WIDTH / 2f, 322f, titlePaint)

        card.combo?.let { combo ->
            val comboPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = frameColorArgb
                textSize = 24f
                letterSpacing = 0.08f
                typeface = sansMedium
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("✦ ${combo.localizedTitle(language)}", CARD_WIDTH / 2f, 366f, comboPaint)
        }

        drawDiamondDivider(canvas, CARD_WIDTH / 2f, 404f, 180f, frameColorArgb)

        // 5. Center Prophecy Text (StaticLayout for flawless multiline centering)
        val prophecyText = card.localizedProphecy(language)
        val bodyFontSize = when {
            prophecyText.length > 220 -> 42f
            prophecyText.length > 150 -> 48f
            prophecyText.length > 100 -> 54f
            else -> 60f
        }
        val textWidth = CARD_WIDTH - 240
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textArgb
            textSize = bodyFontSize
            typeface = serifSemiBold
        }
        val staticLayout = StaticLayout.Builder
            .obtain(prophecyText, 0, prophecyText.length, bodyPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.18f)
            .setIncludePad(true)
            .build()

        val textTop = (CARD_HEIGHT / 2f) - (staticLayout.height / 2f) + 12f
        canvas.save()
        canvas.translate((CARD_WIDTH - textWidth) / 2f, textTop)
        staticLayout.draw(canvas)
        canvas.restore()

        // 6. Dedication line (optional)
        var footerCursor = (textTop + staticLayout.height + 54f).coerceAtLeast(CARD_HEIGHT * 0.69f)
        if (card.dedication.isNotBlank()) {
            val dedicationLabel = if (language == AppLanguage.RU) {
                "Для: ${card.dedication}"
            } else {
                "For: ${card.dedication}"
            }
            val dedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentArgb
                textSize = 32f
                typeface = sansMedium
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(dedicationLabel, CARD_WIDTH / 2f, footerCursor, dedPaint)
            footerCursor += 56f
        }

        // 7. Divider + Charms used
        drawDiamondDivider(canvas, CARD_WIDTH / 2f, CARD_HEIGHT - 270f, 140f, accentArgb)

        if (card.showCharms) {
            val charmNames = OracleCatalog.charmsByIds(card.charmIds)
                .joinToString("  ✦  ") { it.localizedName(language) }
            val charmPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedArgb
                textSize = 24f
                letterSpacing = 0.08f
                typeface = sansMedium
            }
            val charmLayout = StaticLayout.Builder
                .obtain(charmNames, 0, charmNames.length, charmPaint, CARD_WIDTH - 220)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(6f, 1.1f)
                .build()
            canvas.save()
            canvas.translate(110f, CARD_HEIGHT - 230f)
            charmLayout.draw(canvas)
            canvas.restore()
        }

        // 8. Rank & Date stamp
        if (card.showDate || !rankLabel.isNullOrBlank()) {
            val locale = if (language == AppLanguage.RU) Locale("ru") else Locale.ENGLISH
            val formattedDate = SimpleDateFormat("d MMMM yyyy", locale).format(Date(card.createdAt)).uppercase(locale)
            val footerLine = buildList {
                if (!rankLabel.isNullOrBlank()) add(rankLabel.uppercase(locale))
                if (card.showDate) add(formattedDate)
            }.joinToString("  ·  ")
            val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedArgb
                alpha = 195
                textSize = 20f
                letterSpacing = 0.14f
                typeface = sansMedium
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(footerLine, CARD_WIDTH / 2f, CARD_HEIGHT - 122f, datePaint)
        }

        return bitmap
    }

    private fun drawStarEmblem(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int) {
        val path = Path()
        val points = 8
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) radius else radius * 0.32f
            val angle = Math.toRadians((i * 180.0 / points) - 90.0)
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        canvas.drawPath(path, paint)
    }

    private fun drawDiamondDivider(canvas: Canvas, cx: Float, cy: Float, halfWidth: Float, color: Int) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = 2f
            alpha = 150
        }
        canvas.drawLine(cx - halfWidth, cy, cx - 22f, cy, linePaint)
        canvas.drawLine(cx + 22f, cy, cx + halfWidth, cy, linePaint)

        val diamond = Path().apply {
            moveTo(cx, cy - 9f)
            lineTo(cx + 9f, cy)
            lineTo(cx, cy + 9f)
            lineTo(cx - 9f, cy)
            close()
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        canvas.drawPath(diamond, fillPaint)
    }

    private fun computeCenterCropRect(srcW: Int, srcH: Int, dstW: Int, dstH: Int): RectF {
        val srcAspect = srcW.toFloat() / srcH.toFloat()
        val dstAspect = dstW.toFloat() / dstH.toFloat()
        return if (srcAspect > dstAspect) {
            val scaledW = dstH * srcAspect
            val left = (dstW - scaledW) / 2f
            RectF(left, 0f, left + scaledW, dstH.toFloat())
        } else {
            val scaledH = dstW / srcAspect
            val top = (dstH - scaledH) / 2f
            RectF(0f, top, dstW.toFloat(), top + scaledH)
        }
    }
}
