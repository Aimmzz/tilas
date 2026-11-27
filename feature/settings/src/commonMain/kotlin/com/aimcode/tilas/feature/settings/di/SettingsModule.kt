package com.aimcode.tilas.feature.settings.di

import com.aimcode.tilas.feature.settings.SettingsViewModel
import com.aimcode.tilas.feature.settings.licenses.LicensesViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule: Module = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::LicensesViewModel)
}
