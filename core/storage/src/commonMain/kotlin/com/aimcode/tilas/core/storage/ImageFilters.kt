package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.model.PageFilter
import kotlin.math.roundToInt

/**
 * Filter halaman (SPEC §7.4), Kotlin murni. Semua fungsi mengubah [RgbaImage.pixels] di tempat
 * dan mengembalikan gambar yang sama. Alpha selalu dipertahankan.
 */
public object ImageFilters {
    /** Blok minimum dan maksimum. Maksimum 127 supaya jumlah satu baris blok (127 × 255) muat di `Short`. */
    public const val BW_MIN_BLOCK: Int = 31
    public const val BW_MAX_BLOCK: Int = 127

    /** Luminans di bawah ini selalu hitam, supaya area gelap yang lebih besar dari blok tidak berongga. */
    public const val BW_DARK: Int = 80
    public const val BW_OFFSET: Int = 10
    public const val SHARP_CONTRAST: Float = 1.25f
    public const val SHARP_SATURATION: Float = 1.3f
    public const val STRETCH_LOW: Float = 0.01f
    public const val STRETCH_HIGH: Float = 0.99f

    public fun apply(image: RgbaImage, filter: PageFilter): RgbaImage = when (filter) {
        PageFilter.ORIGINAL -> image
        PageFilter.GRAYSCALE -> grayscale(image)
        PageFilter.BLACK_WHITE -> blackWhite(image)
        PageFilter.SHARP -> sharp(image)
    }

    public fun grayscale(image: RgbaImage): RgbaImage {
        val px = image.pixels
        for (i in px.indices) {
            val c = px[i]
            val l = luminance(red(c), green(c), blue(c))
            px[i] = argb(alpha(c), l, l, l)
        }
        return image
    }

    /**
     * Grayscale lalu adaptive threshold: piksel hitam kalau lebih gelap dari rata-rata blok [block]×[block]
     * di sekitarnya dikurangi [offset], atau lebih gelap dari [dark]. Di tepi gambar blok terpotong dan rata-rata
     * memakai piksel yang ada. Blok bawaan mengikuti ukuran gambar ([blockFor]).
     *
     * Rata-rata blok dihitung dengan jumlah geser terpisah (horizontal lalu vertikal). Hasilnya sama dengan
     * integral image, tapi memorinya ±3× lebih kecil dan tidak ada risiko overflow `Int` di halaman 2480 px.
     */
    public fun blackWhite(
        image: RgbaImage,
        block: Int = blockFor(image.width, image.height),
        offset: Int = BW_OFFSET,
        dark: Int = BW_DARK,
    ): RgbaImage {
        require(block > 0 && block % 2 == 1 && block <= BW_MAX_BLOCK) { "Block must be odd and at most $BW_MAX_BLOCK" }
        val w = image.width
        val h = image.height
        val px = image.pixels
        val r = block / 2
        val gray = ByteArray(w * h)
        for (i in px.indices) {
            val c = px[i]
            gray[i] = luminance(red(c), green(c), blue(c)).toByte()
        }
        // Jumlah horizontal per baris (maks 127 × 255 = 32385, muat di Short).
        val rowSums = ShortArray(w * h)
        for (y in 0 until h) {
            val base = y * w
            var sum = 0
            for (x in 0..minOf(r, w - 1)) sum += gray[base + x].toInt() and 0xFF
            for (x in 0 until w) {
                rowSums[base + x] = sum.toShort()
                val add = x + r + 1
                if (add < w) sum += gray[base + add].toInt() and 0xFF
                val remove = x - r
                if (remove >= 0) sum -= gray[base + remove].toInt() and 0xFF
            }
        }
        // Jumlah vertikal geser memakai satu baris akumulator.
        val columns = IntArray(w)
        for (y in 0..minOf(r, h - 1)) {
            val base = y * w
            for (x in 0 until w) columns[x] += rowSums[base + x].toInt()
        }
        for (y in 0 until h) {
            val rows = minOf(y + r, h - 1) - maxOf(y - r, 0) + 1
            val base = y * w
            for (x in 0 until w) {
                val cols = minOf(x + r, w - 1) - maxOf(x - r, 0) + 1
                val g = gray[base + x].toInt() and 0xFF
                // g * count < sum - offset * count  ⇔  g < mean - offset, tanpa pembagian.
                val count = rows * cols
                val v = if (g < dark || g * count < columns[x] - offset * count) 0 else 255
                px[base + x] = argb(alpha(px[base + x]), v, v, v)
            }
            val add = y + r + 1
            if (add < h) {
                val addBase = add * w
                for (x in 0 until w) columns[x] += rowSums[addBase + x].toInt()
            }
            val remove = y - r
            if (remove >= 0) {
                val removeBase = remove * w
                for (x in 0 until w) columns[x] -= rowSums[removeBase + x].toInt()
            }
        }
        return image
    }

    /** Blok ganjil ±1/16 sisi pendek gambar, dibatasi [BW_MIN_BLOCK]..[BW_MAX_BLOCK]. */
    public fun blockFor(width: Int, height: Int): Int {
        val block = (minOf(width, height) / 16).coerceIn(BW_MIN_BLOCK, BW_MAX_BLOCK)
        return if (block % 2 == 0) block - 1 else block
    }

    /** White balance sederhana (stretch histogram per kanal 1%–99%), lalu kontras +25% dan saturasi +30%. */
    public fun sharp(image: RgbaImage): RgbaImage {
        val px = image.pixels
        val lutR = stretchTable(px) { red(it) }
        val lutG = stretchTable(px) { green(it) }
        val lutB = stretchTable(px) { blue(it) }
        val contrast = IntArray(256) { clamp255(((it - 128) * SHARP_CONTRAST + 128).roundToInt()) }
        for (i in px.indices) {
            val c = px[i]
            val r = contrast[lutR[red(c)]]
            val g = contrast[lutG[green(c)]]
            val b = contrast[lutB[blue(c)]]
            val l = luminance(r, g, b)
            px[i] = argb(
                alpha(c),
                clamp255((l + (r - l) * SHARP_SATURATION).roundToInt()),
                clamp255((l + (g - l) * SHARP_SATURATION).roundToInt()),
                clamp255((l + (b - l) * SHARP_SATURATION).roundToInt()),
            )
        }
        return image
    }

    /** Tabel 0..255 yang meregangkan persentil [STRETCH_LOW]–[STRETCH_HIGH] satu kanal ke 0..255. */
    internal inline fun stretchTable(pixels: IntArray, channel: (Int) -> Int): IntArray {
        val histogram = IntArray(256)
        for (c in pixels) histogram[channel(c)]++
        val low = percentile(histogram, pixels.size, STRETCH_LOW)
        val high = percentile(histogram, pixels.size, STRETCH_HIGH)
        if (high <= low) return IntArray(256) { it }
        return IntArray(256) { clamp255(((it - low) * 255f / (high - low)).roundToInt()) }
    }

    private fun percentile(histogram: IntArray, total: Int, fraction: Float): Int {
        val target = (total * fraction).toLong()
        var seen = 0L
        for (value in 0..255) {
            seen += histogram[value]
            if (seen > target) return value
        }
        return 255
    }
}
