package com.aimcode.tilas.core.domain.usecase.folder

import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.model.Folder
import kotlinx.coroutines.flow.Flow

public class ObserveFoldersUseCase(private val folders: FolderRepository) {
    public operator fun invoke(): Flow<List<Folder>> = folders.observeFolders()
}
