package com.aimcode.tilas.core.storage

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aimcode.tilas.core.common.card.CardSheetLayout
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.WatermarkOptions
import com.aimcode.tilas.core.model.WatermarkStyle
import com.aimcode.tilas.core.storage.export.PaperLayout
import com.aimcode.tilas.core.storage.export.PdfWriter
import com.aimcode.tilas.core.storage.export.SizePt
import com.aimcode.tilas.core.storage.export.WatermarkLayout
import okio.Buffer
import okio.Path.Companion.toOkioPath
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class AndroidExportRenderTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val codec = AndroidImageCodec(context)

    @Test
    fun renderScalesDownAndKeepsSourceUntouched() {
        val source = whitePage(2000, 2800)
        val before = source.readBytes()
        val image = codec.renderForExport(source.toOkioPath(), 1240, EncodedImageType.JPEG, 60) { null }
        assertEquals(1240, maxOf(image.width, image.height))
        assertTrue(before.contentEquals(source.readBytes()), "Source must not change")
    }

    @Test
    fun watermarkDarkensCenterOnlyInOutput() {
        val source = whitePage(1000, 1400)
        val options = WatermarkOptions("HANYA UNTUK CPNS", 0.6f, WatermarkStyle.DIAGONAL_CENTER)
        val image = codec.renderForExport(source.toOkioPath(), 1754, EncodedImageType.PNG, 100) { size ->
            WatermarkLayout.spec(options, WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT, size.width / WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT)
        }
        val decoded = BitmapFactory.decodeByteArray(image.bytes, 0, image.bytes.size)
        val darkInCenter = (400 until 600).sumOf { x -> (650 until 750).count { y -> Color.red(decoded.getPixel(x, y)) < 200 } }
        assertTrue(darkInCenter > 100, "Watermark not drawn ($darkInCenter dark pixels)")
        assertEquals(Color.WHITE, decoded.getPixel(5, 5))
    }

    @Test
    fun pdfSizeStaysCloseToJpegBytes() {
        val source = whitePage(1754, 2480)
        val jpeg = codec.renderForExport(source.toOkioPath(), 1240, EncodedImageType.JPEG, 60) { null }
        val page = PaperLayout.pageSize(com.aimcode.tilas.core.model.PaperSize.A4, jpeg.width, jpeg.height)
        val buffer = Buffer()
        PdfWriter(buffer).apply {
            addJpegPage(page, jpeg.bytes, PaperLayout.fit(page, jpeg.width, jpeg.height))
            finish()
        }
        assertEquals(SizePt(595f, 842f), page)
        assertTrue(buffer.size < jpeg.bytes.size + 2_000, "PDF ${buffer.size} vs JPEG ${jpeg.bytes.size}")
    }

    @Test
    fun cardSheetPlacesCardsAtRealSizeWithWatermarkOnlyOnCards() {
        val height = 1754
        val pxPerPt = height / CardSheetLayout.PAGE_HEIGHT_PT
        val width = (CardSheetLayout.PAGE_WIDTH_PT * pxPerPt).roundToInt()
        val options = WatermarkOptions("HANYA UNTUK BANK", 0.6f, WatermarkStyle.TILED)
        val sources = listOf(solidPage(1012, 638, Color.RED), solidPage(1012, 638, Color.BLUE))
        val rects = CardSheetLayout.place(CardLayout.STACKED, listOf(false, false))
        val cards = sources.zip(rects) { file, rect ->
            val cardWidth = (rect.width * pxPerPt).roundToInt()
            SheetCard(
                source = file.toOkioPath(),
                left = (rect.left * pxPerPt).roundToInt(),
                top = (rect.top * pxPerPt).roundToInt(),
                width = cardWidth,
                height = (rect.height * pxPerPt).roundToInt(),
                watermark = WatermarkLayout.spec(options, WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT, cardWidth / WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT),
            )
        }
        val image = codec.renderCardSheet(ImageSize(width, height), cards, EncodedImageType.PNG, 100)
        assertEquals(ImageSize(width, height), ImageSize(image.width, image.height))
        val sheet = BitmapFactory.decodeByteArray(image.bytes, 0, image.bytes.size)

        // Kartu ID-1 di A4: lebar 85,6 mm dari 210 mm kertas.
        assertEquals(85.6f / 210f, cards[0].width / width.toFloat(), 0.002f)
        val front = cards[0]
        val back = cards[1]
        assertEquals(Color.RED, sheet.getPixel(front.left + 4, front.top + 4))
        assertEquals(Color.BLUE, sheet.getPixel(back.left + 4, back.top + 4))
        assertEquals(Color.WHITE, sheet.getPixel(5, 5))
        assertEquals(Color.WHITE, sheet.getPixel(front.left + front.width / 2, front.top + front.height + 10))

        // Watermark berulang mengubah sebagian piksel kartu, tapi tidak keluar dari kartu.
        val changed = (front.left until front.left + front.width).sumOf { x ->
            (front.top until front.top + front.height).count { y -> sheet.getPixel(x, y) != Color.RED }
        }
        assertTrue(changed > 200, "Watermark not drawn on card ($changed pixels)")
        val outside = (0 until width).count { x -> sheet.getPixel(x, front.top - 3) != Color.WHITE }
        assertEquals(0, outside)
    }

    private fun whitePage(width: Int, height: Int): File = solidPage(width, height, Color.WHITE)

    private fun solidPage(width: Int, height: Int, color: Int): File {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
        val file = File(context.cacheDir, "page_${width}x${height}_$color.png")
        // PNG supaya warna polos tetap persis (JPEG bisa menggeser nilai warna).
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return file
    }
}
