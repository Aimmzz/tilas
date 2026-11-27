package com.aimcode.tilas.core.data.di

import com.aimcode.tilas.core.common.DefaultDispatcherProvider
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.IdGenerator
import com.aimcode.tilas.core.common.UuidIdGenerator
import com.aimcode.tilas.core.data.repository.AboutLibrariesLicenseRepository
import com.aimcode.tilas.core.data.repository.DataStoreSettingsRepository
import com.aimcode.tilas.core.data.repository.FileExportRepository
import com.aimcode.tilas.core.data.repository.RoomDocumentRepository
import com.aimcode.tilas.core.data.repository.RoomFolderRepository
import com.aimcode.tilas.core.data.repository.RoomPageRepository
import com.aimcode.tilas.core.database.di.databaseModule
import com.aimcode.tilas.core.datastore.di.datastoreModule
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.ExportRepository
import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.domain.repository.LicenseRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.storage.di.storageModule
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import kotlin.time.Clock

public val dataModule: Module = module {
    includes(datastoreModule, databaseModule, storageModule)
    single<DispatcherProvider> { DefaultDispatcherProvider }
    single<Clock> { Clock.System }
    single<IdGenerator> { UuidIdGenerator }

    singleOf(::DataStoreSettingsRepository) { bind<SettingsRepository>() }
    singleOf(::RoomFolderRepository) { bind<FolderRepository>() }
    singleOf(::RoomDocumentRepository) { bind<DocumentRepository>() }
    singleOf(::RoomPageRepository) { bind<PageRepository>() }
    singleOf(::FileExportRepository) { bind<ExportRepository>() }
    // Platform wajib menyediakan LicenseDataSource (lihat initKoin).
    singleOf(::AboutLibrariesLicenseRepository) { bind<LicenseRepository>() }
}
