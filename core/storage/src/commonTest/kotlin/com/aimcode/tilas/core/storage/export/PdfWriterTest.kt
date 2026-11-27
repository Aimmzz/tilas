package com.aimcode.tilas.core.storage.export

import okio.Buffer
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PdfWriterTest {

    @Test
    fun writesValidStructureWithCorrectXrefOffsets() {
        val pdf = writePdf(
            fakeJpeg(width = 120, height = 160, components = 3) to SizePt(595f, 842f),
            fakeJpeg(width = 160, height = 120, components = 1) to SizePt(842f, 595f),
        )
        val text = pdf.decodeToString()
        assertTrue(text.startsWith("%PDF-1.4\n"))
        assertTrue(text.endsWith("%%EOF\n"))

        // startxref menunjuk tepat ke kata "xref".
        val startXref = text.substringAfterLast("startxref\n").substringBefore("\n").toInt()
        assertEquals("xref", latin1(pdf, startXref, 4))

        // Setiap entri xref menunjuk tepat ke "N 0 obj".
        val xrefLines = text.substring(startXref).lines()
        val size = xrefLines[1].substringAfter(' ').toInt()
        assertEquals(1 + 2 + 2 * 3, size) // objek 0, katalog + pages, 3 objek per halaman
        for (id in 1 until size) {
            val offset = xrefLines[2 + id].substring(0, 10).toInt()
            val header = "$id 0 obj"
            assertEquals(header, latin1(pdf, offset, header.length), "object $id")
        }
        assertContains(text, "/Type /Pages /Kids [5 0 R 8 0 R] /Count 2")
        assertContains(text, "/Root 1 0 R")
    }

    @Test
    fun imageObjectDescribesJpeg() {
        val text = writePdf(fakeJpeg(width = 300, height = 200, components = 1) to SizePt(842f, 595f)).decodeToString()
        assertContains(text, "/Width 300 /Height 200 /ColorSpace /DeviceGray /BitsPerComponent 8 /Filter /DCTDecode")
        assertContains(text, "/MediaBox [0 0 842 595]")
    }

    @Test
    fun contentPlacesImageWithTwoDecimals() {
        val buffer = Buffer()
        PdfWriter(buffer).apply {
            addJpegPage(SizePt(595f, 842f), fakeJpeg(10, 10, 3), RectPt(12.345f, 0f, 570.5f, 842f))
            finish()
        }
        assertContains(buffer.readUtf8(), "570.5 0 0 842 12.35 0 cm\n/Im0 Do")
    }

    @Test
    fun pageCanHoldSeveralImages() {
        val buffer = Buffer()
        PdfWriter(buffer).apply {
            addJpegPage(
                SizePt(595f, 842f),
                listOf(
                    PlacedJpeg(fakeJpeg(1012, 638, 3), RectPt(176.17f, 618.06f, 242.65f, 153.07f)),
                    PlacedJpeg(fakeJpeg(1012, 638, 3), RectPt(176.17f, 436.64f, 242.65f, 153.07f)),
                ),
            )
            finish()
        }
        val text = buffer.readUtf8()
        assertContains(text, "/XObject << /Im0 3 0 R /Im1 4 0 R >>")
        assertContains(text, "242.65 0 0 153.07 176.17 618.06 cm\n/Im0 Do")
        assertContains(text, "242.65 0 0 153.07 176.17 436.64 cm\n/Im1 Do")
        assertContains(text, "/Kids [6 0 R] /Count 1")
    }

    @Test
    fun jpegInfoSkipsSegmentsBeforeFrameHeader() {
        val info = JpegInfo.read(fakeJpeg(width = 2480, height = 3508, components = 3))
        assertEquals(JpegInfo(2480, 3508, 3), info)
        assertFailsWith<IllegalArgumentException> { JpegInfo.read(byteArrayOf(1, 2, 3, 4, 5)) }
    }

    @Test
    fun emptyDocumentIsRejected() {
        assertFailsWith<IllegalStateException> { PdfWriter(Buffer()).finish() }
    }

    private fun writePdf(vararg pages: Pair<ByteArray, SizePt>): ByteArray {
        val buffer = Buffer()
        val writer = PdfWriter(buffer)
        pages.forEach { (jpeg, size) ->
            val info = JpegInfo.read(jpeg)
            writer.addJpegPage(size, jpeg, PaperLayout.fit(size, info.width, info.height))
        }
        writer.finish()
        return buffer.readByteArray()
    }

    private fun latin1(bytes: ByteArray, offset: Int, length: Int) =
        bytes.copyOfRange(offset, offset + length).map { (it.toInt() and 0xFF).toChar() }.joinToString("")

    /** JPEG sintetis: SOI, APP0 (dilewati parser), SOF0 dengan ukuran, lalu EOI. */
    private fun fakeJpeg(width: Int, height: Int, components: Int): ByteArray {
        val app0 = listOf(0xFF, 0xE0, 0x00, 0x06, 'J'.code, 'F'.code, 'I'.code, 'F'.code)
        val sof = listOf(0xFF, 0xC0, 0x00, 0x08 + 3 * components, 0x08, height shr 8, height and 0xFF, width shr 8, width and 0xFF, components) +
            List(3 * components) { 0x11 }
        return (listOf(0xFF, 0xD8) + app0 + sof + listOf(0xFF, 0xD9)).map { it.toByte() }.toByteArray()
    }
}
