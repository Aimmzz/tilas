package com.aimcode.tilas.feature.documents.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.usecase.document.DeleteDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.MoveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentCountUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentsUseCase
import com.aimcode.tilas.core.domain.usecase.document.RenameDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.folder.CreateFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.FolderNameRules
import com.aimcode.tilas.core.domain.usecase.folder.ObserveFoldersUseCase
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetSortOrderUseCase
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class HomeViewModel(
    observeDocuments: ObserveDocumentsUseCase,
    observeDocumentCount: ObserveDocumentCountUseCase,
    observeFolders: ObserveFoldersUseCase,
    observeSettings: ObserveSettingsUseCase,
    private val setSortOrder: SetSortOrderUseCase,
    private val renameDocument: RenameDocumentUseCase,
    private val moveDocument: MoveDocumentUseCase,
    private val deleteDocument: DeleteDocumentUseCase,
    private val createFolder: CreateFolderUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedFolder = MutableStateFlow<String?>(null)
    private val overlay = MutableStateFlow(Overlay())

    private val folders: Flow<List<Folder>> = observeFolders()
    private val sortOrder: Flow<SortOrder> = observeSettings().map { it.sortOrder }.distinctUntilChanged()

    // Folder terpilih yang sudah dihapus (mis. dari tab Folder) otomatis kembali ke "Semua".
    private val effectiveFolder: Flow<String?> =
        combine(selectedFolder, folders) { selected, all -> selected?.takeIf { id -> all.any { it.id == id } } }
            .distinctUntilChanged()

    // Ketikan di-debounce 250 ms; mengosongkan pencarian langsung berlaku.
    private val debouncedQuery: Flow<String> = query
        .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
        .map { it.trim() }
        .distinctUntilChanged()

    private val documents: Flow<List<Document>> =
        combine(debouncedQuery, effectiveFolder, sortOrder) { q, folder, sort -> Triple(q, folder, sort) }
            .flatMapLatest { (q, folder, sort) -> observeDocuments(q, folder, sort) }

    private val filters = combine(query, effectiveFolder, sortOrder) { q, folder, sort -> Filters(q, folder, sort) }

    val state: StateFlow<HomeUiState> =
        combine(filters, documents, folders, observeDocumentCount(), overlay) { filters, docs, folders, count, overlay ->
            HomeUiState(
                isLoading = false,
                query = filters.query,
                totalCount = count,
                folders = folders,
                selectedFolderId = filters.folderId,
                sortOrder = filters.sortOrder,
                documents = docs,
                sheet = overlay.sheet,
                dialog = overlay.dialog,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HomeUiState())

    private val effectChannel = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = effectChannel.receiveAsFlow()

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.QueryChange -> query.value = action.query
            is HomeAction.SelectFolder -> selectedFolder.value = action.folderId
            HomeAction.ToggleSort -> toggleSort()
            HomeAction.OpenSettings -> effectChannel.trySend(HomeEffect.OpenSettings)
            HomeAction.StartScan -> effectChannel.trySend(HomeEffect.StartScan(state.value.selectedFolderId))
            is HomeAction.OpenDocument ->
                effectChannel.trySend(HomeEffect.OpenDocument(action.document.id, action.document.type))

            is HomeAction.ShowOptions -> overlay.value = Overlay(sheet = HomeSheet.DocumentOptions(action.document))
            HomeAction.DismissSheet -> overlay.update { it.copy(sheet = null) }
            HomeAction.ShareDocument -> withOptionsDocument {
                overlay.value = Overlay()
                effectChannel.trySend(HomeEffect.ShareDocument(it.id))
            }
            HomeAction.ExportDocument -> withOptionsDocument {
                overlay.value = Overlay()
                effectChannel.trySend(HomeEffect.ExportDocument(it.id))
            }
            HomeAction.StartRename -> withOptionsDocument { overlay.value = Overlay(dialog = HomeDialog.Rename(it, it.title)) }
            is HomeAction.RenameTextChange -> updateDialog<HomeDialog.Rename> { it.copy(title = action.title) }
            HomeAction.StartMove -> withOptionsDocument { overlay.value = Overlay(sheet = HomeSheet.MoveToFolder(it)) }
            is HomeAction.MoveTo -> moveTo(action.folderId)
            HomeAction.StartDelete -> withOptionsDocument { overlay.value = Overlay(dialog = HomeDialog.ConfirmDelete(it)) }

            HomeAction.StartCreateFolder -> overlay.value = Overlay(dialog = HomeDialog.CreateFolder())
            is HomeAction.FolderNameChange -> updateDialog<HomeDialog.CreateFolder> { it.copy(name = action.name) }
            is HomeAction.FolderColorChange -> updateDialog<HomeDialog.CreateFolder> { it.copy(color = action.color) }

            HomeAction.ConfirmDialog -> confirmDialog()
            HomeAction.DismissDialog -> overlay.update { it.copy(dialog = null) }
        }
    }

    private fun toggleSort() {
        val next = if (state.value.sortOrder == SortOrder.DATE_DESC) SortOrder.NAME_ASC else SortOrder.DATE_DESC
        launchAction { setSortOrder(next) }
    }

    private fun moveTo(folderId: String?) {
        val sheet = overlay.value.sheet as? HomeSheet.MoveToFolder ?: return
        overlay.value = Overlay()
        if (sheet.document.folderId == folderId) return
        launchAction { moveDocument(sheet.document.id, folderId) }
    }

    private fun confirmDialog() {
        when (val dialog = overlay.value.dialog) {
            is HomeDialog.Rename -> {
                if (FileNameFormatter.sanitize(dialog.title).isEmpty()) return
                overlay.value = Overlay()
                launchAction { renameDocument(dialog.document.id, dialog.title) }
            }
            is HomeDialog.ConfirmDelete -> {
                overlay.value = Overlay()
                launchAction { deleteDocument(dialog.document.id) }
            }
            is HomeDialog.CreateFolder -> {
                if (FolderNameRules.normalize(dialog.name) == null) return
                overlay.value = Overlay()
                viewModelScope.launch {
                    when (val result = createFolder(dialog.name, dialog.color)) {
                        is Result.Success -> selectedFolder.value = result.data.id
                        is Result.Failure -> effectChannel.send(HomeEffect.ShowError)
                    }
                }
            }
            null -> Unit
        }
    }

    private inline fun withOptionsDocument(block: (Document) -> Unit) {
        val sheet = overlay.value.sheet as? HomeSheet.DocumentOptions ?: return
        block(sheet.document)
    }

    private inline fun <reified D : HomeDialog> updateDialog(crossinline transform: (D) -> HomeDialog) {
        overlay.update { current ->
            val dialog = current.dialog as? D ?: return@update current
            current.copy(dialog = transform(dialog))
        }
    }

    private fun launchAction(block: suspend () -> Result<*, AppError>) {
        viewModelScope.launch {
            if (block() is Result.Failure) effectChannel.send(HomeEffect.ShowError)
        }
    }

    private data class Overlay(val sheet: HomeSheet? = null, val dialog: HomeDialog? = null)

    private data class Filters(val query: String, val folderId: String?, val sortOrder: SortOrder)

    internal companion object {
        const val SEARCH_DEBOUNCE_MS = 250L
        private const val STOP_TIMEOUT_MS = 5_000L
    }
}
