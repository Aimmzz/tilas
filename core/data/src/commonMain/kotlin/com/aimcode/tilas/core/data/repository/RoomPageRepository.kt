package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.data.mapper.toEntity
import com.aimcode.tilas.core.data.mapper.toModel
import com.aimcode.tilas.core.database.dao.DocumentDao
import com.aimcode.tilas.core.database.dao.PageDao
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.storage.FileStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

internal class RoomPageRepository(
    private val pageDao: PageDao,
    private val documentDao: DocumentDao,
    private val fileStore: FileStore,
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
