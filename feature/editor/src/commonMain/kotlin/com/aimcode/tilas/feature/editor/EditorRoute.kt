package com.aimcode.tilas.feature.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.editor_error
import org.jetbrains.compose.resources.getString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * @param onAddPages buka scanner untuk menambah halaman ke dokumen (dihubungkan ke alur scan di `shared`).
 * @param onRescanPage buka scanner untuk mengganti satu halaman.
 * @param onExport buka sheet "Simpan & bagikan" (dihubungkan ke alur export di `shared`).
 */
@Composable
fun EditorRoute(
    documentId: String,
    startPage: Int,
    onBack: () -> Unit,
    onAddPages: (documentId: String) -> Unit,
    onRescanPage: (documentId: String, pageId: String) -> Unit,
    onExport: (documentId: String) -> Unit,
    viewModel: EditorViewModel = koinViewModel(key = "editor_$documentId") { parametersOf(documentId, startPage) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val back by rememberUpdatedState(onBack)
    val addPages by rememberUpdatedState(onAddPages)
    val rescan by rememberUpdatedState(onRescanPage)
    val export by rememberUpdatedState(onExport)
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                EditorEffect.NavigateBack -> back()
                is EditorEffect.RequestAddPages -> addPages(effect.documentId)
                is EditorEffect.RequestRescan -> rescan(effect.documentId, effect.pageId)
                is EditorEffect.RequestExport -> export(effect.documentId)
                EditorEffect.ShowError -> snackbarHostState.showSnackbar(getString(Res.string.editor_error))
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        EditorScreen(state = state, onAction = viewModel::onAction)
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(bottom = SNACKBAR_OFFSET))
    }
}

/** Snackbar di atas strip halaman. */
private val SNACKBAR_OFFSET = 120.dp
