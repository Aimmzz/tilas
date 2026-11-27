package com.aimcode.tilas.feature.settings

import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.ThemeMode

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val systemLanguage: AppLanguage = AppLanguage.ENGLISH,
    /** Contoh judul dokumen baru saat ini, mis. "Scan 26 Nov 2026 16.33". */
    val fileNameExample: String = "",
    val defaultPaper: PaperSize = PaperSize.A4,
    val defaultQuality: Quality = Quality.MEDIUM,
    val appVersion: String = "",
    val dialog: SettingsDialog? = null,
)

enum class SettingsDialog { PAPER, QUALITY, LICENSES }

sealed interface SettingsAction {
    data class SelectTheme(val mode: ThemeMode) : SettingsAction
    data class SetDynamicColor(val enabled: Boolean) : SettingsAction
    data class SelectLanguage(val language: AppLanguage) : SettingsAction
    data class SelectPaper(val paper: PaperSize) : SettingsAction
    data class SelectQuality(val quality: Quality) : SettingsAction
    data class ShowDialog(val dialog: SettingsDialog) : SettingsAction
    data object DismissDialog : SettingsAction
}

sealed interface SettingsEffect {
    data object ShowSaveError : SettingsEffect
}
