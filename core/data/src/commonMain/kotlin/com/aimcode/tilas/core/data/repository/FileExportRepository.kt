package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.card.CardSheetLayout
import com.aimcode.tilas.core.common.card.IdCard
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.common.runCatchingApp
import com.aimcode.tilas.core.domain.repository.ExportRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.ExportFormat
import com.aimcode.tilas.core.model.ExportRequest
import com.aimcode.tilas.core.model.ExportedFiles
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SaveLocation
import com.aimcode.tilas.core.model.SavedExport
import com.aimcode.tilas.core.model.WatermarkOptions
import com.aimcode.tilas.core.model.extension
import com.aimcode.tilas.core.model.mimeType
import com.aimcode.tilas.core.storage.EncodedImage
import com.aimcode.tilas.core.storage.EncodedImageType
import com.aimcode.tilas.core.storage.FileStore
import com.aimcode.tilas.core.storage.ImageCodec
import com.aimcode.tilas.core.storage.ImageSize
import com.aimcode.tilas.core.storage.SheetCard
import com.aimcode.tilas.core.storage.export.ExportGateway
import com.aimcode.tilas.core.storage.export.ExportPresets
import com.aimcode.tilas.core.storage.export.PaperLayout
import com.aimcode.tilas.core.storage.export.PdfWriter
import com.aimcode.tilas.core.storage.export.PlacedJpeg
import com.aimcode.tilas.core.storage.export.RectPt
import com.aimcode.tilas.core.storage.export.SaveCollection
import com.aimcode.tilas.core.storage.export.SizePt
import com.aimcode.tilas.core.storage.export.WatermarkLayout
import com.aimcode.tilas.core.storage.export.WatermarkSpec
import kotlinx.coroutines.withContext
import okio.Path
import okio.Path.Companion.toPath
import okio.use
import kotlin.math.roundToInt

/**
 * Export (SPEC §7.5). Halaman dibaca dari `_proc.jpg` dan tidak pernah diubah; watermark hanya masuk ke hasil.
 * Render gambar di `default`, baca/tulis file di `io`. Hasil ditulis ke `.tmp` lalu dipindah, jadi file setengah
 * jadi tidak pernah dibagikan.
 */
internal class FileExportRepository(
    private val fileStore: FileStore,
    private val codec: ImageCodec,
    private val gateway: ExportGateway,
    private val pages: PageRepository,
    private val dispatchers: DispatcherProvider,
) : ExportRepository {

    override suspend fun clearTemporaryExports(): Result<Unit, AppError> = dispatchers.io { fileStore.clearExports() }

    override suspend fun estimateSizes(
        documentId: String,
        format: ExportFormat,
        cardLayout: CardLayout?,
    ): Result<Map<Quality, Long>, AppError> {
        val pageList = when (val result = pages.getPages(documentId)) {
            is Result.Success -> result.data
            is Result.Failure -> return result
        }
        val first = pageList.firstOrNull() ?: return Result.Failure(AppError.FileMissing)
        if (cardLayout != null) {
            // Lembar kartu kecil (≤ 2 kartu), jadi dihitung dengan render sungguhan per preset.
            val cards = pageList.take(MAX_CARD_SIDES)
            return runCatchingApp {
                Quality.entries.associateWith { quality ->
                    if (format == ExportFormat.PDF) {
                        val bytes = cards.sumOf { renderCard(it, quality, watermark = null).bytes.size.toLong() }
                        (bytes * ExportPresets.PDF_OVERHEAD).toLong()
                    } else {
                        renderCardSheet(cards, format, quality, cardLayout, watermark = null).bytes.size.toLong()
                    }
                }
            }
        }
        return runCatchingApp {
            Quality.entries.associateWith { quality ->
                val bytes = render(first, format, quality, watermark = null, paper = PaperSize.A4).bytes.size.toLong()
                val total = bytes * pageList.size
                if (format == ExportFormat.PDF) (total * ExportPresets.PDF_OVERHEAD).toLong() else total
            }
        }
    }

    override suspend fun export(request: ExportRequest): Result<ExportedFiles, AppError> {
        val pageList = when (val result = pages.getPages(request.documentId)) {
            is Result.Success -> result.data
            is Result.Failure -> return result
        }
        if (pageList.isEmpty()) return Result.Failure(AppError.FileMissing)
        when (val space = withContext(dispatchers.io) { fileStore.ensureFreeSpace() }) {
            is Result.Failure -> return space
            is Result.Success -> Unit
        }
        val cardLayout = request.cardLayout
        return runCatchingApp {
            val paths = when {
                cardLayout != null -> listOf(writeCardSheet(request, pageList.take(MAX_CARD_SIDES), cardLayout))
                request.format == ExportFormat.PDF -> listOf(writePdf(request, pageList))
                else -> writeImages(request, pageList)
            }
            ExportedFiles(paths.map { it.toString() }, request.format)
        }
    }

    override suspend fun save(files: ExportedFiles): Result<SavedExport, AppError> = withContext(dispatchers.io) {
        if (gateway.needsWritePermission()) return@withContext Result.Failure(AppError.PermissionRequired)
        val pdf = files.format == ExportFormat.PDF
        runCatchingApp {
            val uris = gateway.save(
                files = files.paths.map { it.toPath() },
                mimeType = files.format.mimeType,
                collection = if (pdf) SaveCollection.DOWNLOADS else SaveCollection.PICTURES,
            )
            SavedExport(if (pdf) SaveLocation.DOWNLOADS else SaveLocation.PICTURES, uris, files.format)
        }
    }

    override suspend fun share(files: ExportedFiles): Result<Unit, AppError> = withContext(dispatchers.main) {
        runCatchingApp { gateway.share(files.paths.map { it.toPath() }, files.format.mimeType) }
    }

    override suspend fun open(saved: SavedExport): Result<Unit, AppError> = withContext(dispatchers.main) {
        val uri = saved.uris.firstOrNull() ?: return@withContext Result.Failure(AppError.FileMissing)
        if (gateway.open(uri, saved.format.mimeType)) Result.Success(Unit) else Result.Failure(AppError.NoAppToOpen)
    }

    /** Satu PDF, halaman ditulis satu per satu supaya hanya satu JPEG di memori. */
    private suspend fun writePdf(request: ExportRequest, pageList: List<Page>): Path {
        val target = fileStore.exportPath(request.fileName, request.format.extension)
        val temp = fileStore.tempPathFor(target)
        try {
            withContext(dispatchers.io) { fileStore.openSink(temp) }.use { sink ->
                val writer = PdfWriter(sink)
                for (page in pageList) {
                    val image = render(page, request.format, request.quality, request.watermark, request.paperSize)
                    val size = PaperLayout.pageSize(request.paperSize, image.width, image.height)
                    withContext(dispatchers.io) {
                        writer.addJpegPage(size, image.bytes, PaperLayout.fit(size, image.width, image.height))
                    }
                }
                withContext(dispatchers.io) { writer.finish() }
            }
            withContext(dispatchers.io) { fileStore.replaceWith(temp, target) }
            return target
        } finally {
            withContext(dispatchers.io) { fileStore.delete(temp) }
        }
    }

    /** Satu file per halaman: `Nama.jpg` untuk satu halaman, `Nama (1).jpg`, `Nama (2).jpg`, ... untuk banyak. */
    private suspend fun writeImages(request: ExportRequest, pageList: List<Page>): List<Path> = pageList.mapIndexed { index, page ->
        val name = if (pageList.size == 1) request.fileName else "${request.fileName} (${index + 1})"
        val target = fileStore.exportPath(name, request.format.extension)
        val image = render(page, request.format, request.quality, request.watermark, request.paperSize)
        withContext(dispatchers.io) {
            val temp = fileStore.tempPathFor(target)
            try {
                fileStore.writeBytes(temp, image.bytes)
                fileStore.replaceWith(temp, target)
            } finally {
                fileStore.delete(temp)
            }
        }
        target
    }

    /**
     * Lembar kartu (SPEC §7.6): selalu A4, kartu ukuran asli ID-1 di posisi [CardSheetLayout]. PDF = satu halaman
     * dengan satu JPEG per kartu; JPG/PNG = satu gambar lembar penuh. Watermark per kartu, relatif ke lebar kartu.
     */
    private suspend fun writeCardSheet(request: ExportRequest, cards: List<Page>, layout: CardLayout): Path {
        val target = fileStore.exportPath(request.fileName, request.format.extension)
        val temp = fileStore.tempPathFor(target)
        try {
            if (request.format == ExportFormat.PDF) {
                val images = cards.map { renderCard(it, request.quality, request.watermark) }
                val rects = CardSheetLayout.place(layout, images.map { it.height > it.width })
                val placed = images.zip(rects) { image, rect ->
                    // CardSheetLayout memakai asal kiri atas; PDF kiri bawah.
                    val y = CardSheetLayout.PAGE_HEIGHT_PT - rect.top - rect.height
                    PlacedJpeg(image.bytes, RectPt(rect.left, y, rect.width, rect.height))
                }
                withContext(dispatchers.io) {
                    fileStore.openSink(temp).use { sink ->
                        PdfWriter(sink).apply {
                            addJpegPage(SizePt(CardSheetLayout.PAGE_WIDTH_PT, CardSheetLayout.PAGE_HEIGHT_PT), placed)
                            finish()
                        }
                    }
                }
            } else {
                val image = renderCardSheet(cards, request.format, request.quality, layout, request.watermark)
                withContext(dispatchers.io) { fileStore.writeBytes(temp, image.bytes) }
            }
            withContext(dispatchers.io) { fileStore.replaceWith(temp, target) }
            return target
        } finally {
            withContext(dispatchers.io) { fileStore.delete(temp) }
        }
    }

    /** Satu kartu untuk PDF: tidak pernah lebih besar dari ukuran simpan kartu (1012 px), JPEG sesuai preset. */
    private suspend fun renderCard(page: Page, quality: Quality, watermark: WatermarkOptions?): EncodedImage =
        withContext(dispatchers.default) {
            val source = page.processedPath.toPath()
            if (!fileStore.exists(source)) throw MissingPageException(page.id)
            codec.renderForExport(
                source = source,
                maxLongSide = minOf(ExportPresets.maxLongSide(quality), IdCard.WIDTH_PX),
                type = EncodedImageType.JPEG,
                quality = ExportPresets.jpegQuality(quality),
            ) { size -> watermark?.let { cardWatermark(it, size.width) } }
        }

    /** Lembar gambar: tinggi = sisi panjang preset, lebar mengikuti rasio A4. */
    private suspend fun renderCardSheet(
        cards: List<Page>,
        format: ExportFormat,
        quality: Quality,
        layout: CardLayout,
        watermark: WatermarkOptions?,
    ): EncodedImage = withContext(dispatchers.default) {
        val sources = cards.map { page ->
            page.processedPath.toPath().also { if (!fileStore.exists(it)) throw MissingPageException(page.id) }
        }
        val vertical = sources.map { codec.readSize(it).let { size -> size.height > size.width } }
        val height = ExportPresets.maxLongSide(quality)
        val pxPerPt = height / CardSheetLayout.PAGE_HEIGHT_PT
        val width = (CardSheetLayout.PAGE_WIDTH_PT * pxPerPt).roundToInt()
        val sheetCards = sources.zip(CardSheetLayout.place(layout, vertical)) { source, rect ->
            val cardWidth = (rect.width * pxPerPt).roundToInt()
            SheetCard(
                source = source,
                left = (rect.left * pxPerPt).roundToInt(),
                top = (rect.top * pxPerPt).roundToInt(),
                width = cardWidth,
                height = (rect.height * pxPerPt).roundToInt(),
                watermark = watermark?.let { cardWatermark(it, cardWidth) },
            )
        }
        codec.renderCardSheet(
            sheet = ImageSize(width, height),
            cards = sheetCards,
            type = if (format == ExportFormat.PNG) EncodedImageType.PNG else EncodedImageType.JPEG,
            quality = ExportPresets.jpegQuality(quality),
        )
    }

    /** Watermark kartu: kartu diperlakukan seperti gambar selebar acuan, jadi teks tetap terbaca di kartu kecil. */
    private fun cardWatermark(options: WatermarkOptions, cardWidthPx: Int): WatermarkSpec? =
        WatermarkLayout.spec(options, WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT, cardWidthPx / WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT)

    private suspend fun render(
        page: Page,
        format: ExportFormat,
        quality: Quality,
        watermark: WatermarkOptions?,
        paper: PaperSize,
    ): EncodedImage = withContext(dispatchers.default) {
        val source = page.processedPath.toPath()
        if (!fileStore.exists(source)) throw MissingPageException(page.id)
        codec.renderForExport(
            source = source,
            maxLongSide = ExportPresets.maxLongSide(quality),
            type = if (format == ExportFormat.PNG) EncodedImageType.PNG else EncodedImageType.JPEG,
            quality = ExportPresets.jpegQuality(quality),
        ) { size -> watermark?.let { watermarkSpec(it, format, paper, size.width, size.height) } }
    }

    /**
     * PDF: ukuran mengikuti lebar halaman dan skala gambar di halaman. Gambar: gambar dianggap selebar A4.
     * Watermark tetap tampak sama besar di kertas, apa pun preset kualitasnya.
     */
    private fun watermarkSpec(options: WatermarkOptions, format: ExportFormat, paper: PaperSize, width: Int, height: Int): WatermarkSpec? =
        if (format == ExportFormat.PDF) {
            val page = PaperLayout.pageSize(paper, width, height)
            val placed = PaperLayout.fit(page, width, height)
            WatermarkLayout.spec(options, page.width, width / placed.width)
        } else {
            WatermarkLayout.spec(options, WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT, width / WatermarkLayout.IMAGE_REFERENCE_WIDTH_PT)
        }

    private companion object {
        /** Kartu punya depan dan (opsional) belakang. */
        const val MAX_CARD_SIDES = 2
    }

    private class MissingPageException(pageId: String) : IllegalStateException("Processed page $pageId is missing")
}
