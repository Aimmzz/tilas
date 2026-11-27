package com.aimcode.tilas.feature.documents.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.usecase.folder.CreateFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.DeleteFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.FolderNameRules
import com.aimcode.tilas.core.domain.usecase.folder.ObserveFoldersUseCase
import com.aimcode.tilas.core.domain.usecase.folder.RenameFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.SetFolderColorUseCase
import com.aimcode.tilas.core.model.Folder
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

class FoldersViewModel(
    observeFolders: ObserveFoldersUseCase,
    private val createFolder: CreateFolderUseCase,
    private val renameFolder: RenameFolderUseCase,
    private val setFolderColor: SetFolderColorUseCase,
    private val deleteFolder: DeleteFolderUseCase,
) : ViewModel() {

    private val overlay = MutableStateFlow(Overlay())

    val state: StateFlow<FoldersUiState> =
        combine(observeFolders(), overlay) { folders, overlay ->
            FoldersUiState(
                isLoading = false,
                folders = folders,
                optionsFor = overlay.optionsFor,
                dialog = overlay.dialog,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), FoldersUiState())

    private val effectChannel = Channel<FoldersEffect>(Channel.BUFFERED)
    val effects: Flow<FoldersEffect> = effectChannel.receiveAsFlow()

    fun onAction(action: FoldersAction) {
        when (action) {
            is FoldersAction.OpenFolder -> effectChannel.trySend(FoldersEffect.OpenFolder(action.folder.id))
            is FoldersAction.ShowOptions -> overlay.value = Overlay(optionsFor = action.folder)
            FoldersAction.DismissOptions -> overlay.update { it.copy(optionsFor = null) }

            FoldersAction.StartCreate -> overlay.value = Overlay(dialog = FoldersDialog.Create())
            FoldersAction.StartRename -> withOptions { overlay.value = Overlay(dialog = FoldersDialog.Rename(it, it.name)) }
            FoldersAction.StartChangeColor -> withOptions { overlay.value = Overlay(dialog = FoldersDialog.ChangeColor(it, it.color)) }
            FoldersAction.StartDelete -> withOptions { overlay.value = Overlay(dialog = FoldersDialog.ConfirmDelete(it)) }
            is FoldersAction.NameChange -> updateDialog { dialog ->
                when (dialog) {
                    is FoldersDialog.Create -> dialog.copy(name = action.name)
                    is FoldersDialog.Rename -> dialog.copy(name = action.name)
                    else -> dialog
                }
            }
            is FoldersAction.ColorChange -> updateDialog { dialog ->
                when (dialog) {
                    is FoldersDialog.Create -> dialog.copy(color = action.color)
                    is FoldersDialog.ChangeColor -> dialog.copy(color = action.color)
                    else -> dialog
                }
            }

            FoldersAction.ConfirmDialog -> confirmDialog()
            FoldersAction.DismissDialog -> overlay.update { it.copy(dialog = null) }
        }
    }

    private fun confirmDialog() {
        val dialog = overlay.value.dialog ?: return
        if (dialog is FoldersDialog.Create && FolderNameRules.normalize(dialog.name) == null) return
        if (dialog is FoldersDialog.Rename && FolderNameRules.normalize(dialog.name) == null) return
        overlay.value = Overlay()
        launchAction {
            when (dialog) {
                is FoldersDialog.Create -> createFolder(dialog.name, dialog.color)
                is FoldersDialog.Rename -> renameFolder(dialog.folder.id, dialog.name)
                is FoldersDialog.ChangeColor -> setFolderColor(dialog.folder.id, dialog.color)
                is FoldersDialog.ConfirmDelete -> deleteFolder(dialog.folder.id)
            }
        }
    }

    private inline fun withOptions(block: (Folder) -> Unit) {
        overlay.value.optionsFor?.let(block)
    }

    private inline fun updateDialog(crossinline transform: (FoldersDialog) -> FoldersDialog) {
        overlay.update { current -> current.dialog?.let { current.copy(dialog = transform(it)) } ?: current }
    }

    private fun launchAction(block: suspend () -> Result<*, AppError>) {
        viewModelScope.launch {
            if (block() is Result.Failure) effectChannel.send(FoldersEffect.ShowError)
        }
    }

    private data class Overlay(val optionsFor: Folder? = null, val dialog: FoldersDialog? = null)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
