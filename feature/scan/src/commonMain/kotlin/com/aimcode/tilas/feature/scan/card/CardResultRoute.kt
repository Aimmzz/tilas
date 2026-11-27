package com.aimcode.tilas.feature.scan.card

import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_error_generic
import com.aimcode.tilas.core.model.CardLayout
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * @param onRescanPage scan ulang satu sisi (alur scan di `shared`).
 * @param onAddBack scan sisi belakang yang tadinya dilewati (maks. 1 halaman).
 * @param onExport buka sheet "Simpan & bagikan" dengan tata letak kartu terpilih.
 */
@Composable
fun CardResultRoute(
    documentId: String,
    onBack: () -> Unit,
    onRescanPage: (documentId: String, pageId: String) -> Unit,
    onAddBack: (documentId: String) -> Unit,
    onExport: (documentId: String, layout: CardLayout) -> Unit,
    viewModel: CardResultViewModel = koinViewModel(key = "card_$documentId") { parametersOf(documentId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val back by rememberUpdatedState(onBack)
    val rescan by rememberUpdatedState(onRescanPage)
    val addBack by rememberUpdatedState(onAddBack)
    val export by rememberUpdatedState(onExport)
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CardResultEffect.NavigateBack -> back()
                is CardResultEffect.RequestRescan -> rescan(effect.documentId, effect.pageId)
                is CardResultEffect.RequestAddBack -> addBack(effect.documentId)
                is CardResultEffect.RequestExport -> export(effect.documentId, effect.layout)
                CardResultEffect.ShowError -> snackbarHostState.showSnackbar(getString(Res.string.common_error_generic))
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        CardResultScreen(state = state, onAction = viewModel::onAction)
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(bottom = SNACKBAR_OFFSET))
    }
}

/** Di atas tombol bawah. */
private val SNACKBAR_OFFSET = 96.dp
