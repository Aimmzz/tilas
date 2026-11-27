package com.aimcode.tilas.core.datastore.di

import com.aimcode.tilas.core.datastore.SettingsDataSource
import com.aimcode.tilas.core.datastore.createSettingsDataStore
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
internal actual val datastorePlatformModule: Module = module {
    single {
        val documents = NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null,
        )
        createSettingsDataStore(requireNotNull(documents?.path) + "/" + SettingsDataSource.FILE_NAME)
    }
}
