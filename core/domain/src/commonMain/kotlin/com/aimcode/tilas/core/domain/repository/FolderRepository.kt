package com.aimcode.tilas.core.domain.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import kotlinx.coroutines.flow.Flow

public interface FolderRepository {
    /** Folder urut sesuai urutan dibuat, beserta jumlah dokumen. */
    public fun observeFolders(): Flow<List<Folder>>

    public suspend fun createFolder(name: String, color: FolderColor): Result<Folder, AppError>

    public suspend fun renameFolder(id: String, name: String): Result<Unit, AppError>

    public suspend fun setFolderColor(id: String, color: FolderColor): Result<Unit, AppError>

    /** Dokumen di dalam folder tidak ikut terhapus, hanya keluar dari folder. */
    public suspend fun deleteFolder(id: String): Result<Unit, AppError>
}
