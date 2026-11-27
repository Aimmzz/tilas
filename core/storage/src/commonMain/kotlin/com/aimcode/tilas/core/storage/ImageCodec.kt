package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.storage.export.WatermarkSpec
import okio.Path

/** Ukuran gambar dalam piksel, sesudah orientasi EXIF diterapkan. */
public data class ImageSize(val width: Int, val height: Int)

public enum class EncodedImageType { JPEG, PNG }

/** Hasil encode di memori. */
/**
 * Satu kartu di lembar gambar: [source] digambar di kotak piksel ([left], [top], [width], [height]), lalu
 * [watermark] (sudah dalam piksel kotak itu; `null` = tanpa watermark).
 */
public class SheetCard(
    public val source: Path,
    public val left: Int,
    public val top: Int,
    public val width: Int,
    public val height: Int,
    public val watermark: WatermarkSpec?,
)

public class EncodedImage(public val bytes: ByteArray, public val width: Int, public val height: Int)

/**
 * Baca/tulis file gambar (SPEC §7.4). Semua fungsi blocking dan boleh melempar exception:
 * panggil dari `DispatcherProvider.default` dan bungkus hasilnya.
 */
public interface ImageCodec {
    /** Salin byte dari URI platform (`content://`, `file://`) ke [target] apa adanya. */
    public fun copyFromUri(uri: String, target: Path)

    /** Ukuran [path] sesudah orientasi EXIF. */
    public fun readSize(path: Path): ImageSize

    /**
     * Decode [source], putar sesuai EXIF, perkecil sampai sisi panjang ≤ [maxLongSide] (tidak pernah diperbesar),
     * lalu tulis JPEG ke [target]. Mengembalikan ukuran hasil.
     */
    public fun writeScaledJpeg(source: Path, target: Path, maxLongSide: Int, quality: Int): ImageSize

    /** Decode [path] ke piksel, putar sesuai EXIF, perkecil sampai sisi panjang ≤ [maxLongSide]. */
    public fun decode(path: Path, maxLongSide: Int): RgbaImage

    /** Tulis [image] sebagai JPEG. */
    public fun encodeJpeg(image: RgbaImage, target: Path, quality: Int)

    /**
     * Gambar satu halaman untuk export: decode [source], perkecil sampai sisi panjang ≤ [maxLongSide], gambar
     * watermark dari [watermark] (dipanggil dengan ukuran akhir; `null` = tanpa watermark), lalu encode.
     * [quality] hanya untuk JPEG. File [source] tidak pernah diubah.
     */
    public fun renderForExport(
        source: Path,
        maxLongSide: Int,
        type: EncodedImageType,
        quality: Int,
        watermark: (ImageSize) -> WatermarkSpec?,
    ): EncodedImage

    /**
     * Gambar satu lembar kartu (JPG/PNG, SPEC §7.6): kanvas putih berukuran [sheet], tiap [SheetCard] diskalakan
     * tepat ke kotaknya lalu diberi watermark-nya sendiri. File sumber tidak pernah diubah.
     */
    public fun renderCardSheet(
        sheet: ImageSize,
        cards: List<SheetCard>,
        type: EncodedImageType,
        quality: Int,
    ): EncodedImage

    public companion object {
        /** Sisi panjang maksimal gambar proses (`_proc.jpg`). */
        public const val PROCESS_LONG_SIDE: Int = 2480

        /** Sisi panjang thumbnail. */
        public const val THUMB_LONG_SIDE: Int = 256

        /** Kualitas JPEG `_proc.jpg` (setara preset "Asli", SPEC §7.5). */
        public const val PROCESS_QUALITY: Int = 92
        public const val THUMB_QUALITY: Int = 80
    }
}

/** Faktor `inSampleSize` (pangkat 2) terbesar yang sisi panjangnya masih ≥ [maxLongSide]. */
public fun sampleSizeFor(width: Int, height: Int, maxLongSide: Int): Int {
    val longSide = maxOf(width, height)
    var sample = 1
    while (longSide / (sample * 2) >= maxLongSide) sample *= 2
    return sample
}

/** Ukuran setelah diperkecil supaya sisi panjang ≤ [maxLongSide], rasio dijaga, tidak diperbesar. */
public fun scaledSize(width: Int, height: Int, maxLongSide: Int): ImageSize {
    val longSide = maxOf(width, height)
    if (longSide <= maxLongSide || longSide == 0) return ImageSize(width, height)
    val scale = maxLongSide.toDouble() / longSide
    return ImageSize(
        width = (width * scale).toInt().coerceAtLeast(1),
        height = (height * scale).toInt().coerceAtLeast(1),
    )
}
