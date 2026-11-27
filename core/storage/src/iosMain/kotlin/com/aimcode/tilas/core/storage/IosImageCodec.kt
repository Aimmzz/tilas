package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.storage.export.WatermarkSpec
import okio.Path

/** Stub sampai fase iOS (UIImage/ImageIO). Scanner iOS juga masih stub, jadi tidak ada jalur yang memanggil ini. */
internal class IosImageCodec : ImageCodec {
    override fun copyFromUri(uri: String, target: Path): Unit = unsupported()

    override fun readSize(path: Path): ImageSize = unsupported()

    override fun writeScaledJpeg(source: Path, target: Path, maxLongSide: Int, quality: Int): ImageSize = unsupported()

    override fun decode(path: Path, maxLongSide: Int): RgbaImage = unsupported()

    override fun encodeJpeg(image: RgbaImage, target: Path, quality: Int): Unit = unsupported()

    override fun renderForExport(
        source: Path,
        maxLongSide: Int,
        type: EncodedImageType,
        quality: Int,
        watermark: (ImageSize) -> WatermarkSpec?,
    ): EncodedImage = unsupported()

    override fun renderCardSheet(
        sheet: ImageSize,
        cards: List<SheetCard>,
        type: EncodedImageType,
        quality: Int,
    ): EncodedImage = unsupported()

    private fun unsupported(): Nothing = throw UnsupportedOperationException("ImageCodec is not implemented on iOS yet")
}
