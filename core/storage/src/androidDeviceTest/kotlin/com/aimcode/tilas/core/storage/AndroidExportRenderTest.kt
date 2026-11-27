package com.aimcode.tilas.core.storage

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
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

    private fun whitePage(width: Int, height: Int): File {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
        val file = File(context.cacheDir, "page_${width}x$height.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        bitmap.recycle()
        return file
    }
}
