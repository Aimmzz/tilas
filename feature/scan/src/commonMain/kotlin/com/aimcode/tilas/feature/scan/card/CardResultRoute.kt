package com.aimcode.tilas.feature.scan.card

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CardResultRoute(
    documentId: String,
    onBack: () -> Unit,
    viewModel: CardResultViewModel = koinViewModel(key = "card_$documentId") { parametersOf(documentId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val back by rememberUpdatedState(onBack)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CardResultEffect.NavigateBack -> back()
            }
        }
    }
    CardResultScreen(state = state, onAction = viewModel::onAction)
}
