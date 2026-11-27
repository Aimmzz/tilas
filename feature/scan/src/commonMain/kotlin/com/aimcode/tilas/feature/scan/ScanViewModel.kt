package com.aimcode.tilas.feature.scan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.usecase.page.AddPagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.ReplacePageUseCase
import com.aimcode.tilas.core.domain.usecase.scan.CreateDocumentFromScanUseCase
import com.aimcode.tilas.core.domain.usecase.scan.ScanImport
import com.aimcode.tilas.core.i18n.LocaleController
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.scanner.ScanConfig
import com.aimcode.tilas.core.scanner.ScanResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Alur scan: pilih mode → scanner sistem (atau Photo Picker) → salin ke storage → buka hasil.
 * Mode, jenis kartu, dan folder tujuan disimpan di [SavedStateHandle]: scanner berjalan di proses lain,
 * jadi app bisa saja dimatikan sistem sebelum hasilnya kembali.
 */
class ScanViewModel(
    private val savedState: SavedStateHandle,
    private val createDocument: CreateDocumentFromScanUseCase,
    private val addPages: AddPagesUseCase,
    private val replacePage: ReplacePageUseCase,
    private val localeController: LocaleController,
) : ViewModel() {

    private val _state = MutableStateFlow(
        ScanUiState(
            sheetVisible = savedState[KEY_SHEET] ?: false,
            mode = savedState.get<String>(KEY_MODE)?.let { name -> DocumentType.entries.firstOrNull { it.name == name } }
                ?: DocumentType.DOCUMENT,
            cardType = savedState.get<String>(KEY_CARD)?.let { name -> CardType.entries.firstOrNull { it.name == name } }
                ?: CardType.KTP,
        ),
    )
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    private val _effects = Channel<ScanEffect>(Channel.BUFFERED)
    val effects: Flow<ScanEffect> = _effects.receiveAsFlow()

    private var folderId: String?
        get() = savedState[KEY_FOLDER]
        set(value) {
            savedState[KEY_FOLDER] = value
        }

    /** Dokumen tujuan (tambah halaman / scan ulang); `null` = dokumen baru. */
    private var targetDocumentId: String?
        get() = savedState[KEY_TARGET_DOCUMENT]
        set(value) {
            savedState[KEY_TARGET_DOCUMENT] = value
        }

    /** Halaman yang di-scan ulang; `null` kalau bukan scan ulang. */
    private var targetMaxPages: Int
        get() = savedState[KEY_TARGET_MAX_PAGES] ?: 0
        set(value) {
            savedState[KEY_TARGET_MAX_PAGES] = value
        }

    private var targetPageId: String?
        get() = savedState[KEY_TARGET_PAGE]
        set(value) {
            savedState[KEY_TARGET_PAGE] = value
        }

    fun onAction(action: ScanAction) {
        when (action) {
            is ScanAction.Open -> {
                folderId = action.folderId
                setTarget(documentId = null, pageId = null)
                update { it.copy(sheetVisible = true, dialog = null) }
            }
            is ScanAction.AddPages -> {
                setTarget(action.documentId, pageId = null, maxPages = action.maxPages.coerceAtLeast(0))
                update { it.copy(dialog = null) }
                send(ScanEffect.LaunchScanner(ScanConfig(pageLimit = pageLimit(), allowGalleryImport = true)))
            }
            is ScanAction.RescanPage -> {
                setTarget(action.documentId, action.pageId)
                update { it.copy(dialog = null) }
                send(ScanEffect.LaunchScanner(ScanConfig(pageLimit = pageLimit(), allowGalleryImport = true)))
            }
            ScanAction.DismissSheet -> update { it.copy(sheetVisible = false) }
            is ScanAction.SelectMode -> update { it.copy(mode = action.mode) }
            is ScanAction.SelectCardType -> update { it.copy(cardType = action.cardType) }
            ScanAction.StartScan -> {
                update { it.copy(sheetVisible = false) }
                send(ScanEffect.LaunchScanner(ScanConfig(pageLimit = pageLimit(), allowGalleryImport = true)))
            }
            is ScanAction.ScannerFinished -> onScannerResult(action.result)
            ScanAction.PickFromGallery -> {
                update { it.copy(dialog = null) }
                send(ScanEffect.LaunchPicker(maxItems = pageLimit().takeIf { it > 0 } ?: MAX_GALLERY_PICK))
            }
            is ScanAction.GalleryPicked -> if (action.uris.isNotEmpty()) import(action.uris.take(pageLimit().takeIf { it > 0 } ?: action.uris.size))
            ScanAction.DismissDialog -> update { it.copy(dialog = null) }
        }
    }

    private fun onScannerResult(result: ScanResult) {
        when (result) {
            is ScanResult.Success -> import(result.pages.map { it.uri })
            ScanResult.Cancelled -> Unit
            is ScanResult.Failed -> update {
                it.copy(dialog = if (result.error == AppError.ScannerUnavailable) ScanDialog.ScannerUnavailable else ScanDialog.ImportFailed)
            }
        }
    }

    private fun setTarget(documentId: String?, pageId: String?, maxPages: Int = 0) {
        targetDocumentId = documentId
        targetPageId = pageId
        targetMaxPages = maxPages
    }

    private fun import(uris: List<String>) {
        if (_state.value.isImporting || uris.isEmpty()) return
        update { it.copy(isImporting = true) }
        viewModelScope.launch {
            val documentId = targetDocumentId
            val pageId = targetPageId
            val result: Result<Unit, AppError> = when {
                documentId != null && pageId != null -> replacePage(documentId, pageId, uris.first()).toUnit()
                documentId != null -> addPages(documentId, uris).toUnit()
                else -> createNewDocument(uris)
            }
            when (result) {
                is Result.Success -> update { it.copy(isImporting = false) }
                is Result.Failure -> update {
                    it.copy(
                        isImporting = false,
                        dialog = when (result.error) {
                            AppError.ScanCancelled -> null
                            AppError.StorageFull -> ScanDialog.StorageFull
                            else -> ScanDialog.ImportFailed
                        },
                    )
                }
            }
        }
    }

    private suspend fun createNewDocument(uris: List<String>): Result<Unit, AppError> {
        val current = _state.value
        val request = ScanImport(
            type = current.mode,
            cardType = current.cardType.takeIf { current.mode == DocumentType.CARD },
            folderId = folderId,
            sourceUris = uris,
            language = resolvedLanguage(),
        )
        return when (val result = createDocument(request)) {
            is Result.Success -> {
                send(ScanEffect.DocumentCreated(result.data.id, result.data.type))
                Result.Success(Unit)
            }
            is Result.Failure -> result
        }
    }

    /**
     * Scan ulang: 1 halaman. Tambah halaman: tanpa batas (config mode dokumen, SPEC §7.4), kecuali pemanggil
     * memberi batas (sisi belakang kartu: 1).
     * Dokumen baru: kartu 2 halaman (depan + belakang), mode lain tanpa batas.
     */
    private fun pageLimit(): Int = when {
        targetPageId != null -> 1
        targetDocumentId != null -> targetMaxPages
        _state.value.mode == DocumentType.CARD -> CARD_PAGE_LIMIT
        else -> 0
    }

    private fun <T> Result<T, AppError>.toUnit(): Result<Unit, AppError> = when (this) {
        is Result.Success -> Result.Success(Unit)
        is Result.Failure -> this
    }

    private fun resolvedLanguage(): AppLanguage =
        localeController.current().takeIf { it != AppLanguage.SYSTEM } ?: localeController.systemLanguage()

    private inline fun update(transform: (ScanUiState) -> ScanUiState) {
        _state.update(transform)
        val value = _state.value
        savedState[KEY_SHEET] = value.sheetVisible
        savedState[KEY_MODE] = value.mode.name
        savedState[KEY_CARD] = value.cardType.name
    }

    private fun send(effect: ScanEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    internal companion object {
        const val CARD_PAGE_LIMIT = 2
        const val MAX_GALLERY_PICK = 50
        private const val KEY_SHEET = "scan_sheet"
        private const val KEY_MODE = "scan_mode"
        private const val KEY_CARD = "scan_card"
        private const val KEY_FOLDER = "scan_folder"
        private const val KEY_TARGET_DOCUMENT = "scan_target_document"
        private const val KEY_TARGET_PAGE = "scan_target_page"
        private const val KEY_TARGET_MAX_PAGES = "scan_target_max_pages"
    }
}
