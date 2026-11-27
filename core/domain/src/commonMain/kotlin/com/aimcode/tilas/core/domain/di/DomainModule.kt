package com.aimcode.tilas.core.domain.di

import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetAppLanguageUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultPaperUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultQualityUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDynamicColorUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetThemeModeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

public val domainModule: Module = module {
    factoryOf(::ObserveSettingsUseCase)
    factoryOf(::SetThemeModeUseCase)
    factoryOf(::SetDynamicColorUseCase)
    factoryOf(::SetAppLanguageUseCase)
    factoryOf(::SetDefaultPaperUseCase)
    factoryOf(::SetDefaultQualityUseCase)
}
