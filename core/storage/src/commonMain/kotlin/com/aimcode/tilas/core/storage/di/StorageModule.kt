package com.aimcode.tilas.core.storage.di

import com.aimcode.tilas.core.storage.FileStore
import okio.FileSystem
import okio.SYSTEM
import org.koin.core.module.Module
import org.koin.dsl.module

/** Menyediakan [com.aimcode.tilas.core.storage.StoragePaths], [com.aimcode.tilas.core.storage.FreeSpaceProvider], dan [com.aimcode.tilas.core.storage.ImageCodec], dan [com.aimcode.tilas.core.storage.export.ExportGateway]. */
internal expect val storagePlatformModule: Module

public val storageModule: Module = module {
    includes(storagePlatformModule)
    single { FileStore(fileSystem = FileSystem.SYSTEM, paths = get(), freeSpace = get()) }
}
