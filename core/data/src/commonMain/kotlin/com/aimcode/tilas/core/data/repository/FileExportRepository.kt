package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.ExportRepository
import com.aimcode.tilas.core.storage.FileStore

internal class FileExportRepository(
    private val fileStore: FileStore,
    private val dispatchers: DispatcherProvider,
) : ExportRepository {

    override suspend fun clearTemporaryExports(): Result<Unit, AppError> = dispatchers.io { fileStore.clearExports() }
}
