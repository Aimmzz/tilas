package com.aimcode.tilas.core.data.di

import com.aimcode.tilas.core.common.DefaultDispatcherProvider
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.data.repository.DataStoreSettingsRepository
import com.aimcode.tilas.core.datastore.di.datastoreModule
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

public val dataModule: Module = module {
    includes(datastoreModule)
    single<DispatcherProvider> { DefaultDispatcherProvider }
    singleOf(::DataStoreSettingsRepository) { bind<SettingsRepository>() }
}
