package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.IdGenerator
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.data.mapper.toModel
import com.aimcode.tilas.core.database.dao.FolderDao
import com.aimcode.tilas.core.database.entity.FolderEntity
import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

internal class RoomFolderRepository(
    private val folderDao: FolderDao,
    private val ids: IdGenerator,
    private val clock: Clock,
    private val dispatchers: DispatcherProvider,
) : FolderRepository {

    override fun observeFolders(): Flow<List<Folder>> =
        folderDao.observeAll().map { rows -> rows.map { it.toModel() } }.flowOn(dispatchers.io)

    override suspend fun createFolder(name: String, color: FolderColor): Result<Folder, AppError> = dispatchers.io {
        val entity = FolderEntity(
            id = ids.newId(),
            name = name.trim(),
            color = color.name,
            createdAt = clock.now().toEpochMilliseconds(),
            sortOrder = folderDao.maxSortOrder() + 1,
        )
        folderDao.insert(entity)
        entity.toModel(documentCount = 0)
    }

    override suspend fun renameFolder(id: String, name: String): Result<Unit, AppError> = dispatchers.io {
        folderDao.rename(id, name.trim())
    }

    override suspend fun setFolderColor(id: String, color: FolderColor): Result<Unit, AppError> = dispatchers.io {
        folderDao.setColor(id, color.name)
    }

    override suspend fun deleteFolder(id: String): Result<Unit, AppError> = dispatchers.io {
        folderDao.delete(id)
    }
}
