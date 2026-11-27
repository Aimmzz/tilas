package com.aimcode.tilas.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.AppInfo
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetAppLanguageUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultPaperUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultQualityUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDynamicColorUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetThemeModeUseCase
import com.aimcode.tilas.core.i18n.LocaleController
import com.aimcode.tilas.core.model.AppLanguage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlin.time.Clock

class SettingsViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setDynamicColor: SetDynamicColorUseCase,
    private val setAppLanguage: SetAppLanguageUseCase,
    private val setDefaultPaper: SetDefaultPaperUseCase,
    private val setDefaultQuality: SetDefaultQualityUseCase,
    private val localeController: LocaleController,
    appInfo: AppInfo,
    private val clock: Clock,
) : ViewModel() {

    private val dialog = MutableStateFlow<SettingsDialog?>(null)

    // Sumber kebenaran bahasa = LocaleController (AppCompat), karena di Android 13+
    // pengguna juga bisa menggantinya dari Setelan sistem.
    private val language = MutableStateFlow(localeController.current())

    private val initial = SettingsUiState(
        language = language.value,
        systemLanguage = localeController.systemLanguage(),
        appVersion = appInfo.versionName,
    )

    val state: StateFlow<SettingsUiState> =
        combine(observeSettings(), dialog, language) { settings, dialog, language ->
            initial.copy(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                language = language,
                fileNameExample = fileNameExample(language),
                defaultPaper = settings.defaultPaper,
                defaultQuality = settings.defaultQuality,
                dialog = dialog,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), initial)

    private val effectChannel = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = effectChannel.receiveAsFlow()

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.SelectTheme -> save { setThemeMode(action.mode) }
            is SettingsAction.SetDynamicColor -> save { setDynamicColor(action.enabled) }
            is SettingsAction.SelectLanguage -> selectLanguage(action)
            is SettingsAction.SelectPaper -> {
                dialog.value = null
                save { setDefaultPaper(action.paper) }
            }
            is SettingsAction.SelectQuality -> {
                dialog.value = null
                save { setDefaultQuality(action.quality) }
            }
            is SettingsAction.ShowDialog -> dialog.value = action.dialog
            SettingsAction.DismissDialog -> dialog.value = null
        }
    }

    private fun selectLanguage(action: SettingsAction.SelectLanguage) {
        if (action.language == language.value) return
        language.value = action.language
        viewModelScope.launch {
            val result = setAppLanguage(action.language)
            if (result is Result.Failure) effectChannel.send(SettingsEffect.ShowSaveError)
            // Dipanggil di main thread; Activity di-recreate oleh AppCompat.
            localeController.apply(action.language)
        }
    }

    private fun fileNameExample(language: AppLanguage): String {
        val resolved = if (language == AppLanguage.SYSTEM) initial.systemLanguage else language
        return FileNameFormatter.defaultTitle(clock.now(), TimeZone.currentSystemDefault(), resolved)
    }

    private fun save(block: suspend () -> Result<Unit, AppError>) {
        viewModelScope.launch {
            if (block() is Result.Failure) effectChannel.send(SettingsEffect.ShowSaveError)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
