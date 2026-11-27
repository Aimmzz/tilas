package com.aimcode.tilas.feature.settings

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aimcode.tilas.core.designsystem.Res as DesignRes
import com.aimcode.tilas.core.designsystem.theme.isDynamicColorAvailable
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_error_generic
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoute(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SettingsEffect.ShowSaveError -> snackbarHostState.showSnackbar(getString(Res.string.common_error_generic))
            }
        }
    }

    Box(modifier.fillMaxSize()) {
        SettingsScreen(
            state = state,
            onAction = viewModel::onAction,
            dynamicColorAvailable = isDynamicColorAvailable,
            contentPadding = contentPadding,
            loadLicenseText = { DesignRes.readBytes(OFL_PATH).decodeToString() },
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(contentPadding),
        )
    }
}

private const val OFL_PATH = "files/OFL.txt"
