package com.aimcode.tilas.shared.di

import com.aimcode.tilas.core.data.di.dataModule
import com.aimcode.tilas.core.domain.di.domainModule
import com.aimcode.tilas.core.i18n.di.i18nModule
import com.aimcode.tilas.feature.settings.di.settingsModule
import com.aimcode.tilas.shared.AppViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

private val sharedModule: Module = module {
    viewModelOf(::AppViewModel)
}

/**
 * Merakit semua modul Koin. Dipanggil sekali dari `TilasApplication` (Android)
 * dan `MainViewController` (iOS). Platform wajib menyediakan `AppInfo` lewat [appDeclaration].
 */
fun initKoin(appDeclaration: KoinAppDeclaration = {}): KoinApplication = startKoin {
    appDeclaration()
    modules(
        dataModule,
        domainModule,
        i18nModule,
        settingsModule,
        sharedModule,
    )
}
