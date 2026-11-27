package com.aimcode.tilas.core.common.card

import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.PointF
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Ukuran kartu ID-1 (KTP, SIM, debit/kredit, NPWP, BPJS) dan aturan crop otomatisnya (SPEC §7.6). */
public object IdCard {
    public const val WIDTH_MM: Float = 85.6f
    public const val HEIGHT_MM: Float = 54f

    /** Lebar / tinggi kartu mendatar, ≈ 1,586. */
    public const val ASPECT_RATIO: Float = WIDTH_MM / HEIGHT_MM

    /** Ukuran gambar sisi kartu setelah crop (≈ 300 dpi). Kartu tegak memakai ukuran yang ditukar. */
    public const val WIDTH_PX: Int = 1012
    public const val HEIGHT_PX: Int = 638

    /** Rasio gambar boleh meleset ±12% dari [ASPECT_RATIO] supaya masih dipotong otomatis. */
    public const val AUTO_CROP_TOLERANCE: Float = 0.12f

    /** Gambar lebih tinggi daripada lebar dianggap kartu tegak. */
    public fun isVertical(width: Int, height: Int): Boolean = height > width

    /** Rasio sisi panjang / sisi pendek dalam toleransi ID-1 (berlaku untuk kartu mendatar maupun tegak). */
    public fun withinTolerance(width: Int, height: Int): Boolean {
        if (width <= 0 || height <= 0) return false
        val ratio = max(width, height).toFloat() / min(width, height)
        return abs(ratio - ASPECT_RATIO) / ASPECT_RATIO <= AUTO_CROP_TOLERANCE
    }

    /**
     * Crop otomatis: kalau rasio [width] × [height] dalam toleransi, potong tengah ke rasio ID-1 tepat.
     * `null` kalau di luar toleransi (deteksi scanner meleset); pengguna memotong manual.
     */
    public fun autoCrop(width: Int, height: Int): CropQuad? =
        if (withinTolerance(width, height)) centeredFrame(width, height) else null

    /** Persegi panjang rasio ID-1 terbesar di tengah gambar, koordinat relatif 0..1. */
    public fun centeredFrame(width: Int, height: Int, vertical: Boolean = isVertical(width, height)): CropQuad {
        val frame = frameAspect(vertical)
        val image = width.toFloat() / height.coerceAtLeast(1)
        val (w, h) = if (image > frame) frame / image to 1f else 1f to image / frame
        return rect(left = (1f - w) / 2f, top = (1f - h) / 2f, width = w, height = h)
    }

    /** Rasio lebar / tinggi bingkai dalam piksel. */
    public fun frameAspect(vertical: Boolean): Float = if (vertical) 1f / ASPECT_RATIO else ASPECT_RATIO

    /** Ukuran piksel hasil crop untuk orientasi [vertical]. */
    public fun outputSize(vertical: Boolean): Pair<Int, Int> =
        if (vertical) HEIGHT_PX to WIDTH_PX else WIDTH_PX to HEIGHT_PX

    /** Quad persegi panjang dari kotak relatif. */
    public fun rect(left: Float, top: Float, width: Float, height: Float): CropQuad = CropQuad(
        tl = PointF(left, top),
        tr = PointF(left + width, top),
        br = PointF(left + width, top + height),
        bl = PointF(left, top + height),
    )
}
