package com.aimcode.tilas.feature.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.RenameDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.page.ApplyFilterToAllUseCase
import com.aimcode.tilas.core.domain.usecase.page.CropPageUseCase
import com.aimcode.tilas.core.domain.usecase.page.DeletePageUseCase
import com.aimcode.tilas.core.domain.usecase.page.ObservePagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.ReorderPagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.RotatePageUseCase
import com.aimcode.tilas.core.domain.usecase.page.SetPageFilterUseCase
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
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
 * Editor halaman (SPEC §7.4). Setiap perubahan langsung disimpan: tidak ada tombol "simpan perubahan".
 * Gambar diproses satu halaman dalam satu waktu; dialog progres muncul kalau proses lebih dari 300 ms.
 */
class EditorViewModel(
    private val documentId: String,
    startPage: Int,
    observeDocument: ObserveDocumentUseCase,
    observePages: ObservePagesUseCase,
    private val renameDocument: RenameDocumentUseCase,
    private val rotatePage: RotatePageUseCase,
    private val setPageFilter: SetPageFilterUseCase,
    private val applyFilterToAll: ApplyFilterToAllUseCase,
    private val cropPage: CropPageUseCase,
    private val deletePage: DeletePageUseCase,
    private val reorderPages: ReorderPagesUseCase,
) : ViewModel() {

    private data class Local(
        val currentIndex: Int,
        val mode: EditorMode = EditorMode.Filter,
        val cropDraft: List<PointF>? = null,
        val isBusy: Boolean = false,
        val progress: EditorProgress? = null,
        val dialog: EditorDialog? = null,
        /** Jumlah halaman sebelum "+" ditekan: halaman baru pertama dibuka setelah import selesai. */
        val jumpAfterCount: Int? = null,
    )

    private val local = MutableStateFlow(Local(currentIndex = startPage.coerceAtLeast(0)))
    private val _effects = Channel<EditorEffect>(Channel.BUFFERED)
    val effects: Flow<EditorEffect> = _effects.receiveAsFlow()
    private var progressJob: Job? = null

    /** Editor ditutup sekali saja, walau dokumen hilang dan hasil hapus datang bersamaan. */
    private var leaving = false

    val state: StateFlow<EditorUiState> =
        combine(observeDocument(documentId), observePages(documentId), local) { document, pages, ui ->
            if (document == null) {
                leave()
                return@combine EditorUiState(isLoading = false, documentId = documentId)
            }
            val jumpTo = ui.jumpAfterCount?.takeIf { pages.size > it }
            if (jumpTo != null) local.update { it.copy(currentIndex = jumpTo, jumpAfterCount = null) }
            EditorUiState(
                isLoading = false,
                documentId = documentId,
                title = document.title,
                documentType = document.type,
                pages = pages,
                currentIndex = (jumpTo ?: ui.currentIndex).coerceIn(0, (pages.size - 1).coerceAtLeast(0)),
                mode = ui.mode,
                cropDraft = ui.cropDraft,
                isBusy = ui.isBusy,
                progress = ui.progress,
                dialog = ui.dialog,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), EditorUiState(documentId = documentId))

    fun onAction(action: EditorAction) {
        val current = state.value
        when (action) {
            EditorAction.Back -> if (current.mode == EditorMode.Crop) onAction(EditorAction.CancelCrop) else send(EditorEffect.NavigateBack)
            is EditorAction.SelectPage -> local.update {
                // Pindah halaman membatalkan crop yang belum diterapkan.
                it.copy(currentIndex = action.index, cropDraft = null, mode = if (it.mode == EditorMode.Crop) EditorMode.Filter else it.mode)
            }
            is EditorAction.SelectMode -> selectMode(action.mode, current)
            EditorAction.Rotate -> current.currentPage?.let { page -> runEdit { rotatePage(page) } }
            is EditorAction.SetFilter -> current.currentPage?.let { page -> runEdit { setPageFilter(page, action.filter) } }
            EditorAction.ApplyFilterToAll -> current.currentPage?.let { applyToAll(it.filter) }
            EditorAction.Rescan -> current.currentPage?.let { send(EditorEffect.RequestRescan(documentId, it.id)) }
            EditorAction.AddPages -> {
                local.update { it.copy(jumpAfterCount = current.pages.size) }
                send(EditorEffect.RequestAddPages(documentId))
            }
            EditorAction.Export -> if (current.canExport) send(EditorEffect.RequestExport(documentId))
            EditorAction.StartDelete -> current.currentPage?.let {
                local.update { ui -> ui.copy(dialog = EditorDialog.DeletePage(current.currentIndex + 1, current.pages.size == 1)) }
            }
            is EditorAction.Reorder -> reorder(action.orderedIds, current)
            is EditorAction.MoveCropCorner -> local.update { ui ->
                val draft = ui.cropDraft ?: return@update ui
                ui.copy(cropDraft = draft.toMutableList().also { it[action.index] = action.position })
            }
            EditorAction.ResetCrop -> local.update { it.copy(cropDraft = CropGeometry.FULL) }
            EditorAction.CancelCrop -> local.update { it.copy(mode = EditorMode.Filter, cropDraft = null) }
            EditorAction.ApplyCrop -> {
                val page = current.currentPage
                val draft = current.cropDraft
                local.update { it.copy(mode = EditorMode.Filter, cropDraft = null) }
                if (page != null && draft != null) runEdit { cropPage(page, CropGeometry.quad(draft)) }
            }
            EditorAction.StartRename -> local.update { it.copy(dialog = EditorDialog.Rename(current.title)) }
            is EditorAction.RenameTextChange -> local.update { ui ->
                if (ui.dialog is EditorDialog.Rename) ui.copy(dialog = EditorDialog.Rename(action.text)) else ui
            }
            EditorAction.ConfirmDialog -> confirmDialog(current)
            EditorAction.DismissDialog -> local.update { it.copy(dialog = null) }
        }
    }

    private fun selectMode(mode: EditorMode, current: EditorUiState) {
        val page = current.currentPage ?: return
        local.update {
            when (mode) {
                EditorMode.Crop -> it.copy(mode = mode, cropDraft = CropGeometry.corners(page.crop))
                EditorMode.Filter -> it.copy(mode = mode, cropDraft = null)
            }
        }
    }

    private fun confirmDialog(current: EditorUiState) {
        when (val dialog = current.dialog) {
            is EditorDialog.Rename -> viewModelScope.launch {
                when (renameDocument(documentId, dialog.text)) {
                    is Result.Success -> local.update { it.copy(dialog = null) }
                    is Result.Failure -> send(EditorEffect.ShowError)
                }
            }
            is EditorDialog.DeletePage -> {
                val page = current.currentPage ?: return
                local.update { it.copy(dialog = null) }
                viewModelScope.launch {
                    when (val result = deletePage(documentId, page.id)) {
                        is Result.Success -> if (result.data) leave()
                        is Result.Failure -> send(EditorEffect.ShowError)
                    }
                }
            }
            null -> Unit
        }
    }

    private fun reorder(orderedIds: List<String>, current: EditorUiState) {
        val currentId = current.currentPage?.id
        val newIndex = orderedIds.indexOf(currentId).takeIf { it >= 0 } ?: current.currentIndex
        local.update { it.copy(currentIndex = newIndex) }
        viewModelScope.launch {
            if (reorderPages(documentId, orderedIds) is Result.Failure) send(EditorEffect.ShowError)
        }
    }

    private fun applyToAll(filter: PageFilter) {
        runBusy { onProgress ->
            applyFilterToAll(documentId, filter) { done, total -> onProgress(EditorProgress.Pages(done, total)) }
        }
    }

    private fun runEdit(block: suspend () -> Result<Page, AppError>) {
        runBusy { block() }
    }

    /** Kunci editor selama [block] berjalan; dialog progres baru muncul setelah [PROGRESS_DELAY_MS]. */
    private fun <T> runBusy(block: suspend (onProgress: (EditorProgress) -> Unit) -> Result<T, AppError>) {
        if (local.value.isBusy) return
        local.update { it.copy(isBusy = true) }
        var latest: EditorProgress = EditorProgress.SinglePage
        progressJob = viewModelScope.launch {
            delay(PROGRESS_DELAY_MS)
            local.update { it.copy(progress = latest) }
        }
        viewModelScope.launch {
            val result = block { progress ->
                latest = progress
                local.update { if (it.progress != null) it.copy(progress = progress) else it }
            }
            progressJob?.cancel()
            local.update { it.copy(isBusy = false, progress = null) }
            if (result is Result.Failure) send(EditorEffect.ShowError)
        }
    }

    private fun send(effect: EditorEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    internal companion object {
        const val PROGRESS_DELAY_MS = 300L
        private const val STOP_TIMEOUT_MS = 5_000L
    }

    private fun leave() {
        if (leaving) return
        leaving = true
        _effects.trySend(EditorEffect.NavigateBack)
    }
}
