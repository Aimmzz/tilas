package com.aimcode.tilas.feature.scan.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.common.card.IdCard
import com.aimcode.tilas.core.domain.usecase.card.CropCardSideUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.page.ObservePagesUseCase
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.Page
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Layar hasil kartu (SPEC §7.6): status sisi, pratinjau lembar A4, tata letak, crop manual berbingkai ID-1.
 * Sisi yang belum terpotong (rasio di luar toleransi) membuka crop manual otomatis, sekali per halaman.
 */
class CardResultViewModel(
    private val documentId: String,
    observeDocument: ObserveDocumentUseCase,
    observePages: ObservePagesUseCase,
    private val cropCardSide: CropCardSideUseCase,
) : ViewModel() {

    private data class Local(
        val layout: CardLayout = CardLayout.STACKED,
        val sheet: CardResultSheet? = null,
        val crop: CardCropState? = null,
        val isBusy: Boolean = false,
    )

    private val local = MutableStateFlow(Local())
    private val sidesFlow = MutableStateFlow<List<Page>>(emptyList())
    private val autoOpened = mutableSetOf<String>()

    private val _effects = Channel<CardResultEffect>(Channel.BUFFERED)
    val effects: Flow<CardResultEffect> = _effects.receiveAsFlow()

    val state: StateFlow<CardResultUiState> =
        combine(observeDocument(documentId), sidesFlow, local) { document, sides, ui ->
            CardResultUiState(
                isLoading = document == null && sides.isEmpty(),
                documentId = documentId,
                title = document?.title.orEmpty(),
                cardType = document?.cardType,
                sides = sides,
                layout = ui.layout,
                sheet = ui.sheet,
                crop = ui.crop,
                isBusy = ui.isBusy,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CardResultUiState(documentId = documentId))

    init {
        viewModelScope.launch {
            observeDocument(documentId).collect { if (it == null) send(CardResultEffect.NavigateBack) }
        }
        viewModelScope.launch {
            observePages(documentId).collect { pages ->
                val sides = pages.take(MAX_SIDES)
                sidesFlow.value = sides
                openRequiredCrop(sides)
            }
        }
    }

    fun onAction(action: CardResultAction) {
        val current = state.value
        when (action) {
            CardResultAction.Back -> when {
                local.value.crop != null -> cancelCrop()
                local.value.sheet != null -> local.update { it.copy(sheet = null) }
                else -> send(CardResultEffect.NavigateBack)
            }
            is CardResultAction.SelectLayout -> local.update { it.copy(layout = action.layout) }
            is CardResultAction.TapSide -> when {
                action.index < current.sides.size -> local.update { it.copy(sheet = CardResultSheet.SideOptions(action.index)) }
                action.index == 1 && current.sides.size == 1 -> send(CardResultEffect.RequestAddBack(documentId))
            }
            CardResultAction.StartRedo -> when (current.sides.size) {
                0 -> Unit
                1 -> rescan(current.sides[0])
                else -> local.update { it.copy(sheet = CardResultSheet.RedoSide) }
            }
            is CardResultAction.RescanSide -> current.sides.getOrNull(action.index)?.let {
                local.update { ui -> ui.copy(sheet = null) }
                rescan(it)
            }
            is CardResultAction.AdjustCrop -> current.sides.getOrNull(action.index)?.let {
                local.update { ui -> ui.copy(sheet = null) }
                startCrop(it, action.index, required = false)
            }
            CardResultAction.DismissSheet -> local.update { it.copy(sheet = null) }
            is CardResultAction.MoveFrame -> updateCrop { it.copy(frame = CardFrameGeometry.move(it.frame, action.dx, action.dy)) }
            is CardResultAction.ResizeFrame -> updateCrop {
                it.copy(frame = CardFrameGeometry.resize(it.frame, action.corner, action.dx, action.dy, it.imageWidth, it.imageHeight, it.vertical))
            }
            CardResultAction.RotateFrame -> updateCrop {
                it.copy(frame = CardFrameGeometry.rotate(it.imageWidth, it.imageHeight, it.vertical), vertical = !it.vertical)
            }
            CardResultAction.ApplyCrop -> applyCrop()
            CardResultAction.CancelCrop -> cancelCrop()
            CardResultAction.Continue -> if (current.canContinue) send(CardResultEffect.RequestExport(documentId, current.layout))
        }
    }

    private fun openRequiredCrop(sides: List<Page>) {
        if (local.value.crop != null || local.value.isBusy) return
        val index = sides.indexOfFirst { it.crop == null && it.id !in autoOpened }
        if (index < 0) return
        val page = sides[index]
        autoOpened += page.id
        startCrop(page, index, required = true)
    }

    private fun startCrop(page: Page, index: Int, required: Boolean) {
        val vertical = page.crop
            ?.let { CardFrameGeometry.isVertical(CardFrameGeometry.fromQuad(it), page.widthPx, page.heightPx) }
            ?: IdCard.isVertical(page.widthPx, page.heightPx)
        val crop = CardCropState(
            pageId = page.id,
            sideIndex = index,
            imagePath = page.originalPath,
            imageWidth = page.widthPx.coerceAtLeast(1),
            imageHeight = page.heightPx.coerceAtLeast(1),
            frame = CardFrameGeometry.initial(page.widthPx, page.heightPx, vertical, page.crop),
            vertical = vertical,
            required = required,
        )
        local.update { it.copy(crop = crop, sheet = null) }
    }

    private inline fun updateCrop(transform: (CardCropState) -> CardCropState) {
        if (local.value.isBusy) return
        local.update { ui -> ui.crop?.let { ui.copy(crop = transform(it)) } ?: ui }
    }

    private fun applyCrop() {
        val crop = local.value.crop ?: return
        if (local.value.isBusy) return
        val page = sidesFlow.value.firstOrNull { it.id == crop.pageId } ?: return cancelCrop()
        local.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            when (cropCardSide(page, CardFrameGeometry.toQuad(crop.frame))) {
                is Result.Success -> local.update { it.copy(isBusy = false, crop = null) }
                is Result.Failure -> {
                    local.update { it.copy(isBusy = false) }
                    send(CardResultEffect.ShowError)
                }
            }
            // Sisi lain yang juga perlu dipotong dibuka berikutnya.
            openRequiredCrop(sidesFlow.value)
        }
    }

    private fun cancelCrop() {
        if (local.value.isBusy) return
        local.update { it.copy(crop = null) }
        openRequiredCrop(sidesFlow.value)
    }

    private fun rescan(page: Page) {
        send(CardResultEffect.RequestRescan(documentId, page.id))
    }

    private fun send(effect: CardResultEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val MAX_SIDES = 2
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
