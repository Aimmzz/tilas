package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.IdGenerator
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.data.mapper.toEntity
import com.aimcode.tilas.core.data.mapper.toModel
import com.aimcode.tilas.core.database.dao.DocumentDao
import com.aimcode.tilas.core.database.dao.PageDao
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.storage.FileStore
import com.aimcode.tilas.core.storage.ImageCodec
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
