package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.PointF
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImageTransformsTest {

    // 3 × 2:  1 2 3
    //         4 5 6
    private val image = RgbaImage(3, 2, intArrayOf(1, 2, 3, 4, 5, 6))

    @Test
    fun rotate90Clockwise() {
        val r = ImageTransforms.rotate(image, 90)
        assertEquals(2, r.width)
        assertEquals(3, r.height)
        assertContentEquals(intArrayOf(4, 1, 5, 2, 6, 3), r.pixels)
    }

    @Test
    fun rotate180And270() {
        assertContentEquals(intArrayOf(6, 5, 4, 3, 2, 1), ImageTransforms.rotate(image, 180).pixels)
        assertContentEquals(intArrayOf(3, 6, 2, 5, 1, 4), ImageTransforms.rotate(image, 270).pixels)
        assertContentEquals(intArrayOf(3, 6, 2, 5, 1, 4), ImageTransforms.rotate(image, -90).pixels)
    }

    @Test
    fun fourQuarterTurnsRestoreImage() {
        var r = image
        repeat(4) { r = ImageTransforms.rotate(r, 90) }
        assertContentEquals(image.pixels, r.pixels)
    }

    @Test
    fun normalizeRotationWrapsAround() {
        assertEquals(0, normalizeRotation(360))
        assertEquals(270, normalizeRotation(-90))
        assertEquals(90, normalizeRotation(450))
    }

    @Test
    fun homographyMapsUnitSquareCornersToQuad() {
        val quad = listOf(PointF(10f, 20f), PointF(90f, 5f), PointF(100f, 80f), PointF(0f, 70f))
        val h = Homography.unitSquareTo(quad[0], quad[1], quad[2], quad[3])
        val corners = listOf(0f to 0f, 1f to 0f, 1f to 1f, 0f to 1f)
        corners.zip(quad).forEach { (uv, expected) ->
            val p = h.map(uv.first, uv.second)
            assertTrue(abs(p.x - expected.x) < 1e-3 && abs(p.y - expected.y) < 1e-3, "$uv -> $p, expected $expected")
        }
    }

    @Test
    fun fullQuadWarpKeepsImage() {
        val w = 8
        val h = 6
        val source = RgbaImage(w, h, IntArray(w * h) { argb(255, it * 5, 255 - it * 5, it) })
        val full = CropQuad(PointF(0f, 0f), PointF(1f, 0f), PointF(1f, 1f), PointF(0f, 1f))
        val out = ImageTransforms.warpPerspective(source, full)
        assertEquals(w, out.width)
        assertEquals(h, out.height)
        assertContentEquals(source.pixels, out.pixels)
    }

    @Test
    fun warpCropsRightHalf() {
        // Setengah kiri hitam, setengah kanan putih: crop kanan harus putih semua.
        val source = RgbaImage(20, 10, IntArray(200) { if (it % 20 < 10) argb(255, 0, 0, 0) else argb(255, 255, 255, 255) })
        val right = CropQuad(PointF(0.5f, 0f), PointF(1f, 0f), PointF(1f, 1f), PointF(0.5f, 1f))
        val out = ImageTransforms.warpPerspective(source, right)
        assertEquals(10, out.width)
        assertTrue(out.pixels.all { red(it) == 255 })
    }

    @Test
    fun outputSizeHonoursLockedCardRatioAndLimit() {
        val quad = CropQuad(PointF(0f, 0f), PointF(1f, 0f), PointF(1f, 1f), PointF(0f, 1f))
        assertEquals(ImageSize(1000, 631), ImageTransforms.outputSize(quad, 1000, 900, 2480, ID1_ASPECT_RATIO))
        assertEquals(ImageSize(2480, 1240), ImageTransforms.outputSize(quad, 4000, 2000, 2480, null))
    }

    @Test
    fun exactSizeOverridesNaturalSize() {
        val quad = CropQuad(PointF(0f, 0f), PointF(1f, 0f), PointF(1f, 1f), PointF(0f, 1f))
        val big = RgbaImage(40, 30, IntArray(40 * 30) { 7 })
        val out = ImageTransforms.warpPerspective(big, quad, exactSize = ImageSize(101, 64))
        assertEquals(101, out.width)
        assertEquals(64, out.height)
        assertTrue(out.pixels.all { it == 7 })
    }
}
