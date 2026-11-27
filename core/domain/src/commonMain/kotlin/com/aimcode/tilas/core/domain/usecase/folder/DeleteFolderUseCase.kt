package com.aimcode.tilas.core.domain.usecase.folder

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.FolderRepository

/** Dokumen di dalamnya tidak dihapus, hanya pindah ke "Tanpa folder". */
public class DeleteFolderUseCase(private val folders: FolderRepository) {
    public suspend operator fun invoke(id: String): Result<Unit, AppError> = folders.deleteFolder(id)
}
