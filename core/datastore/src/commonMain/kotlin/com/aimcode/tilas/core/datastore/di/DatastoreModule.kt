package com.aimcode.tilas.core.datastore.di

import com.aimcode.tilas.core.datastore.SettingsDataSource
import org.koin.core.module.Module
import org.koin.dsl.module

/** Menyediakan `DataStore<Preferences>` dengan path khas platform. */
internal expect val datastorePlatformModule: Module

public val datastoreModule: Module = module {
    includes(datastorePlatformModule)
    single { SettingsDataSource(get()) }
}
