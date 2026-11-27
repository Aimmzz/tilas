package com.aimcode.tilas.core.datastore.di

import com.aimcode.tilas.core.datastore.SettingsDataSource
import com.aimcode.tilas.core.datastore.createSettingsDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val datastorePlatformModule: Module = module {
    single {
        createSettingsDataStore(androidContext().filesDir.resolve(SettingsDataSource.FILE_NAME).absolutePath)
    }
}
