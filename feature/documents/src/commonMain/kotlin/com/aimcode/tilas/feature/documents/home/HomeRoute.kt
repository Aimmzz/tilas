package com.aimcode.tilas.feature.documents.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_error_generic
import com.aimcode.tilas.core.model.DocumentType
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

/**
 * @param onShareDocument bagikan cepat (alur export di `shared`).
 * @param onExportDocument buka sheet "Simpan & bagikan".
 * @param folderRequest folder yang diminta dibuka dari tab Folder (`null` = tidak ada permintaan).
 *   Setelah diterapkan, [onFolderRequestHandled] dipanggil.
 */
@Composable
fun HomeRoute(
    contentPadding: PaddingValues,
    onOpenSettings: () -> Unit,
    onScan: (folderId: String?) -> Unit,
    onOpenDocument: (documentId: String, type: DocumentType) -> Unit,
    onShareDocument: (documentId: String) -> Unit,
    onExportDocument: (documentId: String) -> Unit,
    folderRequest: String?,
    onFolderRequestHandled: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val openSettings by rememberUpdatedState(onOpenSettings)
    val scan by rememberUpdatedState(onScan)
    val openDocument by rememberUpdatedState(onOpenDocument)
    val shareDocument by rememberUpdatedState(onShareDocument)
    val exportDocument by rememberUpdatedState(onExportDocument)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.ShowError -> snackbarHostState.showSnackbar(getString(Res.string.common_error_generic))
                HomeEffect.OpenSettings -> openSettings()
                is HomeEffect.StartScan -> scan(effect.folderId)
                is HomeEffect.OpenDocument -> openDocument(effect.documentId, effect.type)
                is HomeEffect.ShareDocument -> shareDocument(effect.documentId)
                is HomeEffect.ExportDocument -> exportDocument(effect.documentId)
            }
        }
    }

    LaunchedEffect(folderRequest) {
        if (folderRequest != null) {
            viewModel.onAction(HomeAction.SelectFolder(folderRequest))
            onFolderRequestHandled()
        }
    }

    Box(modifier.fillMaxSize()) {
        HomeScreen(state = state, onAction = viewModel::onAction, contentPadding = contentPadding)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(contentPadding),
        )
    }
}
