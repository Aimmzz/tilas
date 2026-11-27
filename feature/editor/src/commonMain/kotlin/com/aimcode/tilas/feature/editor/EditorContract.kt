package com.aimcode.tilas.feature.editor

import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF

data class EditorUiState(
    val isLoading: Boolean = true,
    val documentId: String = "",
    val title: String = "",
    val documentType: DocumentType = DocumentType.DOCUMENT,
    val pages: List<Page> = emptyList(),
    /** Halaman aktif (indeks di [pages]). */
    val currentIndex: Int = 0,
    val mode: EditorMode = EditorMode.Filter,
    /** Sudut crop yang sedang digeser, relatif terhadap gambar asli. Hanya ada di [EditorMode.Crop]. */
    val cropDraft: List<PointF>? = null,
    /** Sedang memproses gambar; input editor dikunci. */
    val isBusy: Boolean = false,
    /** Ditampilkan kalau proses berjalan lebih dari 300 ms. */
    val progress: EditorProgress? = null,
    val dialog: EditorDialog? = null,
) {
    val currentPage: Page? get() = pages.getOrNull(currentIndex)

    /** "Simpan" aktif kalau ada halaman, tidak sedang memproses, dan tidak ada crop yang belum diterapkan. */
    val canExport: Boolean get() = !isLoading && pages.isNotEmpty() && !isBusy && cropDraft == null
}

enum class EditorMode { Filter, Crop }

sealed interface EditorProgress {
    data object SinglePage : EditorProgress
    data class Pages(val done: Int, val total: Int) : EditorProgress
}

sealed interface EditorDialog {
    data class Rename(val text: String) : EditorDialog
    data class DeletePage(val pageNumber: Int, val isLastPage: Boolean) : EditorDialog
}

sealed interface EditorAction {
    data object Back : EditorAction
    data class SelectPage(val index: Int) : EditorAction
    data class SelectMode(val mode: EditorMode) : EditorAction
    data object Rotate : EditorAction
    data class SetFilter(val filter: PageFilter) : EditorAction
    data object ApplyFilterToAll : EditorAction
    data object Rescan : EditorAction
    data object AddPages : EditorAction
    data object Export : EditorAction
    data object StartDelete : EditorAction

    /** Urutan baru setelah halaman diseret di strip. */
    data class Reorder(val orderedIds: List<String>) : EditorAction

    /** [position] relatif terhadap gambar asli (sudah dikonversi dari tampilan yang diputar). */
    data class MoveCropCorner(val index: Int, val position: PointF) : EditorAction
    data object ResetCrop : EditorAction
    data object ApplyCrop : EditorAction
    data object CancelCrop : EditorAction

    data object StartRename : EditorAction
    data class RenameTextChange(val text: String) : EditorAction
    data object ConfirmDialog : EditorAction
    data object DismissDialog : EditorAction
}

sealed interface EditorEffect {
    /** Kembali ke Beranda, juga kalau dokumen dihapus. */
    data object NavigateBack : EditorEffect
    data class RequestAddPages(val documentId: String) : EditorEffect
    data class RequestRescan(val documentId: String, val pageId: String) : EditorEffect
    data class RequestExport(val documentId: String) : EditorEffect
    data object ShowError : EditorEffect
}
