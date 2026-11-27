package com.aimcode.tilas.core.storage.export

import okio.Buffer
import okio.BufferedSink
import kotlin.math.roundToLong

/** Satu JPEG dan posisinya di halaman (point PDF, asal kiri bawah). */
public class PlacedJpeg(public val jpeg: ByteArray, public val placement: RectPt)

/**
 * Penulis PDF 1.4 minimal yang menanam JPEG apa adanya (`/DCTDecode`). Ukuran file ≈ total byte JPEG, jadi
 * preset kompresi benar-benar berlaku (`android.graphics.pdf.PdfDocument` menyimpan bitmap tanpa kompresi JPEG,
 * ±10× lebih besar). Halaman ditulis satu per satu ke [sink], jadi hanya satu JPEG di memori pada satu waktu.
 *
 * Pemakaian: [addJpegPage] untuk tiap halaman, lalu [finish]. [sink] tidak ditutup oleh kelas ini.
 */
public class PdfWriter(private val sink: BufferedSink) {
    private val offsets = mutableMapOf<Int, Long>()
    private val pageIds = mutableListOf<Int>()
    private var position = 0L
    private var nextId = FIRST_FREE_ID
    private var finished = false

    init {
        // Komentar biner di baris kedua: penanda bahwa file berisi data biner (saran spesifikasi PDF).
        emit(Buffer().writeUtf8("%PDF-1.4\n%").write(BINARY_MARKER).writeUtf8("\n"))
    }

    /** Tambah satu halaman berukuran [page] dengan [jpeg] digambar di [placement]. */
    public fun addJpegPage(page: SizePt, jpeg: ByteArray, placement: RectPt) {
        addJpegPage(page, listOf(PlacedJpeg(jpeg, placement)))
    }

    /**
     * Tambah satu halaman berisi beberapa JPEG (mis. lembar kartu depan + belakang). Koordinat [PlacedJpeg.placement]
     * memakai sistem PDF: titik asal di kiri bawah halaman.
     */
    public fun addJpegPage(page: SizePt, images: List<PlacedJpeg>) {
        check(!finished) { "PDF already finished" }
        require(images.isNotEmpty()) { "Page needs at least one image" }
        val imageIds = images.map { image ->
            val info = JpegInfo.read(image.jpeg)
            val imageId = nextId++
            val decode = if (info.components == CMYK_COMPONENTS) " /Decode [1 0 1 0 1 0 1 0]" else ""
            writeObject(imageId) {
                writeUtf8(
                    "<< /Type /XObject /Subtype /Image /Width ${info.width} /Height ${info.height} " +
                        "/ColorSpace /${colorSpace(info.components)} /BitsPerComponent 8 /Filter /DCTDecode$decode " +
                        "/Length ${image.jpeg.size} >>\nstream\n",
                )
                write(image.jpeg)
                writeUtf8("\nendstream")
            }
            imageId
        }
        val contentId = nextId++
        val pageId = nextId++

        val content = images.mapIndexed { index, image ->
            val p = image.placement
            "q\n${num(p.width)} 0 0 ${num(p.height)} ${num(p.x)} ${num(p.y)} cm\n/Im$index Do\nQ\n"
        }.joinToString("")
        writeObject(contentId) {
            writeUtf8("<< /Length ${content.encodeToByteArray().size} >>\nstream\n")
            writeUtf8(content)
            writeUtf8("endstream")
        }

        val xObjects = imageIds.mapIndexed { index, id -> "/Im$index $id 0 R" }.joinToString(" ")
        writeObject(pageId) {
            writeUtf8(
                "<< /Type /Page /Parent $PAGES_ID 0 R /MediaBox [0 0 ${num(page.width)} ${num(page.height)}] " +
                    "/Resources << /XObject << $xObjects >> >> /Contents $contentId 0 R >>",
            )
        }
        pageIds += pageId
    }

    /** Tulis pohon halaman, tabel xref, dan trailer. Minimal satu halaman. */
    public fun finish() {
        check(!finished) { "PDF already finished" }
        check(pageIds.isNotEmpty()) { "PDF needs at least one page" }
        finished = true
        writeObject(PAGES_ID) {
            writeUtf8("<< /Type /Pages /Kids [${pageIds.joinToString(" ") { "$it 0 R" }}] /Count ${pageIds.size} >>")
        }
        writeObject(CATALOG_ID) { writeUtf8("<< /Type /Catalog /Pages $PAGES_ID 0 R >>") }

        val xrefOffset = position
        val size = nextId
        val xref = Buffer().writeUtf8("xref\n0 $size\n0000000000 65535 f \n")
        for (id in 1 until size) {
            val offset = requireNotNull(offsets[id]) { "Object $id not written" }
            xref.writeUtf8("${offset.toString().padStart(XREF_OFFSET_DIGITS, '0')} 00000 n \n")
        }
        xref.writeUtf8("trailer\n<< /Size $size /Root $CATALOG_ID 0 R >>\nstartxref\n$xrefOffset\n%%EOF\n")
        emit(xref)
        sink.flush()
    }

    private inline fun writeObject(id: Int, body: Buffer.() -> Unit) {
        offsets[id] = position
        val buffer = Buffer().writeUtf8("$id 0 obj\n")
        buffer.body()
        buffer.writeUtf8("\nendobj\n")
        emit(buffer)
    }

    private fun emit(buffer: Buffer) {
        position += buffer.size
        sink.writeAll(buffer)
    }

    private companion object {
        const val CATALOG_ID = 1
        const val PAGES_ID = 2
        const val FIRST_FREE_ID = 3
        const val XREF_OFFSET_DIGITS = 10
        const val CMYK_COMPONENTS = 4
        val BINARY_MARKER = byteArrayOf(0xE2.toByte(), 0xE3.toByte(), 0xCF.toByte(), 0xD3.toByte())

        fun colorSpace(components: Int) = when (components) {
            1 -> "DeviceGray"
            CMYK_COMPONENTS -> "DeviceCMYK"
            else -> "DeviceRGB"
        }

        /** Angka point dengan maksimal 2 desimal, tanpa notasi ilmiah. */
        fun num(value: Float): String {
            val hundredths = (value.toDouble() * 100).roundToLong()
            val sign = if (hundredths < 0) "-" else ""
            val abs = kotlin.math.abs(hundredths)
            val fraction = abs % 100
            return if (fraction == 0L) "$sign${abs / 100}" else "$sign${abs / 100}.${fraction.toString().padStart(2, '0').trimEnd('0')}"
        }
    }
}

/** Lebar, tinggi, dan jumlah kanal dari header SOF sebuah JPEG. */
internal data class JpegInfo(val width: Int, val height: Int, val components: Int) {
    companion object {
        fun read(bytes: ByteArray): JpegInfo {
            require(bytes.size > 4 && bytes.u8(0) == 0xFF && bytes.u8(1) == 0xD8) { "Not a JPEG" }
            var i = 2
            while (i + 4 <= bytes.size) {
                if (bytes.u8(i) != 0xFF) {
                    i++
                    continue
                }
                val marker = bytes.u8(i + 1)
                when {
                    // Padding 0xFF berulang.
                    marker == 0xFF -> i++
                    // Penanda tanpa panjang: TEM, RSTn.
                    marker == 0x01 || marker in 0xD0..0xD7 -> i += 2
                    marker == 0xD9 || marker == 0xDA -> break
                    // SOF0..SOF15 kecuali DHT (C4), JPG (C8), DAC (CC).
                    marker in 0xC0..0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC -> {
                        require(i + 9 < bytes.size) { "Truncated JPEG header" }
                        val height = (bytes.u8(i + 5) shl 8) or bytes.u8(i + 6)
                        val width = (bytes.u8(i + 7) shl 8) or bytes.u8(i + 8)
                        return JpegInfo(width, height, bytes.u8(i + 9))
                    }
                    else -> i += 2 + ((bytes.u8(i + 2) shl 8) or bytes.u8(i + 3))
                }
            }
            throw IllegalArgumentException("JPEG without frame header")
        }

        private fun ByteArray.u8(index: Int) = this[index].toInt() and 0xFF
    }
}
