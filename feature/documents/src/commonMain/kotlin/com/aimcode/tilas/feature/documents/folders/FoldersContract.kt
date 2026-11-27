package com.aimcode.tilas.feature.documents.folders

import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor

data class FoldersUiState(
    val isLoading: Boolean = true,
    val folders: List<Folder> = emptyList(),
    val optionsFor: Folder? = null,
    val dialog: FoldersDialog? = null,
)

sealed interface FoldersDialog {
    data class Create(val name: String = "", val color: FolderColor = FolderColor.PRIMARY) : FoldersDialog
    data class Rename(val folder: Folder, val name: String) : FoldersDialog
    data class ChangeColor(val folder: Folder, val color: FolderColor) : FoldersDialog
    data class ConfirmDelete(val folder: Folder) : FoldersDialog
}

sealed interface FoldersAction {
    data class OpenFolder(val folder: Folder) : FoldersAction
    data class ShowOptions(val folder: Folder) : FoldersAction
    data object DismissOptions : FoldersAction

    data object StartCreate : FoldersAction
    data object StartRename : FoldersAction
    data object StartChangeColor : FoldersAction
    data object StartDelete : FoldersAction
    data class NameChange(val name: String) : FoldersAction
    data class ColorChange(val color: FolderColor) : FoldersAction

    data object ConfirmDialog : FoldersAction
    data object DismissDialog : FoldersAction
}

sealed interface FoldersEffect {
    /** Buka Beranda dengan filter folder ini. */
    data class OpenFolder(val folderId: String) : FoldersEffect
    data object ShowError : FoldersEffect
}
