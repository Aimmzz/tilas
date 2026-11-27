package com.aimcode.tilas.feature.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.usecase.document.MoveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.EstimateExportSizeUseCase
import com.aimcode.tilas.core.domain.usecase.export.ExportDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.OpenSavedExportUseCase
import com.aimcode.tilas.core.domain.usecase.export.SaveExportUseCase
import com.aimcode.tilas.core.domain.usecase.export.ShareDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.ShareExportUseCase
import com.aimcode.tilas.core.domain.usecase.export.defaultExportRequest
import com.aimcode.tilas.core.domain.usecase.folder.ObserveFoldersUseCase
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.ExportRequest
import com.aimcode.tilas.core.model.ExportedFiles
import com.aimcode.tilas.core.model.SavedExport
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkOptions
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExportViewModel(
    private val observeDocument: ObserveDocumentUseCase,
    observeFolders: ObserveFoldersUseCase,
    private val observeSettings: ObserveSettingsUseCase,
    private val estimateSize: EstimateExportSizeUseCase,
    private val exportDocument: ExportDocumentUseCase,
    private val saveExport: SaveExportUseCase,
    private val shareExport: ShareExportUseCase,
    private val openSavedExport: OpenSavedExportUseCase,
    private val shareDocument: ShareDocumentUseCase,
    private val moveDocument: MoveDocumentUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ExportUiState())
    val state: StateFlow<ExportUiState> = _state.asStateFlow()

    private val _effects = Channel<ExportEffect>(Channel.BUFFERED)
    val effects: Flow<ExportEffect> = _effects.receiveAsFlow()

    private var openJob: Job? = null
    private var estimateJob: Job? = null

    /** Folder dokumen saat sheet dibuka; dokumen dipindah hanya kalau pilihan berubah. */
    private var originalFolderId: String? = null

    /** Hasil export yang menunggu izin simpan (Android 8–9). */
    private var pendingSave: ExportedFiles? = null
    private var lastSaved: SavedExport? = null

    init {
        viewModelScope.launch {
            observeFolders().collect { folders -> _state.update { it.copy(folders = folders) } }
        }
    }

    fun onAction(action: ExportAction) {
        when (action) {
            is ExportAction.Open -> open(action.documentId, action.cardLayout)
            is ExportAction.QuickShare -> quickShare(action.documentId)
            ExportAction.Dismiss -> close()
            is ExportAction.FileNameChange -> _state.update { it.copy(fileName = FileNameFormatter.filterInput(action.text)) }
            is ExportAction.SelectFormat -> if (action.format != _state.value.format) {
                _state.update { it.copy(format = action.format) }
                estimate()
            }
            is ExportAction.SelectPaper -> _state.update { it.copy(paper = action.paper) }
            is ExportAction.SelectCardLayout -> if (_state.value.cardLayout != null && action.layout != _state.value.cardLayout) {
                _state.update { it.copy(cardLayout = action.layout) }
                estimate()
            }
            is ExportAction.SelectQuality -> _state.update { it.copy(quality = action.quality) }
            is ExportAction.SetWatermarkEnabled -> _state.update { it.copy(watermarkEnabled = action.enabled) }
            is ExportAction.WatermarkTextChange -> _state.update { it.copy(watermarkText = action.text.take(MAX_WATERMARK_LENGTH)) }
            is ExportAction.WatermarkOpacityChange -> _state.update {
                it.copy(watermarkOpacity = action.opacity.coerceIn(UserSettings.MIN_WATERMARK_OPACITY, UserSettings.MAX_WATERMARK_OPACITY))
            }
            is ExportAction.SelectWatermarkStyle -> _state.update { it.copy(watermarkStyle = action.style) }
            ExportAction.OpenFolderPicker -> _state.update { it.copy(folderPickerVisible = true) }
            is ExportAction.SelectFolder -> _state.update { it.copy(folderId = action.folderId, folderPickerVisible = false) }
            ExportAction.DismissFolderPicker -> _state.update { it.copy(folderPickerVisible = false) }
            ExportAction.Save -> submit(share = false)
            ExportAction.Share -> submit(share = true)
            is ExportAction.StoragePermissionResult -> onPermissionResult(action.granted)
            ExportAction.OpenSaved -> openSaved()
        }
    }

    /** Setiap pembukaan mulai dari awal: watermark MATI, nilai lain dari dokumen dan setelan. */
    private fun open(documentId: String, cardLayout: CardLayout?) {
        if (_state.value.working) return
        openJob?.cancel()
        openJob = viewModelScope.launch {
            val document = observeDocument(documentId).first() ?: return@launch send(ExportEffect.Failed(AppError.FileMissing))
            val settings = observeSettings().first()
            val defaults = defaultExportRequest(document, settings)
            originalFolderId = document.folderId
            pendingSave = null
            _state.update {
                ExportUiState(
                    visible = true,
                    documentId = document.id,
                    documentType = document.type,
                    fileName = defaults.fileName,
                    format = defaults.format,
                    paper = defaults.paperSize,
                    // Kartu selalu punya tata letak; dokumen lain tidak, apa pun yang dikirim pemanggil.
                    cardLayout = defaults.cardLayout?.let { cardLayout ?: it },
                    quality = defaults.quality,
                    watermarkEnabled = false,
                    watermarkText = settings.lastWatermarkText,
                    watermarkOpacity = settings.lastWatermarkOpacity,
                    watermarkStyle = settings.lastWatermarkStyle,
                    folderId = document.folderId,
                    folders = it.folders,
                )
            }
            estimate()
        }
    }

    private fun close() {
        if (_state.value.working) return
        openJob?.cancel()
        estimateJob?.cancel()
        _state.update { it.copy(visible = false, folderPickerVisible = false) }
    }

    private fun estimate() {
        val documentId = _state.value.documentId ?: return
        val format = _state.value.format
        val layout = _state.value.cardLayout
        estimateJob?.cancel()
        estimateJob = viewModelScope.launch {
            _state.update { it.copy(estimates = emptyMap(), estimating = true) }
            val estimates = (estimateSize(documentId, format, layout) as? Result.Success)?.data.orEmpty()
            _state.update {
                if (it.format == format && it.cardLayout == layout) it.copy(estimates = estimates, estimating = false) else it
            }
        }
    }

    private fun submit(share: Boolean) {
        val current = _state.value
        if (!current.canSubmit) return
        val request = current.toRequest() ?: return
        _state.update { it.copy(working = true) }
        viewModelScope.launch {
            val files = when (val result = exportDocument(request)) {
                is Result.Success -> result.data
                is Result.Failure -> return@launch fail(result.error)
            }
            // Pindah folder hanya kalau berubah; gagal pindah tidak menggagalkan export.
            if (current.folderId != originalFolderId) {
                moveDocument(request.documentId, current.folderId)
                originalFolderId = current.folderId
            }
            if (share) {
                when (val result = shareExport(files)) {
                    is Result.Success -> _state.update { it.copy(working = false, visible = false) }
                    is Result.Failure -> fail(result.error)
                }
            } else {
                save(files)
            }
        }
    }

    private suspend fun save(files: ExportedFiles) {
        when (val result = saveExport(files)) {
            is Result.Success -> {
                lastSaved = result.data
                _state.update { it.copy(working = false, visible = false) }
                send(ExportEffect.Saved(result.data.location))
            }
            is Result.Failure -> if (result.error == AppError.PermissionRequired) {
                pendingSave = files
                _state.update { it.copy(working = false) }
                send(ExportEffect.RequestStoragePermission)
            } else {
                fail(result.error)
            }
        }
    }

    private fun onPermissionResult(granted: Boolean) {
        val files = pendingSave ?: return
        pendingSave = null
        if (!granted) {
            viewModelScope.launch { send(ExportEffect.Failed(AppError.PermissionRequired)) }
            return
        }
        _state.update { it.copy(working = true) }
        viewModelScope.launch { save(files) }
    }

    private fun quickShare(documentId: String) {
        if (_state.value.working) return
        _state.update { it.copy(working = true) }
        viewModelScope.launch {
            when (val result = shareDocument(documentId)) {
                is Result.Success -> _state.update { it.copy(working = false) }
                is Result.Failure -> fail(result.error)
            }
        }
    }

    private fun openSaved() {
        val saved = lastSaved ?: return
        viewModelScope.launch {
            val result = openSavedExport(saved)
            if (result is Result.Failure) send(ExportEffect.Failed(result.error))
        }
    }

    private suspend fun fail(error: AppError) {
        _state.update { it.copy(working = false) }
        send(ExportEffect.Failed(error))
    }

    private suspend fun send(effect: ExportEffect) {
        _effects.send(effect)
    }

    private fun ExportUiState.toRequest(): ExportRequest? = documentId?.let { id ->
        ExportRequest(
            documentId = id,
            fileName = fileName,
            format = format,
            paperSize = paper,
            quality = quality,
            watermark = if (watermarkEnabled) WatermarkOptions(watermarkText.trim(), watermarkOpacity, watermarkStyle) else null,
            cardLayout = cardLayout,
        )
    }

    internal companion object {
        const val MAX_WATERMARK_LENGTH = 60
    }
}
