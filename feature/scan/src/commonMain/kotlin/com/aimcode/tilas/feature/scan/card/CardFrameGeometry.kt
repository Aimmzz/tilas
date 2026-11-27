package com.aimcode.tilas.feature.scan.card

import com.aimcode.tilas.core.common.card.IdCard
import com.aimcode.tilas.core.model.CropQuad

/** Bingkai crop kartu, koordinat relatif 0..1 terhadap gambar asli. Rasio pikselnya selalu ID-1. */
data class CardFrame(val left: Float, val top: Float, val width: Float, val height: Float) {
    val right: Float get() = left + width
    val bottom: Float get() = top + height
}

/**
 * Geser dan ubah ukuran bingkai rasio terkunci (SPEC §7.6 langkah 2). Semua fungsi murni; bingkai selalu berada di
 * dalam gambar dan tidak lebih kecil dari [MIN_SCALE] bingkai terbesar.
 */
internal object CardFrameGeometry {
    /** Bingkai awal crop manual: [INITIAL_SCALE] dari bingkai terbesar, di tengah. */
    const val INITIAL_SCALE = 0.8f
    const val MIN_SCALE = 0.2f

    /** Sudut: 0 kiri atas, 1 kanan atas, 2 kanan bawah, 3 kiri bawah. */
    const val TOP_LEFT = 0
    const val TOP_RIGHT = 1
    const val BOTTOM_RIGHT = 2
    const val BOTTOM_LEFT = 3

    fun initial(width: Int, height: Int, vertical: Boolean, existing: CropQuad?): CardFrame {
        if (existing != null) return fromQuad(existing)
        val largest = fromQuad(IdCard.centeredFrame(width, height, vertical))
        return scaleAroundCenter(largest, INITIAL_SCALE)
    }

    fun fromQuad(quad: CropQuad): CardFrame {
        val left = minOf(quad.tl.x, quad.bl.x)
        val top = minOf(quad.tl.y, quad.tr.y)
        val right = maxOf(quad.tr.x, quad.br.x)
        val bottom = maxOf(quad.bl.y, quad.br.y)
        return CardFrame(left, top, right - left, bottom - top)
    }

    fun toQuad(frame: CardFrame): CropQuad = IdCard.rect(frame.left, frame.top, frame.width, frame.height)

    /** Orientasi bingkai dalam piksel. */
    fun isVertical(frame: CardFrame, width: Int, height: Int): Boolean = frame.height * height > frame.width * width

    fun move(frame: CardFrame, dx: Float, dy: Float): CardFrame = frame.copy(
        left = (frame.left + dx).coerceIn(0f, (1f - frame.width).coerceAtLeast(0f)),
        top = (frame.top + dy).coerceIn(0f, (1f - frame.height).coerceAtLeast(0f)),
    )

    /**
     * Tarik [corner] sejauh ([dx], [dy]) relatif; sudut seberangnya diam. Perubahan ukuran = proyeksi tarikan ke
     * diagonal bingkai (dalam piksel), jadi gerakan terasa halus ke arah mana pun.
     */
    fun resize(frame: CardFrame, corner: Int, dx: Float, dy: Float, width: Int, height: Int, vertical: Boolean): CardFrame {
        val growsRight = corner == TOP_RIGHT || corner == BOTTOM_RIGHT
        val growsDown = corner == BOTTOM_RIGHT || corner == BOTTOM_LEFT
        val sx = if (growsRight) 1f else -1f
        val sy = if (growsDown) 1f else -1f
        val wPx = frame.width * width
        val hPx = frame.height * height
        val diagonal = wPx * wPx + hPx * hPx
        if (diagonal <= 0f) return frame
        val scale = 1f + (sx * dx * width * wPx + sy * dy * height * hPx) / diagonal

        // Rasio relatif: tinggi_relatif = lebar_relatif × k.
        val k = width.toFloat() / height / IdCard.frameAspect(vertical)
        val anchorX = if (growsRight) frame.left else frame.right
        val anchorY = if (growsDown) frame.top else frame.bottom
        val roomX = if (growsRight) 1f - anchorX else anchorX
        val roomY = if (growsDown) 1f - anchorY else anchorY
        val maxWidth = minOf(roomX, roomY / k)
        val largestWidth = fromQuad(IdCard.centeredFrame(width, height, vertical)).width
        val minWidth = minOf(largestWidth * MIN_SCALE, maxWidth)
        val newWidth = (frame.width * scale).coerceIn(minWidth, maxWidth)
        val newHeight = newWidth * k
        return CardFrame(
            left = if (growsRight) anchorX else anchorX - newWidth,
            top = if (growsDown) anchorY else anchorY - newHeight,
            width = newWidth,
            height = newHeight,
        )
    }

    /** Ganti orientasi bingkai (mendatar ↔ tegak), di tengah gambar. */
    fun rotate(width: Int, height: Int, vertical: Boolean): CardFrame =
        scaleAroundCenter(fromQuad(IdCard.centeredFrame(width, height, !vertical)), INITIAL_SCALE)

    private fun scaleAroundCenter(frame: CardFrame, scale: Float): CardFrame {
        val w = frame.width * scale
        val h = frame.height * scale
        return CardFrame(frame.left + (frame.width - w) / 2f, frame.top + (frame.height - h) / 2f, w, h)
    }
}
