package com.aimcode.tilas.core.storage

import kotlin.test.Test
import kotlin.test.assertEquals

class ImageSizingTest {

    @Test
    fun scaledSizeKeepsAspectRatio() {
        assertEquals(ImageSize(2480, 1860), scaledSize(4000, 3000, 2480))
        assertEquals(ImageSize(192, 256), scaledSize(3000, 4000, 256))
    }

    @Test
    fun scaledSizeNeverUpscales() {
        assertEquals(ImageSize(1200, 800), scaledSize(1200, 800, 2480))
        assertEquals(ImageSize(2480, 10), scaledSize(2480, 10, 2480))
    }

    @Test
    fun scaledSizeKeepsAtLeastOnePixel() {
        assertEquals(ImageSize(256, 1), scaledSize(10000, 1, 256))
    }

    @Test
    fun sampleSizeStaysAboveTarget() {
        assertEquals(1, sampleSizeFor(2480, 1000, 2480))
        assertEquals(1, sampleSizeFor(4000, 3000, 2480))
        assertEquals(2, sampleSizeFor(5000, 3000, 2480))
        assertEquals(8, sampleSizeFor(4000, 3000, 256))
    }
}
