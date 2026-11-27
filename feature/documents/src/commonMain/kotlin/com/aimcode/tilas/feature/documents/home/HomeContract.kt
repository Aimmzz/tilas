package com.aimcode.tilas.feature.documents.home

import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.core.model.SortOrder

data class HomeUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    /** Jumlah semua dokumen (subjudul dan chip "Semua · N"), tidak terpengaruh filter. */
    val totalCount: Int = 0,
    val folders: List<Folder> = emptyList(),
    /** `null` = semua folder. */
    val selectedFolderId: String? = null,
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
    val documents: List<Document> = emptyList(),
    val sheet: HomeSheet? = null,
    val dialog: HomeDialog? = null,
) {
    val isFiltering: Boolean get() = query.isNotBlank() || selectedFolderId != null
}

sealed interface HomeSheet {
    data class DocumentOptions(val document: Document) : HomeSheet
    data class MoveToFolder(val document: Document) : HomeSheet
}

sealed interface HomeDialog {
    data class Rename(val document: Document, val title: String) : HomeDialog
    data class ConfirmDelete(val document: Document) : HomeDialog
    data class CreateFolder(val name: String = "", val color: FolderColor = FolderColor.PRIMARY) : HomeDialog
}

sealed interface HomeAction {
    data class QueryChange(val query: String) : HomeAction
    data class SelectFolder(val folderId: String?) : HomeAction
    data object ToggleSort : HomeAction
    data object OpenSettings : HomeAction
    data object StartScan : HomeAction
    data class OpenDocument(val document: Document) : HomeAction

    data class ShowOptions(val document: Document) : HomeAction
    data object DismissSheet : HomeAction
    /** Bagikan cepat dengan pengaturan awal (tanpa watermark). */
    data object ShareDocument : HomeAction
    /** Buka sheet "Simpan & bagikan". */
    data object ExportDocument : HomeAction
    data object StartRename : HomeAction
    data class RenameTextChange(val title: String) : HomeAction
    data object StartMove : HomeAction
    data class MoveTo(val folderId: String?) : HomeAction
    data object StartDelete : HomeAction

    data object StartCreateFolder : HomeAction
    data class FolderNameChange(val name: String) : HomeAction
    data class FolderColorChange(val color: FolderColor) : HomeAction

    /** Konfirmasi dialog yang sedang terbuka (ganti nama, hapus, atau buat folder). */
    data object ConfirmDialog : HomeAction
    data object DismissDialog : HomeAction
}

sealed interface HomeEffect {
    data object ShowError : HomeEffect
    data object OpenSettings : HomeEffect

    /** @param folderId filter folder yang aktif, jadi folder tujuan dokumen baru. */
    data class StartScan(val folderId: String?) : HomeEffect
    data class OpenDocument(val documentId: String, val type: DocumentType) : HomeEffect
    data class ShareDocument(val documentId: String) : HomeEffect
    data class ExportDocument(val documentId: String) : HomeEffect
}
