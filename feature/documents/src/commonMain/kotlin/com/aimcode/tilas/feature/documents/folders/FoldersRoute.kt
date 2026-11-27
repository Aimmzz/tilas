package com.aimcode.tilas.feature.documents.folders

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
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FoldersRoute(
    contentPadding: PaddingValues,
    onOpenFolder: (folderId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FoldersViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val openFolder by rememberUpdatedState(onOpenFolder)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is FoldersEffect.OpenFolder -> openFolder(effect.folderId)
                FoldersEffect.ShowError -> snackbarHostState.showSnackbar(getString(Res.string.common_error_generic))
            }
        }
    }

    Box(modifier.fillMaxSize()) {
        FoldersScreen(state = state, onAction = viewModel::onAction, contentPadding = contentPadding)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(contentPadding),
        )
    }
}
