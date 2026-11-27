package com.aimcode.tilas.feature.settings.licenses

import com.aimcode.tilas.core.model.OpenSourceLibrary

data class LicensesUiState(
    val isLoading: Boolean = true,
    val libraries: List<OpenSourceLibrary> = emptyList(),
    /** Dialog teks lisensi font (OFL) sedang terbuka. */
    val showFontLicense: Boolean = false,
)

sealed interface LicensesAction {
    data object ShowFontLicense : LicensesAction
    data object DismissFontLicense : LicensesAction
    data class OpenLibrary(val library: OpenSourceLibrary) : LicensesAction
}

sealed interface LicensesEffect {
    /** Buka teks lisensi di browser. App sendiri tidak punya izin jaringan. */
    data class OpenUrl(val url: String) : LicensesEffect
}
