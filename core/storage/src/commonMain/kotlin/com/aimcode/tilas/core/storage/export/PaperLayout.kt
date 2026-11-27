package com.aimcode.tilas.core.storage.export

import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.storage.ImageCodec

/** Ukuran dalam point PDF (1 pt = 1/72 inci). */
public data class SizePt(val width: Float, val height: Float)

/** Persegi dalam point, origin kiri bawah (koordinat PDF). */
public data class RectPt(val x: Float, val y: Float, val width: Float, val height: Float)

/** Ukuran kertas dan penempatan gambar (SPEC §7.5). */
public object PaperLayout {
    public val A4: SizePt = SizePt(595f, 842f)
    public val F4: SizePt = SizePt(609f, 935f)
    public val LETTER: SizePt = SizePt(612f, 792f)

    /** Lebar halaman untuk "Ikuti gambar"; tingginya mengikuti rasio gambar. */
    public const val FIT_IMAGE_WIDTH: Float = 595f

    /**
     * Ukuran halaman untuk gambar [imageWidth]×[imageHeight]. Kertas tetap diputar landscape kalau gambarnya
     * melebar (orientasi otomatis). "Ikuti gambar" selalu 595 pt lebarnya.
     */
    public fun pageSize(paper: PaperSize, imageWidth: Int, imageHeight: Int): SizePt {
        require(imageWidth > 0 && imageHeight > 0) { "Image must not be empty" }
        val portrait = when (paper) {
            PaperSize.A4 -> A4
            PaperSize.F4 -> F4
            PaperSize.LETTER -> LETTER
            PaperSize.FIT_IMAGE -> return SizePt(FIT_IMAGE_WIDTH, FIT_IMAGE_WIDTH * imageHeight / imageWidth)
        }
        return if (imageWidth > imageHeight) SizePt(portrait.height, portrait.width) else portrait
    }

    /** Gambar diletakkan fit di tengah halaman, rasio dijaga, tanpa margin tambahan. */
    public fun fit(page: SizePt, imageWidth: Int, imageHeight: Int): RectPt {
        require(imageWidth > 0 && imageHeight > 0) { "Image must not be empty" }
        val scale = minOf(page.width / imageWidth, page.height / imageHeight)
        val width = imageWidth * scale
        val height = imageHeight * scale
        return RectPt((page.width - width) / 2, (page.height - height) / 2, width, height)
    }
}

/** Preset kompresi export (SPEC §7.5). */
public object ExportPresets {
    /** Overhead struktur PDF di atas total byte JPEG, untuk estimasi ukuran. */
    public const val PDF_OVERHEAD: Double = 1.02

    public fun maxLongSide(quality: Quality): Int = when (quality) {
        Quality.SMALL -> 1240
        Quality.MEDIUM -> 1754
        Quality.ORIGINAL -> ImageCodec.PROCESS_LONG_SIDE
    }

    public fun jpegQuality(quality: Quality): Int = when (quality) {
        Quality.SMALL -> 60
        Quality.MEDIUM -> 75
        Quality.ORIGINAL -> ImageCodec.PROCESS_QUALITY
    }
}
