package com.aimcode.tilas.core.storage.export

import com.aimcode.tilas.core.model.WatermarkOptions
import com.aimcode.tilas.core.model.WatermarkStyle

/**
 * Watermark yang siap digambar di atas piksel halaman (SPEC §7.5). Semua ukuran sudah dalam piksel gambar.
 *
 * @property argb warna `#141B3D` dengan alpha dari opacity pilihan.
 * @property fontSizePx ukuran huruf; untuk [WatermarkStyle.DIAGONAL_CENTER] boleh diperkecil platform kalau teks
 *   lebih panjang dari diagonal gambar.
 * @property spacingPx jarak antar-teks pada [WatermarkStyle.TILED].
 */
public data class WatermarkSpec(
    val text: String,
    val argb: Int,
    val style: WatermarkStyle,
    val fontSizePx: Float,
    val spacingPx: Float,
    val angleDegrees: Float = WatermarkLayout.ANGLE_DEGREES,
)

/** Font watermark (Plus Jakarta Sans Bold), sebagai URI aset platform. `null` = font tebal bawaan sistem. */
public class WatermarkFont(public val uri: String?)

public object WatermarkLayout {
    public const val COLOR_RGB: Int = 0x141B3D
    public const val ANGLE_DEGREES: Float = -30f

    /** DIAGONAL_CENTER: tinggi huruf ≈ 6% lebar halaman. */
    public const val CENTER_SIZE_RATIO: Float = 0.06f

    /** TILED: huruf lebih kecil supaya grid tetap terbaca, ≈ 3,5% lebar halaman. */
    public const val TILED_SIZE_RATIO: Float = 0.035f

    /** TILED: teks berulang tiap ±180 pt. */
    public const val TILE_SPACING_PT: Float = 180f

    /** Lebar acuan untuk export gambar (JPG/PNG): gambar diperlakukan seperti halaman selebar A4. */
    public const val IMAGE_REFERENCE_WIDTH_PT: Float = PaperLayout.FIT_IMAGE_WIDTH

    /**
     * Ubah [options] ke ukuran piksel. [pageWidthPt] = lebar halaman PDF (atau [IMAGE_REFERENCE_WIDTH_PT] untuk
     * gambar), [pxPerPt] = jumlah piksel gambar per point di halaman. Teks kosong → `null` (tidak digambar).
     */
    public fun spec(options: WatermarkOptions, pageWidthPt: Float, pxPerPt: Float): WatermarkSpec? {
        val text = options.text.trim()
        if (text.isEmpty()) return null
        val ratio = if (options.style == WatermarkStyle.TILED) TILED_SIZE_RATIO else CENTER_SIZE_RATIO
        val alpha = (options.opacity.coerceIn(0f, 1f) * 255 + 0.5f).toInt()
        return WatermarkSpec(
            text = text,
            argb = (alpha shl 24) or COLOR_RGB,
            style = options.style,
            fontSizePx = pageWidthPt * ratio * pxPerPt,
            spacingPx = TILE_SPACING_PT * pxPerPt,
        )
    }
}
