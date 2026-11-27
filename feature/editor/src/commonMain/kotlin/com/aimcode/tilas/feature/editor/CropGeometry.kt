package com.aimcode.tilas.feature.editor

import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PointF
import kotlin.math.hypot
import kotlin.math.max

/**
 * Konversi titik crop antara koordinat gambar asli (yang disimpan) dan koordinat tampilan
 * (gambar asli yang diputar [rotation] derajat searah jarum jam). Semua nilai relatif 0..1.
 */
internal object CropGeometry {
    val FULL: List<PointF> = listOf(PointF(0f, 0f), PointF(1f, 0f), PointF(1f, 1f), PointF(0f, 1f))

    fun toDisplay(point: PointF, rotation: Int): PointF = when (normalize(rotation)) {
        90 -> PointF(1f - point.y, point.x)
        180 -> PointF(1f - point.x, 1f - point.y)
        270 -> PointF(point.y, 1f - point.x)
        else -> point
    }

    fun toOriginal(point: PointF, rotation: Int): PointF = when (normalize(rotation)) {
        90 -> PointF(point.y, 1f - point.x)
        180 -> PointF(1f - point.x, 1f - point.y)
        270 -> PointF(1f - point.y, point.x)
        else -> point
    }

    fun corners(quad: CropQuad?): List<PointF> = quad?.let { listOf(it.tl, it.tr, it.br, it.bl) } ?: FULL

    fun quad(corners: List<PointF>): CropQuad = CropQuad(corners[0], corners[1], corners[2], corners[3])

    /** Rasio lebar/tinggi gambar asli setelah diputar. */
    fun displayAspect(widthPx: Int, heightPx: Int, rotation: Int): Float {
        if (widthPx <= 0 || heightPx <= 0) return 0f
        return if (normalize(rotation) % 180 == 0) widthPx.toFloat() / heightPx else heightPx.toFloat() / widthPx
    }

    /**
     * Rasio lebar/tinggi gambar proses (`_proc`): area crop diluruskan (sisi terpanjang tiap pasangan, sama dengan
     * `ImageTransforms.outputSize`), kartu dikunci ke ID-1, lalu diputar.
     */
    fun processedAspect(page: Page, lockCard: Boolean): Float {
        if (page.widthPx <= 0 || page.heightPx <= 0) return 0f
        val quad = page.crop ?: return displayAspect(page.widthPx, page.heightPx, page.rotation)
        fun len(a: PointF, b: PointF) = hypot(((a.x - b.x) * page.widthPx).toDouble(), ((a.y - b.y) * page.heightPx).toDouble())
        var w = max(len(quad.tl, quad.tr), len(quad.bl, quad.br))
        var h = max(len(quad.tl, quad.bl), len(quad.tr, quad.br))
        if (w <= 0.0 || h <= 0.0) return 0f
        if (lockCard) {
            if (w >= h) h = w / ID1_RATIO else w = h / ID1_RATIO
        }
        val aspect = (w / h).toFloat()
        return if (normalize(page.rotation) % 180 == 0) aspect else 1f / aspect
    }

    /** Rasio kartu ID-1 (85,6 × 54 mm), sama dengan `core:storage`. */
    private const val ID1_RATIO = 85.6 / 54.0

    private fun normalize(rotation: Int) = ((rotation % 360) + 360) % 360
}
