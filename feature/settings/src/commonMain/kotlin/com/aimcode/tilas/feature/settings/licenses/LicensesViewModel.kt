package com.aimcode.tilas.feature.settings.licenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.usecase.about.GetOpenSourceLibrariesUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LicensesViewModel(getLibraries: GetOpenSourceLibrariesUseCase) : ViewModel() {

    private val _state = MutableStateFlow(LicensesUiState())
    val state: StateFlow<LicensesUiState> = _state.asStateFlow()

    private val effectChannel = Channel<LicensesEffect>(Channel.BUFFERED)
    val effects: Flow<LicensesEffect> = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            // Gagal membaca daftar = tampilkan kosong; lisensi font tetap ada.
            val libraries = (getLibraries() as? Result.Success)?.data.orEmpty()
            _state.update { it.copy(isLoading = false, libraries = libraries) }
        }
    }

    fun onAction(action: LicensesAction) {
        when (action) {
            LicensesAction.ShowFontLicense -> _state.update { it.copy(showFontLicense = true) }
            LicensesAction.DismissFontLicense -> _state.update { it.copy(showFontLicense = false) }
            is LicensesAction.OpenLibrary -> {
                val url = action.library.licenses.firstNotNullOfOrNull { it.url } ?: return
                effectChannel.trySend(LicensesEffect.OpenUrl(url))
            }
        }
    }
}
