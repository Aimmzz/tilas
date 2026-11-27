package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.IdGenerator
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.common.card.IdCard
import com.aimcode.tilas.core.data.mapper.toEntity
import com.aimcode.tilas.core.data.mapper.toModel
import com.aimcode.tilas.core.database.dao.DocumentDao
import com.aimcode.tilas.core.database.dao.PageDao
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.storage.FileStore
import com.aimcode.tilas.core.storage.ImageCodec
import com.aimcode.tilas.core.storage.ImageFilters
import com.aimcode.tilas.core.storage.ImageSize
import com.aimcode.tilas.core.storage.ImageTransforms
import com.aimcode.tilas.core.storage.RgbaImage
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.Path.Companion.toPath
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock

internal class RoomPageRepository(
    private val pageDao: PageDao,
    private val documentDao: DocumentDao,
    private val fileStore: FileStore,
    private val imageCodec: ImageCodec,
    private val ids: IdGenerator,
    private val clock: Clock,
    private val dispatchers: DispatcherProvider,
) : PageRepository {

    /** Satu halaman diproses dalam satu waktu: halaman 2480 px butuh ±35 MB per salinan piksel. */
    private val renderLock = Mutex()

    override fun observePages(documentId: String): Flow<List<Page>> =
        pageDao.observeByDocument(documentId).map { rows -> rows.map { it.toModel(fileStore) } }.flowOn(dispatchers.io)

    override suspend fun getPages(documentId: String): Result<List<Page>, AppError> = dispatchers.io {
        pageDao.getByDocument(documentId).map { it.toModel(fileStore) }
    }

    override suspend fun addPages(documentId: String, pages: List<Page>): Result<Unit, AppError> = dispatchers.io {
        if (pages.isNotEmpty()) {
            val start = pageDao.maxIndex(documentId) + 1
            pageDao.insert(
                pages.mapIndexed { offset, page ->
                    page.copy(documentId = documentId).toEntity(fileStore, index = start + offset)
                },
            )
            touch(documentId)
        }
    }

    override suspend fun importPages(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> =
        dispatchers.ioResult {
            val space = fileStore.ensureFreeSpace()
            if (space is Result.Failure) return@ioResult space
            fileStore.prepareDocumentDirs(documentId)
            val created = mutableListOf<Page>()
            try {
                for (uri in sourceUris) {
                    val page = importPage(documentId, uri) ?: run {
                        created.forEach(::deleteFiles)
                        return@ioResult Result.Failure(AppError.FileMissing)
                    }
                    created += page
                }
                val start = pageDao.maxIndex(documentId) + 1
                val indexed = created.mapIndexed { offset, page -> page.copy(index = start + offset) }
                pageDao.insert(indexed.map { it.toEntity(fileStore) })
                touch(documentId)
                Result.Success(indexed)
            } catch (e: Throwable) {
                created.forEach(::deleteFiles)
                throw e
            }
        }

    /** Satu halaman: salin (I/O), lalu buat versi proses dan thumbnail (CPU). `null` kalau sumber tidak bisa dibaca. */
    private suspend fun importPage(documentId: String, uri: String): Page? {
        val pageId = ids.newId()
        val original = fileStore.originalPagePath(documentId, pageId)
        val processed = fileStore.processedPagePath(documentId, pageId)
        val thumb = fileStore.thumbnailPath(documentId, pageId)
        val page = Page(
            id = pageId,
            documentId = documentId,
            index = 0,
            originalPath = original.toString(),
            processedPath = processed.toString(),
            thumbPath = thumb.toString(),
            filter = PageFilter.ORIGINAL,
            rotation = 0,
            crop = null,
            widthPx = 0,
            heightPx = 0,
        )
        return try {
            imageCodec.copyFromUri(uri, original)
            val size = withContext(dispatchers.default) {
                val size = imageCodec.readSize(original)
                imageCodec.writeScaledJpeg(original, processed, ImageCodec.PROCESS_LONG_SIDE, ImageCodec.PROCESS_QUALITY)
                imageCodec.writeScaledJpeg(processed, thumb, ImageCodec.THUMB_LONG_SIDE, ImageCodec.THUMB_QUALITY)
                size
            }
            page.copy(widthPx = size.width, heightPx = size.height)
        } catch (e: CancellationException) {
            deleteFiles(page)
            throw e
        } catch (_: Exception) {
            // Sumber hilang/tidak bisa dibaca atau bukan gambar.
            deleteFiles(page)
            null
        }
    }

    private fun deleteFiles(page: Page) {
        listOf(page.originalPath, page.processedPath, page.thumbPath).forEach { fileStore.delete(it.toPath()) }
    }

    override suspend fun applyEdits(page: Page): Result<Page, AppError> = dispatchers.ioResult {
        val document = documentDao.getById(page.documentId)
        if (document == null || pageDao.getById(page.id) == null) return@ioResult Result.Failure(AppError.FileMissing)
        if (!fileStore.exists(page.originalPath.toPath())) return@ioResult Result.Failure(AppError.FileMissing)
        render(page, card = document.type == DocumentType.CARD.name)
        pageDao.update(page.toEntity(fileStore))
        touch(page.documentId)
        Result.Success(page)
    }

    override suspend fun replacePage(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> =
        dispatchers.ioResult {
            val space = fileStore.ensureFreeSpace()
            if (space is Result.Failure) return@ioResult space
            val old = pageDao.getById(pageId)?.toModel(fileStore) ?: return@ioResult Result.Failure(AppError.FileMissing)
            val replacement = importPage(documentId, sourceUri) ?: return@ioResult Result.Failure(AppError.FileMissing)
            if (!pageDao.replace(pageId, replacement.toEntity(fileStore))) {
                deleteFiles(replacement)
                return@ioResult Result.Failure(AppError.FileMissing)
            }
            deleteFiles(old)
            touch(documentId)
            Result.Success(replacement.copy(index = old.index))
        }

    /**
     * Asli → crop/perspektif → putar → filter → `_proc.jpg`, lalu thumbnail dari `_proc`.
     * Kartu: crop dikunci ke rasio ID-1 dan hasilnya tepat 1012 × 638 px (tegak: 638 × 1012), SPEC §7.6.
     * Ditulis ke file sementara lalu dipindah, jadi gambar lama tetap utuh kalau proses gagal di tengah.
     */
    private suspend fun render(page: Page, card: Boolean) = withContext(dispatchers.default) {
        renderLock.withLock {
            val processed = page.processedPath.toPath()
            val thumb = page.thumbPath.toPath()
            val processedTemp = fileStore.tempPathFor(processed)
            val thumbTemp = fileStore.tempPathFor(thumb)
            try {
                var image = imageCodec.decode(page.originalPath.toPath(), ImageCodec.PROCESS_LONG_SIDE)
                page.crop?.let { image = warp(image, it, card) }
                image = ImageTransforms.rotate(image, page.rotation)
                ImageFilters.apply(image, page.filter)
                imageCodec.encodeJpeg(image, processedTemp, ImageCodec.PROCESS_QUALITY)
                imageCodec.writeScaledJpeg(processedTemp, thumbTemp, ImageCodec.THUMB_LONG_SIDE, ImageCodec.THUMB_QUALITY)
                fileStore.replaceWith(processedTemp, processed)
                fileStore.replaceWith(thumbTemp, thumb)
            } finally {
                fileStore.delete(processedTemp)
                fileStore.delete(thumbTemp)
            }
        }
    }

    private fun warp(image: RgbaImage, quad: CropQuad, card: Boolean): RgbaImage {
        if (!card) return ImageTransforms.warpPerspective(image, quad, ImageCodec.PROCESS_LONG_SIDE)
        val natural = ImageTransforms.outputSize(quad, image.width, image.height, ImageCodec.PROCESS_LONG_SIDE, IdCard.ASPECT_RATIO)
        val (width, height) = IdCard.outputSize(vertical = natural.height > natural.width)
        return ImageTransforms.warpPerspective(image, quad, exactSize = ImageSize(width, height))
    }

    override suspend fun updatePage(page: Page): Result<Unit, AppError> = dispatchers.io {
        pageDao.update(page.toEntity(fileStore))
        touch(page.documentId)
    }

    override suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError> =
        dispatchers.ioResult {
            if (pageDao.reorder(documentId, orderedIds)) {
                touch(documentId)
                Result.Success(Unit)
            } else {
                Result.Failure(AppError.Unknown(IllegalArgumentException("Page ids do not match document $documentId")))
            }
        }

    override suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError> = dispatchers.io {
        val page = pageDao.getById(pageId)
        if (page != null && pageDao.deleteAndReindex(documentId, pageId)) {
            listOf(page.originalPath, page.processedPath, page.thumbPath).forEach { fileStore.delete(fileStore.resolve(it)) }
            touch(documentId)
        }
    }

    private suspend fun touch(documentId: String) {
        documentDao.touch(documentId, clock.now().toEpochMilliseconds())
    }
}
