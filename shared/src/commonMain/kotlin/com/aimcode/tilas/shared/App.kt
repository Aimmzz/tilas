package com.aimcode.tilas.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.shared.navigation.TilasNavHost
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.viewmodel.koinViewModel

/** Root composable Tilas. Dipanggil dari `MainActivity` (Android) dan `MainViewController` (iOS). */
@Composable
fun App() {
    val viewModel: AppViewModel = koinViewModel()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // Tunggu setelan pertama terbaca supaya tidak berkedip dari tema default ke tema tersimpan.
    val current = settings ?: return
    TilasTheme(themeMode = current.themeMode, dynamicColor = current.dynamicColor) {
        TilasNavHost()
    }
}

internal class AppViewModel(observeSettings: ObserveSettingsUseCase) : ViewModel() {
    val settings: StateFlow<UserSettings?> = observeSettings()
        .map<UserSettings, UserSettings?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
