package com.aimcode.tilas.core.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import com.aimcode.tilas.core.model.WatermarkStyle
import com.aimcode.tilas.core.storage.export.WatermarkFont
import com.aimcode.tilas.core.storage.export.WatermarkSpec
import kotlin.math.hypot

/** Menggambar watermark langsung ke piksel halaman saat export (SPEC §7.5). */
internal class AndroidWatermarkPainter(private val context: Context, private val font: WatermarkFont) {

    private val typeface: Typeface by lazy { loadTypeface() }

    fun draw(bitmap: Bitmap, spec: WatermarkSpec) {
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = spec.argb
            typeface = this@AndroidWatermarkPainter.typeface
            textSize = spec.fontSizePx
            textAlign = Paint.Align.CENTER
        }
        val centerX = bitmap.width / 2f
        val centerY = bitmap.height / 2f
        val diagonal = hypot(bitmap.width.toFloat(), bitmap.height.toFloat())
        canvas.rotate(spec.angleDegrees, centerX, centerY)
        when (spec.style) {
            WatermarkStyle.DIAGONAL_CENTER -> {
                // Teks panjang diperkecil supaya tetap muat di sepanjang diagonal.
                val maxWidth = diagonal * CENTER_MAX_DIAGONAL_RATIO
                val width = paint.measureText(spec.text)
                if (width > maxWidth) paint.textSize *= maxWidth / width
                canvas.drawText(spec.text, centerX, centerY.baseline(paint), paint)
            }
            WatermarkStyle.TILED -> {
                val stepX = maxOf(spec.spacingPx, paint.measureText(spec.text) + paint.textSize * TILE_GAP_EM)
                val stepY = spec.spacingPx * TILE_ROW_RATIO
                // Kanvas diputar: tutup persegi seluas diagonal supaya sudut gambar tetap kena.
                var row = 0
                var y = centerY - diagonal
                while (y <= centerY + diagonal) {
                    val shift = if (row % 2 == 0) 0f else stepX / 2
                    var x = centerX - diagonal + shift
                    while (x <= centerX + diagonal) {
                        canvas.drawText(spec.text, x, y.baseline(paint), paint)
                        x += stepX
                    }
                    y += stepY
                    row++
                }
            }
        }
    }

    private fun Float.baseline(paint: Paint): Float {
        val metrics = paint.fontMetrics
        return this - (metrics.ascent + metrics.descent) / 2
    }

    private fun loadTypeface(): Typeface {
        val fallback = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val uri = font.uri ?: return fallback
        return runCatching {
            when {
                uri.startsWith(ANDROID_ASSET_PREFIX) -> Typeface.createFromAsset(context.assets, uri.removePrefix(ANDROID_ASSET_PREFIX))
                uri.startsWith(FILE_PREFIX) -> Typeface.createFromFile(uri.removePrefix(FILE_PREFIX))
                else -> Typeface.createFromFile(uri)
            }
        }.getOrDefault(fallback)
    }

    private companion object {
        const val ANDROID_ASSET_PREFIX = "file:///android_asset/"
        const val FILE_PREFIX = "file://"
        const val CENTER_MAX_DIAGONAL_RATIO = 0.85f
        const val TILE_GAP_EM = 2f
        const val TILE_ROW_RATIO = 0.6f
    }
}
