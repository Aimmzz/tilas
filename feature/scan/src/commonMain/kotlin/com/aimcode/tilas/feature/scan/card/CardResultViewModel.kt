package com.aimcode.tilas.feature.scan.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.page.ObservePagesUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** M4: tampilkan sisi kartu. Crop otomatis ID-1 dan tata letak export menyusul di M7. */
class CardResultViewModel(
    documentId: String,
    observeDocument: ObserveDocumentUseCase,
    observePages: ObservePagesUseCase,
) : ViewModel() {

    private val _effects = Channel<CardResultEffect>(Channel.BUFFERED)
    val effects: Flow<CardResultEffect> = _effects.receiveAsFlow()

    val state: StateFlow<CardResultUiState> =
        combine(observeDocument(documentId), observePages(documentId)) { document, pages ->
            if (document == null) _effects.send(CardResultEffect.NavigateBack)
            CardResultUiState(
                isLoading = false,
                title = document?.title.orEmpty(),
                cardType = document?.cardType,
                sides = pages.take(MAX_SIDES),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CardResultUiState())

    fun onAction(action: CardResultAction) {
        when (action) {
            CardResultAction.Back -> viewModelScope.launch { _effects.send(CardResultEffect.NavigateBack) }
        }
    }

    private companion object {
        const val MAX_SIDES = 2
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
