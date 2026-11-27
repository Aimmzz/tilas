package com.aimcode.tilas.feature.scan.card

import com.aimcode.tilas.core.common.card.IdCard
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CardFrameGeometryTest {

    private val width = 2000
    private val height = 1500

    private fun ratio(frame: CardFrame) = (frame.width * width) / (frame.height * height)

    @Test
    fun initialFrameIsCenteredWithCardRatio() {
        val frame = CardFrameGeometry.initial(width, height, vertical = false, existing = null)
        assertClose(IdCard.ASPECT_RATIO, ratio(frame))
        assertClose(1f - frame.right, frame.left)
        assertClose(1f - frame.bottom, frame.top)
        assertFalse(CardFrameGeometry.isVertical(frame, width, height))
    }

    @Test
    fun moveStaysInsideImage() {
        val frame = CardFrameGeometry.initial(width, height, vertical = false, existing = null)
        val moved = CardFrameGeometry.move(frame, dx = 5f, dy = -5f)
        assertClose(1f, moved.right)
        assertClose(0f, moved.top)
        assertClose(frame.width, moved.width)
    }

    @Test
    fun resizeKeepsRatioAndAnchorsOppositeCorner() {
        val frame = CardFrameGeometry.initial(width, height, vertical = false, existing = null)
        val bigger = CardFrameGeometry.resize(frame, CardFrameGeometry.BOTTOM_RIGHT, 0.05f, 0.05f, width, height, vertical = false)
        assertTrue(bigger.width > frame.width)
        assertClose(IdCard.ASPECT_RATIO, ratio(bigger))
        assertClose(frame.left, bigger.left)
        assertClose(frame.top, bigger.top)

        val smaller = CardFrameGeometry.resize(frame, CardFrameGeometry.TOP_LEFT, 0.05f, 0.05f, width, height, vertical = false)
        assertTrue(smaller.width < frame.width)
        assertClose(frame.right, smaller.right)
        assertClose(frame.bottom, smaller.bottom)
        assertClose(IdCard.ASPECT_RATIO, ratio(smaller))
    }

    @Test
    fun resizeIsClampedToImageAndMinimum() {
        val frame = CardFrameGeometry.initial(width, height, vertical = false, existing = null)
        val huge = CardFrameGeometry.resize(frame, CardFrameGeometry.BOTTOM_RIGHT, 3f, 3f, width, height, vertical = false)
        assertTrue(huge.right <= 1f + EPS && huge.bottom <= 1f + EPS)
        assertClose(IdCard.ASPECT_RATIO, ratio(huge))

        val tiny = CardFrameGeometry.resize(frame, CardFrameGeometry.BOTTOM_RIGHT, -3f, -3f, width, height, vertical = false)
        assertTrue(tiny.width > 0.05f)
        assertClose(IdCard.ASPECT_RATIO, ratio(tiny))
    }

    @Test
    fun rotateSwitchesOrientation() {
        val vertical = CardFrameGeometry.rotate(width, height, vertical = false)
        assertTrue(CardFrameGeometry.isVertical(vertical, width, height))
        assertClose(1f / IdCard.ASPECT_RATIO, ratio(vertical))
    }

    @Test
    fun quadRoundTrip() {
        val frame = CardFrame(0.1f, 0.2f, 0.5f, 0.4f)
        val back = CardFrameGeometry.fromQuad(CardFrameGeometry.toQuad(frame))
        assertClose(frame.left, back.left)
        assertClose(frame.top, back.top)
        assertClose(frame.width, back.width)
        assertClose(frame.height, back.height)
    }

    private fun assertClose(expected: Float, actual: Float) {
        assertTrue(abs(expected - actual) <= EPS, "expected $expected but was $actual")
    }

    private companion object {
        const val EPS = 0.002f
    }
}
