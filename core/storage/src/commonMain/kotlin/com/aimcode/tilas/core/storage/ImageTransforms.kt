package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.common.card.IdCard
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.PointF
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

/** Rasio kartu ID-1 (ISO/IEC 7810): 85,6 × 54 mm. */
public const val ID1_ASPECT_RATIO: Float = IdCard.ASPECT_RATIO

/** Rotasi dan koreksi perspektif, Kotlin murni dengan bilinear sampling (SPEC §7.4). */
public object ImageTransforms {

    /** Putar searah jarum jam. [degrees] harus 0, 90, 180, atau 270. */
    public fun rotate(image: RgbaImage, degrees: Int): RgbaImage {
        val w = image.width
        val h = image.height
        val src = image.pixels
        return when (normalizeRotation(degrees)) {
            0 -> image
            180 -> RgbaImage(w, h, IntArray(w * h) { src[w * h - 1 - it] })
            90 -> {
                // Lebar baru = h. Piksel (x, y) hasil berasal dari (y, h - 1 - x) sumber.
                val out = IntArray(w * h)
                for (y in 0 until w) for (x in 0 until h) out[y * h + x] = src[(h - 1 - x) * w + y]
                RgbaImage(h, w, out)
            }
            else -> {
                val out = IntArray(w * h)
                for (y in 0 until w) for (x in 0 until h) out[y * h + x] = src[x * w + (w - 1 - y)]
                RgbaImage(h, w, out)
            }
        }
    }

    /**
     * Potong area [quad] (koordinat relatif 0..1) dan luruskan menjadi persegi panjang.
     * Ukuran hasil mengikuti panjang sisi quad; [lockAspect] (mis. [ID1_ASPECT_RATIO]) memaksa rasio lebar/tinggi
     * sesuai orientasi quad. Sisi panjang dibatasi [maxLongSide]. [exactSize] memaksa ukuran hasil (mis. kartu 1012 × 638).
     */
    public fun warpPerspective(
        image: RgbaImage,
        quad: CropQuad,
        maxLongSide: Int = ImageCodec.PROCESS_LONG_SIDE,
        lockAspect: Float? = null,
        exactSize: ImageSize? = null,
    ): RgbaImage {
        val size = exactSize ?: outputSize(quad, image.width, image.height, maxLongSide, lockAspect)
        val outW = size.width
        val outH = size.height
        val map = Homography.unitSquareTo(
            quad.tl.scale(image.width, image.height),
            quad.tr.scale(image.width, image.height),
            quad.br.scale(image.width, image.height),
            quad.bl.scale(image.width, image.height),
        )
        val out = IntArray(outW * outH)
        for (y in 0 until outH) {
            val v = (y + 0.5f) / outH
            for (x in 0 until outW) {
                val u = (x + 0.5f) / outW
                map.apply(u, v) { sx, sy -> out[y * outW + x] = sampleBilinear(image, sx - 0.5f, sy - 0.5f) }
            }
        }
        return RgbaImage(outW, outH, out)
    }

    /** Ukuran hasil [warpPerspective] dalam piksel. */
    public fun outputSize(quad: CropQuad, width: Int, height: Int, maxLongSide: Int, lockAspect: Float?): ImageSize {
        fun len(a: PointF, b: PointF) = hypot(((a.x - b.x) * width).toDouble(), ((a.y - b.y) * height).toDouble())
        var w = max(len(quad.tl, quad.tr), len(quad.bl, quad.br))
        var h = max(len(quad.tl, quad.bl), len(quad.tr, quad.br))
        if (lockAspect != null) {
            if (w >= h) h = w / lockAspect else w = h / lockAspect
        }
        return scaledSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1), maxLongSide)
    }

    /** Bilinear dengan koordinat piksel (pusat piksel di bilangan bulat), tepi dijepit. */
    internal fun sampleBilinear(image: RgbaImage, x: Float, y: Float): Int {
        val w = image.width
        val h = image.height
        val cx = x.coerceIn(0f, (w - 1).toFloat())
        val cy = y.coerceIn(0f, (h - 1).toFloat())
        val x0 = cx.toInt()
        val y0 = cy.toInt()
        val x1 = minOf(x0 + 1, w - 1)
        val y1 = minOf(y0 + 1, h - 1)
        val fx = cx - x0
        val fy = cy - y0
        val p = image.pixels
        val c00 = p[y0 * w + x0]
        val c10 = p[y0 * w + x1]
        val c01 = p[y1 * w + x0]
        val c11 = p[y1 * w + x1]
        fun mix(shift: Int): Int {
            val a = (c00 shr shift) and 0xFF
            val b = (c10 shr shift) and 0xFF
            val c = (c01 shr shift) and 0xFF
            val d = (c11 shr shift) and 0xFF
            val top = a + (b - a) * fx
            val bottom = c + (d - c) * fx
            return clamp255((top + (bottom - top) * fy).roundToInt())
        }
        return argb(mix(24), mix(16), mix(8), mix(0))
    }

    private fun PointF.scale(width: Int, height: Int) = PointF(x * width, y * height)
}

/** 0, 90, 180, atau 270. */
public fun normalizeRotation(degrees: Int): Int = ((degrees % 360) + 360) % 360 / 90 * 90

/**
 * Pemetaan proyektif dari persegi satuan (u, v) ke quad tl → tr → br → bl (Heckbert, 1989).
 * `(0,0)→tl, (1,0)→tr, (1,1)→br, (0,1)→bl`.
 */
internal class Homography private constructor(
    val a: Float, val b: Float, val c: Float,
    val d: Float, val e: Float, val f: Float,
    val g: Float, val h: Float,
) {
    inline fun apply(u: Float, v: Float, block: (Float, Float) -> Unit) {
        val w = g * u + h * v + 1f
        block((a * u + b * v + c) / w, (d * u + e * v + f) / w)
    }

    fun map(u: Float, v: Float): PointF {
        var result = PointF(0f, 0f)
        apply(u, v) { x, y -> result = PointF(x, y) }
        return result
    }

    companion object {
        fun unitSquareTo(p0: PointF, p1: PointF, p2: PointF, p3: PointF): Homography {
            val dx1 = p1.x - p2.x
            val dx2 = p3.x - p2.x
            val dx3 = p0.x - p1.x + p2.x - p3.x
            val dy1 = p1.y - p2.y
            val dy2 = p3.y - p2.y
            val dy3 = p0.y - p1.y + p2.y - p3.y
            if (dx3 == 0f && dy3 == 0f) {
                return Homography(p1.x - p0.x, p3.x - p0.x, p0.x, p1.y - p0.y, p3.y - p0.y, p0.y, 0f, 0f)
            }
            val det = dx1 * dy2 - dx2 * dy1
            val g = (dx3 * dy2 - dx2 * dy3) / det
            val h = (dx1 * dy3 - dx3 * dy1) / det
            return Homography(
                a = p1.x - p0.x + g * p1.x,
                b = p3.x - p0.x + h * p3.x,
                c = p0.x,
                d = p1.y - p0.y + g * p1.y,
                e = p3.y - p0.y + h * p3.y,
                f = p0.y,
                g = g,
                h = h,
            )
        }
    }
}
