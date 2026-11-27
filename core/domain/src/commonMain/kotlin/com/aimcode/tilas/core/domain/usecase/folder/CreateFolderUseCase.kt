package com.aimcode.tilas.core.domain.usecase.folder

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor

public class CreateFolderUseCase(private val folders: FolderRepository) {
    public suspend operator fun invoke(name: String, color: FolderColor): Result<Folder, AppError> {
        val clean = FolderNameRules.normalize(name)
            ?: return Result.Failure(AppError.Unknown(IllegalArgumentException("Blank folder name")))
        return folders.createFolder(clean, color)
    }
}
