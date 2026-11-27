package com.aimcode.tilas.core.storage.di

import com.aimcode.tilas.core.storage.FreeSpaceProvider
import com.aimcode.tilas.core.storage.ImageCodec
import com.aimcode.tilas.core.storage.IosExportGateway
import com.aimcode.tilas.core.storage.IosImageCodec
import com.aimcode.tilas.core.storage.StoragePaths
import com.aimcode.tilas.core.storage.export.ExportGateway
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSystemFreeSize
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSUserDomainMask

internal actual val storagePlatformModule: Module = module {
    single {
        StoragePaths(
            filesDir = directory(NSDocumentDirectory).toPath(),
            cacheDir = directory(NSCachesDirectory).toPath(),
        )
    }
    single<FreeSpaceProvider> { FreeSpaceProvider { path -> freeBytes(path.toString()) } }
    single<ImageCodec> { IosImageCodec() }
    single<ExportGateway> { IosExportGateway() }
}

@OptIn(ExperimentalForeignApi::class)
private fun directory(type: NSSearchPathDirectory): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = type,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "Directory $type unavailable" }
}

@OptIn(ExperimentalForeignApi::class)
private fun freeBytes(path: String): Long {
    val attributes = NSFileManager.defaultManager.attributesOfFileSystemForPath(path, error = null)
    return (attributes?.get(NSFileSystemFreeSize) as? NSNumber)?.longLongValue ?: Long.MAX_VALUE
}
