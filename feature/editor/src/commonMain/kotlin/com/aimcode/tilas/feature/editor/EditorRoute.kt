package com.aimcode.tilas.feature.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun EditorRoute(
    documentId: String,
    startPage: Int,
    onBack: () -> Unit,
    viewModel: EditorViewModel = koinViewModel(key = "editor_$documentId") { parametersOf(documentId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val back by rememberUpdatedState(onBack)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                EditorEffect.NavigateBack -> back()
            }
        }
    }
    EditorScreen(state = state, onAction = viewModel::onAction, startPage = startPage)
}
