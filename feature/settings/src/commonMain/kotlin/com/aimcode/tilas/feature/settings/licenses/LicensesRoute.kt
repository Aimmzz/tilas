package com.aimcode.tilas.feature.settings.licenses

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aimcode.tilas.core.designsystem.Res as DesignRes
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.licenses_no_browser
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LicensesRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LicensesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LicensesEffect.OpenUrl -> {
                    // Tanpa browser terpasang, openUri melempar exception.
                    val opened = runCatching { uriHandler.openUri(effect.url) }.isSuccess
                    if (!opened) snackbarHostState.showSnackbar(getString(Res.string.licenses_no_browser))
                }
            }
        }
    }

    Box(modifier.fillMaxSize()) {
        LicensesScreen(
            state = state,
            onAction = viewModel::onAction,
            onBack = onBack,
            loadFontLicense = { DesignRes.readBytes(OFL_PATH).decodeToString() },
        )
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }
}

private const val OFL_PATH = "files/OFL.txt"
