package com.aimcode.tilas.core.common.card

import com.aimcode.tilas.core.model.CardLayout
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IdCardTest {

    @Test
    fun toleranceIsTwelvePercentBothOrientations() {
        assertTrue(IdCard.withinTolerance(1586, 1000))
        assertTrue(IdCard.withinTolerance(1000, 1586))
        // Batas: 1,586 × 1,12 ≈ 1,776 dan × 0,88 ≈ 1,396.
        assertTrue(IdCard.withinTolerance(1770, 1000))
        assertTrue(IdCard.withinTolerance(1400, 1000))
        assertFalse(IdCard.withinTolerance(1790, 1000))
        assertFalse(IdCard.withinTolerance(1380, 1000))
        assertFalse(IdCard.withinTolerance(1000, 1000))
        assertFalse(IdCard.withinTolerance(0, 1000))
    }

    @Test
    fun autoCropTrimsWideImageToExactRatio() {
        val quad = assertNotNull(IdCard.autoCrop(1700, 1000))
        val widthPx = (quad.tr.x - quad.tl.x) * 1700
        val heightPx = (quad.bl.y - quad.tl.y) * 1000
        assertClose(IdCard.ASPECT_RATIO, widthPx / heightPx)
        assertClose(0f, quad.tl.y)
        assertClose(1f - quad.tr.x, quad.tl.x) // di tengah
    }

    @Test
    fun autoCropTrimsTallLandscapeImageVertically() {
        val quad = assertNotNull(IdCard.autoCrop(1450, 1000))
        assertClose(0f, quad.tl.x)
        assertClose(1f, quad.tr.x)
        val heightPx = (quad.bl.y - quad.tl.y) * 1000
        assertClose(IdCard.ASPECT_RATIO, 1450 / heightPx)
    }

    @Test
    fun verticalCardKeepsVerticalFrame() {
        val quad = assertNotNull(IdCard.autoCrop(1000, 1650))
        val widthPx = (quad.tr.x - quad.tl.x) * 1000
        val heightPx = (quad.bl.y - quad.tl.y) * 1650
        assertClose(1f / IdCard.ASPECT_RATIO, widthPx / heightPx)
        assertEquals(638 to 1012, IdCard.outputSize(vertical = true))
    }

    @Test
    fun outOfToleranceNeedsManualCrop() {
        assertNull(IdCard.autoCrop(1000, 1000))
        assertNull(IdCard.autoCrop(3000, 1000))
    }

    @Test
    fun stackedSheetMatchesSpec() {
        val rects = CardSheetLayout.place(CardLayout.STACKED, listOf(false, false))
        assertEquals(2, rects.size)
        val (front, back) = rects
        assertClose(242.65f, front.width, 0.05f)
        assertClose(153.07f, front.height, 0.05f)
        assertClose((595f - front.width) / 2f, front.left)
        assertClose(CardSheetLayout.mmToPt(25f), front.top)
        assertClose(CardSheetLayout.mmToPt(10f), back.top - (front.top + front.height))
        assertClose(front.left, back.left)
    }

    @Test
    fun sideBySideSheetIsCenteredWithGap() {
        val (left, right) = CardSheetLayout.place(CardLayout.SIDE_BY_SIDE, listOf(false, false))
        assertClose(CardSheetLayout.mmToPt(8f), right.left - (left.left + left.width))
        assertClose(595f - (right.left + right.width), left.left)
        assertClose(left.top, right.top)
    }

    @Test
    fun singleSideIsCenteredAtTop() {
        val only = CardSheetLayout.place(CardLayout.SIDE_BY_SIDE, listOf(true)).single()
        assertClose(153.07f, only.width, 0.05f)
        assertClose((595f - only.width) / 2f, only.left)
    }

    private fun assertClose(expected: Float, actual: Float, epsilon: Float = 0.01f) {
        assertTrue(abs(expected - actual) <= epsilon, "expected $expected but was $actual")
    }
}
