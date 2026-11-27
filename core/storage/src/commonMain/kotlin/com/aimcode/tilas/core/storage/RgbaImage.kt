package com.aimcode.tilas.core.storage

/**
 * Gambar di memori: [pixels] berisi ARGB 8 bit per kanal (`0xAARRGGBB`), baris demi baris.
 * Filter boleh mengubah [pixels] di tempat supaya tidak perlu salinan kedua (halaman 2480 px ≈ 35 MB).
 */
public class RgbaImage(public val width: Int, public val height: Int, public val pixels: IntArray) {
    init {
        require(width > 0 && height > 0) { "Empty image" }
        require(pixels.size == width * height) { "Pixel count ${pixels.size} != $width x $height" }
    }

    public operator fun get(x: Int, y: Int): Int = pixels[y * width + x]

    public companion object {
        public fun filled(width: Int, height: Int, argb: Int): RgbaImage = RgbaImage(width, height, IntArray(width * height) { argb })
    }
}

internal fun alpha(argb: Int): Int = argb ushr 24
internal fun red(argb: Int): Int = (argb shr 16) and 0xFF
internal fun green(argb: Int): Int = (argb shr 8) and 0xFF
internal fun blue(argb: Int): Int = argb and 0xFF

internal fun argb(a: Int, r: Int, g: Int, b: Int): Int = (a shl 24) or (r shl 16) or (g shl 8) or b

internal fun clamp255(value: Int): Int = if (value < 0) 0 else if (value > 255) 255 else value

/** Luminance `0.299R + 0.587G + 0.114B`, dibulatkan (SPEC §7.4). */
internal fun luminance(r: Int, g: Int, b: Int): Int = (299 * r + 587 * g + 114 * b + 500) / 1000
