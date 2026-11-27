package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.IdGenerator
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.data.mapper.toModel
import com.aimcode.tilas.core.database.dao.DocumentDao
import com.aimcode.tilas.core.database.dao.escapeLike
import com.aimcode.tilas.core.database.entity.DocumentEntity
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.storage.FileStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

internal class RoomDocumentRepository(
    private val documentDao: DocumentDao,
    private val fileStore: FileStore,
    private val ids: IdGenerator,
    private val clock: Clock,
    private val dispatchers: DispatcherProvider,
) : DocumentRepository {

    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> =
        documentDao.observe(
            query = escapeLike(query.trim()),
            folderId = folderId,
            sortByName = sortOrder == SortOrder.NAME_ASC,
        ).map { rows -> rows.map { it.toModel(fileStore) } }.flowOn(dispatchers.io)

    override fun observeDocument(id: String): Flow<Document?> =
        documentDao.observeById(id).map { it?.toModel(fileStore) }.flowOn(dispatchers.io)

    override fun observeDocumentCount(): Flow<Int> = documentDao.observeCount().flowOn(dispatchers.io)

    override suspend fun getAllTitles(): Result<List<String>, AppError> = dispatchers.io { documentDao.getAllTitles() }

    override suspend fun createDocument(
        title: String,
        type: DocumentType,
        cardType: CardType?,
        folderId: String?,
    ): Result<Document, AppError> = dispatchers.ioResult {
        when (val space = fileStore.ensureFreeSpace()) {
            is Result.Failure -> space
            is Result.Success -> {
                val now = clock.now().toEpochMilliseconds()
                val entity = DocumentEntity(
                    id = ids.newId(),
                    title = title,
                    type = type.name,
                    cardType = cardType?.name,
                    folderId = folderId,
                    createdAt = now,
                    updatedAt = now,
                    lastExportPath = null,
                )
                fileStore.prepareDocumentDirs(entity.id)
                documentDao.insert(entity)
                Result.Success(entity.toModel(pageCount = 0, coverThumbPath = null))
            }
        }
    }

    override suspend fun renameDocument(id: String, title: String): Result<Unit, AppError> = dispatchers.io {
        documentDao.rename(id, title, clock.now().toEpochMilliseconds())
    }

    override suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError> = dispatchers.io {
        documentDao.moveToFolder(id, folderId, clock.now().toEpochMilliseconds())
    }

    // File dulu baru baris DB; dua-duanya idempoten, jadi aman diulang kalau gagal di tengah.
    override suspend fun deleteDocument(id: String): Result<Unit, AppError> = dispatchers.io {
        fileStore.deleteDocument(id)
        documentDao.delete(id)
    }
}
