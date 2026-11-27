package com.aimcode.tilas.feature.editor

import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CropGeometryTest {

    @Test
    fun displayAndOriginalAreInverse() {
        val p = PointF(0.2f, 0.7f)
        listOf(0, 90, 180, 270, -90).forEach { rotation ->
            val back = CropGeometry.toOriginal(CropGeometry.toDisplay(p, rotation), rotation)
            assertTrue(abs(back.x - p.x) < 1e-6f && abs(back.y - p.y) < 1e-6f, "rotation $rotation: $back")
        }
    }

    @Test
    fun quarterTurnMovesTopLeftToTopRight() {
        // Diputar 90° searah jarum jam: pojok kiri atas gambar asli tampil di kanan atas.
        assertEquals(PointF(1f, 0f), CropGeometry.toDisplay(PointF(0f, 0f), 90))
        assertEquals(PointF(0f, 1f), CropGeometry.toDisplay(PointF(0f, 0f), 270))
    }

    @Test
    fun displayAspectSwapsOnQuarterTurns() {
        assertEquals(0.75f, CropGeometry.displayAspect(300, 400, 0))
        assertEquals(400f / 300f, CropGeometry.displayAspect(300, 400, 90))
    }

    @Test
    fun processedAspectFollowsCropRotationAndCardLock() {
        val page = Page("p", "d", 0, "", "", "", PageFilter.ORIGINAL, 0, null, 1000, 2000, )
        val halfWidth = CropQuad(PointF(0f, 0f), PointF(0.5f, 0f), PointF(0.5f, 1f), PointF(0f, 1f))
        assertEquals(0.25f, CropGeometry.processedAspect(page.copy(crop = halfWidth), lockCard = false))
        assertEquals(4f, CropGeometry.processedAspect(page.copy(crop = halfWidth, rotation = 90), lockCard = false))
        val card = CropGeometry.processedAspect(page.copy(crop = CropQuad(PointF(0f, 0f), PointF(1f, 0f), PointF(1f, 0.3f), PointF(0f, 0.3f))), lockCard = true)
        assertTrue(abs(card - 85.6f / 54f) < 1e-3f, "card aspect $card")
    }
}
