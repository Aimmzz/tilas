package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.model.PageFilter
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ImageFiltersTest {

    private fun rgb(r: Int, g: Int, b: Int, a: Int = 255) = argb(a, r, g, b)

    @Test
    fun originalLeavesPixelsUntouched() {
        val image = RgbaImage(2, 1, intArrayOf(rgb(10, 20, 30), rgb(200, 100, 50)))
        val copy = image.pixels.copyOf()
        assertSame(image, ImageFilters.apply(image, PageFilter.ORIGINAL))
        assertContentEquals(copy, image.pixels)
    }

    @Test
    fun grayscaleUsesLuminanceWeightsAndKeepsAlpha() {
        val image = RgbaImage(3, 1, intArrayOf(rgb(255, 0, 0), rgb(0, 255, 0), rgb(0, 0, 255, a = 128)))
        ImageFilters.grayscale(image)
        assertEquals(rgb(76, 76, 76), image[0, 0]) // 0.299 × 255 = 76,2
        assertEquals(rgb(150, 150, 150), image[1, 0]) // 0.587 × 255 = 149,7
        assertEquals(rgb(29, 29, 29, a = 128), image[2, 0]) // 0.114 × 255 = 29,1
    }

    @Test
    fun blackWhiteTurnsTextBlackOnUnevenPaper() {
        // Kertas dengan gradasi cahaya (180 → 250) dan "tulisan" 40 poin lebih gelap di kolom 20..22.
        val w = 64
        val h = 40
        val pixels = IntArray(w * h) { i ->
            val x = i % w
            val paper = 180 + x
            val v = if (x in 20..22) paper - 40 else paper
            rgb(v, v, v)
        }
        val image = ImageFilters.blackWhite(RgbaImage(w, h, pixels))
        for (y in 0 until h) {
            for (x in 0 until w) {
                val expected = if (x in 20..22) 0 else 255
                assertEquals(expected, red(image[x, y]), "pixel ($x, $y)")
            }
        }
    }

    @Test
    fun blackWhiteMatchesBruteForceMean() {
        val w = 45
        val h = 37
        val source = IntArray(w * h) { i -> val v = (i * 37 + (i / w) * 11) % 256; rgb(v, v, v) }
        val image = ImageFilters.blackWhite(RgbaImage(w, h, source.copyOf()), block = 7, offset = 5, dark = 0)
        for (y in 0 until h) for (x in 0 until w) {
            var sum = 0
            var count = 0
            for (yy in maxOf(0, y - 3)..minOf(h - 1, y + 3)) for (xx in maxOf(0, x - 3)..minOf(w - 1, x + 3)) {
                sum += red(source[yy * w + xx]); count++
            }
            val g = red(source[y * w + x])
            val expected = if (g * count < sum - 5 * count) 0 else 255
            assertEquals(expected, red(image[x, y]), "pixel ($x, $y)")
        }
    }

    @Test
    fun blackWhiteKeepsLargeDarkAreasSolid() {
        // Blok gelap 40×40 di tengah kertas putih: bagian dalamnya lebih besar dari blok 31, tapi tetap hitam.
        val w = 120
        val h = 120
        val pixels = IntArray(w * h) { i -> if (i % w in 40..79 && i / w in 40..79) rgb(30, 30, 30) else rgb(245, 245, 245) }
        val image = ImageFilters.blackWhite(RgbaImage(w, h, pixels))
        assertEquals(0, red(image[60, 60]))
        assertEquals(255, red(image[10, 10]))
    }

    @Test
    fun blackWhiteBlockFollowsImageSize() {
        assertEquals(31, ImageFilters.blockFor(400, 300))
        assertEquals(109, ImageFilters.blockFor(1754, 2480))
        assertEquals(127, ImageFilters.blockFor(4000, 3000))
    }

    @Test
    fun sharpStretchesDullImageToFullRange() {
        // Gambar kusam 100..150 setelah stretch harus memakai hampir seluruh rentang 0..255.
        val pixels = IntArray(51 * 4) { i -> val v = 100 + i % 51; rgb(v, v, v) }
        val image = ImageFilters.sharp(RgbaImage(51, 4, pixels))
        val values = image.pixels.map { red(it) }
        assertEquals(0, values.min())
        assertEquals(255, values.max())
        assertTrue(image.pixels.all { red(it) == green(it) && green(it) == blue(it) }, "gray stays gray")
    }

    @Test
    fun sharpBoostsSaturation() {
        val pixels = IntArray(100) { i -> if (i < 50) rgb(40, 40, 40) else rgb(220, 220, 220) }
        pixels[10] = rgb(160, 120, 120)
        val image = ImageFilters.sharp(RgbaImage(10, 10, pixels))
        val c = image.pixels[10]
        assertTrue(red(c) - green(c) > 40, "reddish pixel gets more saturated, was ${red(c)}/${green(c)}")
    }
}
