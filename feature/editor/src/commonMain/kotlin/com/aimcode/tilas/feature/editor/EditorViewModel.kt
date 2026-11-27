package com.aimcode.tilas.feature.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.page.ObservePagesUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** M4: pratinjau halaman saja. Filter, crop, putar, urutkan, dan hapus menyusul di M5. */
class EditorViewModel(
    documentId: String,
    observeDocument: ObserveDocumentUseCase,
    observePages: ObservePagesUseCase,
) : ViewModel() {

    private val _effects = Channel<EditorEffect>(Channel.BUFFERED)
    val effects: Flow<EditorEffect> = _effects.receiveAsFlow()

    val state: StateFlow<EditorUiState> =
        combine(observeDocument(documentId), observePages(documentId)) { document, pages -> document to pages }
            .onEach { (document, _) -> if (document == null) _effects.send(EditorEffect.NavigateBack) }
            .map { (document, pages) ->
                EditorUiState(isLoading = false, title = document?.title.orEmpty(), pages = pages)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), EditorUiState())

    fun onAction(action: EditorAction) {
        when (action) {
            EditorAction.Back -> viewModelScope.launch { _effects.send(EditorEffect.NavigateBack) }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
