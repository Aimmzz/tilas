package com.aimcode.tilas.feature.editor

import com.aimcode.tilas.core.model.Page

data class EditorUiState(
    val isLoading: Boolean = true,
    val title: String = "",
    val pages: List<Page> = emptyList(),
)

sealed interface EditorAction {
    data object Back : EditorAction
}

sealed interface EditorEffect {
    /** Kembali ke Beranda, juga kalau dokumen dihapus dari tempat lain. */
    data object NavigateBack : EditorEffect
}
