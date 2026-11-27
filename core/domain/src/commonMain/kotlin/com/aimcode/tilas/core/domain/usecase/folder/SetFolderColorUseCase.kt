package com.aimcode.tilas.core.domain.usecase.folder

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.model.FolderColor

public class SetFolderColorUseCase(private val folders: FolderRepository) {
    public suspend operator fun invoke(id: String, color: FolderColor): Result<Unit, AppError> =
        folders.setFolderColor(id, color)
}
