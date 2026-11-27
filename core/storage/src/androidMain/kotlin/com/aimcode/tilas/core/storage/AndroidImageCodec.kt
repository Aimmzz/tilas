package com.aimcode.tilas.core.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.aimcode.tilas.core.storage.export.WatermarkFont
import com.aimcode.tilas.core.storage.export.WatermarkSpec
import okio.Path
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream
import java.io.IOException

internal class AndroidImageCodec(
    private val context: Context,
    watermarkFont: WatermarkFont = WatermarkFont(null),
) : ImageCodec {

    private val watermarkPainter by lazy { AndroidWatermarkPainter(context, watermarkFont) }

    override fun copyFromUri(uri: String, target: Path) {
        val input = context.contentResolver.openInputStream(Uri.parse(uri)) ?: throw IOException("Cannot open $uri")
        input.use { source -> FileOutputStream(target.toFile()).use { source.copyTo(it) } }
    }

    override fun readSize(path: Path): ImageSize {
        val raw = decodeBounds(path)
        return if (rotationOf(path) % 180 == 0) raw else ImageSize(raw.height, raw.width)
    }

    override fun writeScaledJpeg(source: Path, target: Path, maxLongSide: Int, quality: Int): ImageSize {
        val bitmap = decodeBitmap(source, maxLongSide)
        try {
            writeJpeg(bitmap, target, quality)
            return ImageSize(bitmap.width, bitmap.height)
        } finally {
            bitmap.recycle()
        }
    }

    override fun decode(path: Path, maxLongSide: Int): RgbaImage {
        val bitmap = decodeBitmap(path, maxLongSide)
        try {
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            return RgbaImage(bitmap.width, bitmap.height, pixels)
        } finally {
            bitmap.recycle()
        }
    }

    override fun encodeJpeg(image: RgbaImage, target: Path, quality: Int) {
        val bitmap = Bitmap.createBitmap(image.pixels, image.width, image.height, Bitmap.Config.ARGB_8888)
        try {
            writeJpeg(bitmap, target, quality)
        } finally {
            bitmap.recycle()
        }
    }

    override fun renderForExport(
        source: Path,
        maxLongSide: Int,
        type: EncodedImageType,
        quality: Int,
        watermark: (ImageSize) -> WatermarkSpec?,
    ): EncodedImage {
        var bitmap = decodeBitmap(source, maxLongSide)
        try {
            val spec = watermark(ImageSize(bitmap.width, bitmap.height))
            if (spec != null) {
                if (!bitmap.isMutable) {
                    val mutable = bitmap.copy(Bitmap.Config.ARGB_8888, true) ?: throw IOException("Cannot copy $source")
                    bitmap.recycle()
                    bitmap = mutable
                }
                watermarkPainter.draw(bitmap, spec)
            }
            val format = if (type == EncodedImageType.PNG) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val bytes = ByteArrayOutputStream().use { stream ->
                if (!bitmap.compress(format, quality, stream)) throw IOException("Cannot encode $source")
                stream.toByteArray()
            }
            return EncodedImage(bytes, bitmap.width, bitmap.height)
        } finally {
            bitmap.recycle()
        }
    }

    /** Decode dengan `inSampleSize` (hemat memori), lalu skala tepat + rotasi EXIF dalam satu langkah. */
    override fun renderCardSheet(
        sheet: ImageSize,
        cards: List<SheetCard>,
        type: EncodedImageType,
        quality: Int,
    ): EncodedImage {
        val canvasBitmap = Bitmap.createBitmap(sheet.width, sheet.height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(canvasBitmap)
            canvas.drawColor(Color.WHITE)
            val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            for (card in cards) {
                val tile = Bitmap.createBitmap(card.width, card.height, Bitmap.Config.ARGB_8888)
                try {
                    val source = decodeBitmap(card.source, maxOf(card.width, card.height))
                    try {
                        Canvas(tile).drawBitmap(source, null, Rect(0, 0, card.width, card.height), paint)
                    } finally {
                        source.recycle()
                    }
                    card.watermark?.let { watermarkPainter.draw(tile, it) }
                    canvas.drawBitmap(tile, card.left.toFloat(), card.top.toFloat(), paint)
                } finally {
                    tile.recycle()
                }
            }
            val format = if (type == EncodedImageType.PNG) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val bytes = ByteArrayOutputStream().use { stream ->
                if (!canvasBitmap.compress(format, quality, stream)) throw IOException("Cannot encode card sheet")
                stream.toByteArray()
            }
            return EncodedImage(bytes, canvasBitmap.width, canvasBitmap.height)
        } finally {
            canvasBitmap.recycle()
        }
    }

    private fun decodeBitmap(source: Path, maxLongSide: Int): Bitmap {
        val raw = decodeBounds(source)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(raw.width, raw.height, maxLongSide)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(source.toString(), options) ?: throw IOException("Cannot decode $source")
        val size = scaledSize(decoded.width, decoded.height, maxLongSide)
        val rotation = rotationOf(source)
        if (rotation == 0 && size.width == decoded.width && size.height == decoded.height) return decoded
        val matrix = Matrix().apply {
            postScale(size.width.toFloat() / decoded.width, size.height.toFloat() / decoded.height)
            postRotate(rotation.toFloat())
        }
        val output = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (output !== decoded) decoded.recycle()
        return output
    }

    private fun writeJpeg(bitmap: Bitmap, target: Path, quality: Int) {
        FileOutputStream(target.toFile()).use { stream ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)) throw IOException("Cannot encode $target")
        }
    }

    private fun decodeBounds(path: Path): ImageSize {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path.toString(), options)
        if (options.outWidth <= 0 || options.outHeight <= 0) throw IOException("Not an image: $path")
        return ImageSize(options.outWidth, options.outHeight)
    }

    /** Derajat rotasi EXIF (0 kalau tidak ada atau bukan JPEG). Mirror diabaikan. */
    private fun rotationOf(path: Path): Int = runCatching { ExifInterface(path.toString()).rotationDegrees }.getOrDefault(0)
}
