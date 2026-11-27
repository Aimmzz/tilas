package com.aimcode.tilas.feature.scan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.scanner.rememberDocumentScanner
import com.aimcode.tilas.core.scanner.rememberImagePicker
import org.koin.compose.viewmodel.koinViewModel

/** Pegangan alur scan untuk layar lain: [open] membuka sheet pilih mode, [addPages] dan [rescanPage] langsung membuka scanner. */
@Stable
class ScanFlowState internal constructor(internal val viewModel: ScanViewModel) {
    /** @param folderId folder tujuan dokumen baru (`null` = tanpa folder). */
    fun open(folderId: String?) {
        viewModel.onAction(ScanAction.Open(folderId))
    }

    /** Scan halaman tambahan untuk dokumen [documentId] (tombol "+" di editor). */
    fun addPages(documentId: String) {
        viewModel.onAction(ScanAction.AddPages(documentId))
    }

    /** Scan sisi belakang kartu yang tadinya dilewati: satu halaman saja. */
    fun addCardBack(documentId: String) {
        viewModel.onAction(ScanAction.AddPages(documentId, maxPages = 1))
    }

    /** Scan ulang halaman [pageId] (tombol "Ulangi" di editor). */
    fun rescanPage(documentId: String, pageId: String) {
        viewModel.onAction(ScanAction.RescanPage(documentId, pageId))
    }
}

/** ViewModel scan dipegang pemilik ViewModel saat ini (Activity di `TilasNavHost`), jadi hidup lintas tab. */
@Composable
fun rememberScanFlowState(viewModel: ScanViewModel = koinViewModel()): ScanFlowState =
    remember(viewModel) { ScanFlowState(viewModel) }

/** Sheet, scanner, picker, dialog, dan progres. Letakkan sekali di atas navigasi. */
@Composable
fun ScanFlowHost(
    state: ScanFlowState,
    onDocumentCreated: (documentId: String, type: DocumentType) -> Unit,
) {
    val viewModel = state.viewModel
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val created by rememberUpdatedState(onDocumentCreated)
    val scanner = rememberDocumentScanner { viewModel.onAction(ScanAction.ScannerFinished(it)) }
    val picker = rememberImagePicker { viewModel.onAction(ScanAction.GalleryPicked(it)) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ScanEffect.LaunchScanner -> scanner.launch(effect.config)
                is ScanEffect.LaunchPicker -> picker.launch(effect.maxItems)
                is ScanEffect.DocumentCreated -> created(effect.documentId, effect.type)
            }
        }
    }

    ScanScreen(state = uiState, onAction = viewModel::onAction)
}
