package com.aimcode.tilas.core.domain.usecase.folder

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.FolderRepository

public class RenameFolderUseCase(private val folders: FolderRepository) {
    public suspend operator fun invoke(id: String, name: String): Result<Unit, AppError> {
        val clean = FolderNameRules.normalize(name)
            ?: return Result.Failure(AppError.Unknown(IllegalArgumentException("Blank folder name")))
        return folders.renameFolder(id, clean)
    }
}
