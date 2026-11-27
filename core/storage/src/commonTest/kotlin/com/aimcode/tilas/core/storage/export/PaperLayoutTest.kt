package com.aimcode.tilas.core.storage.export

import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.WatermarkOptions
import com.aimcode.tilas.core.model.WatermarkStyle
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PaperLayoutTest {

    @Test
    fun paperSizesMatchSpecInPoints() {
        assertEquals(SizePt(595f, 842f), PaperLayout.pageSize(PaperSize.A4, 1000, 1400))
        assertEquals(SizePt(609f, 935f), PaperLayout.pageSize(PaperSize.F4, 1000, 1400))
        assertEquals(SizePt(612f, 792f), PaperLayout.pageSize(PaperSize.LETTER, 1000, 1400))
    }

    @Test
    fun wideImageTurnsPageLandscape() {
        assertEquals(SizePt(842f, 595f), PaperLayout.pageSize(PaperSize.A4, 1400, 1000))
        // Persegi tetap portrait.
        assertEquals(SizePt(595f, 842f), PaperLayout.pageSize(PaperSize.A4, 1000, 1000))
    }

    @Test
    fun fitImageKeepsWidthAndFollowsRatio() {
        assertEquals(SizePt(595f, 1190f), PaperLayout.pageSize(PaperSize.FIT_IMAGE, 500, 1000))
        assertEquals(SizePt(595f, 297.5f), PaperLayout.pageSize(PaperSize.FIT_IMAGE, 1000, 500))
    }

    @Test
    fun imageIsCenteredAndKeepsRatio() {
        // Gambar lebih ramping dari A4: penuh tinggi, ada sisa kiri-kanan yang sama.
        val rect = PaperLayout.fit(SizePt(595f, 842f), 500, 1000)
        assertEquals(842f, rect.height)
        assertEquals(421f, rect.width)
        assertEquals(87f, rect.x)
        assertEquals(0f, rect.y)
        // Gambar lebih lebar: penuh lebar, sisa atas-bawah sama.
        val wide = PaperLayout.fit(SizePt(595f, 842f), 1000, 1000)
        assertEquals(595f, wide.width)
        assertEquals((842f - 595f) / 2, wide.y)
    }

    @Test
    fun presetsMatchSpec() {
        assertEquals(listOf(1240, 1754, 2480), Quality.entries.map(ExportPresets::maxLongSide))
        assertEquals(listOf(60, 75, 92), Quality.entries.map(ExportPresets::jpegQuality))
    }

    @Test
    fun watermarkSizesFollowPageWidth() {
        val center = WatermarkLayout.spec(WatermarkOptions("KTP", 0.25f, WatermarkStyle.DIAGONAL_CENTER), pageWidthPt = 595f, pxPerPt = 2f)!!
        assertTrue(abs(center.fontSizePx - 595f * 0.06f * 2f) < 1e-3f)
        assertEquals(0x40141B3D, center.argb) // 0,25 × 255 ≈ 64 = 0x40
        assertEquals(-30f, center.angleDegrees)
        val tiled = WatermarkLayout.spec(WatermarkOptions("KTP", 0.6f, WatermarkStyle.TILED), pageWidthPt = 595f, pxPerPt = 2f)!!
        assertEquals(360f, tiled.spacingPx)
        assertTrue(tiled.fontSizePx < center.fontSizePx)
    }

    @Test
    fun blankWatermarkTextIsNotDrawn() {
        assertNull(WatermarkLayout.spec(WatermarkOptions("   ", 0.25f, WatermarkStyle.TILED), 595f, 1f))
    }
}
