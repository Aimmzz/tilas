package com.aimcode.tilas.core.i18n.di

import com.aimcode.tilas.core.i18n.LocaleController
import com.aimcode.tilas.core.i18n.createLocaleController
import org.koin.core.module.Module
import org.koin.dsl.module

public val i18nModule: Module = module {
    single<LocaleController> { createLocaleController() }
}
