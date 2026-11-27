package com.aimcode.tilas.feature.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.export_error
import com.aimcode.tilas.core.i18n.export_error_no_app
import com.aimcode.tilas.core.i18n.export_error_permission
import com.aimcode.tilas.core.i18n.export_error_storage_full
import com.aimcode.tilas.core.i18n.export_open
import com.aimcode.tilas.core.i18n.export_saved_downloads
import com.aimcode.tilas.core.i18n.export_saved_pictures
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.SaveLocation
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

/** Pegangan alur export untuk layar lain. */
@Stable
class ExportFlowState internal constructor(internal val viewModel: ExportViewModel) {
    /** Buka sheet "Simpan & bagikan" untuk [documentId]. [cardLayout]: tata letak terpilih di layar hasil kartu. */
    fun open(documentId: String, cardLayout: CardLayout? = null) {
        viewModel.onAction(ExportAction.Open(documentId, cardLayout))
    }

    /** Bagikan langsung dengan pengaturan awal (tanpa watermark), tanpa sheet. */
    fun share(documentId: String) {
        viewModel.onAction(ExportAction.QuickShare(documentId))
    }
}

/** ViewModel dipegang pemilik ViewModel saat ini (Activity di `TilasNavHost`), jadi hidup lintas layar. */
@Composable
fun rememberExportFlowState(viewModel: ExportViewModel = koinViewModel()): ExportFlowState =
    remember(viewModel) { ExportFlowState(viewModel) }

/** Sheet, dialog, izin, dan snackbar hasil. Letakkan sekali di atas navigasi. */
@Composable
fun ExportFlowHost(state: ExportFlowState, modifier: Modifier = Modifier) {
    val viewModel = state.viewModel
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val requestPermission = rememberStoragePermissionLauncher { granted ->
        viewModel.onAction(ExportAction.StoragePermissionResult(granted))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ExportEffect.RequestStoragePermission -> requestPermission()
                is ExportEffect.Saved -> {
                    val result = snackbarHostState.showSnackbar(
                        message = getString(effect.location.message()),
                        actionLabel = getString(Res.string.export_open),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) viewModel.onAction(ExportAction.OpenSaved)
                }
                is ExportEffect.Failed -> snackbarHostState.showSnackbar(getString(effect.error.message()))
            }
        }
    }

    ExportScreen(state = uiState, onAction = viewModel::onAction)
    Box(modifier.fillMaxSize()) {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = SNACKBAR_OFFSET),
        )
    }
}

private fun SaveLocation.message() = when (this) {
    SaveLocation.DOWNLOADS -> Res.string.export_saved_downloads
    SaveLocation.PICTURES -> Res.string.export_saved_pictures
}

private fun AppError.message() = when (this) {
    AppError.StorageFull -> Res.string.export_error_storage_full
    AppError.PermissionRequired -> Res.string.export_error_permission
    AppError.NoAppToOpen -> Res.string.export_error_no_app
    else -> Res.string.export_error
}

/** Di atas bottom bar dan strip halaman editor. */
private val SNACKBAR_OFFSET = 96.dp
