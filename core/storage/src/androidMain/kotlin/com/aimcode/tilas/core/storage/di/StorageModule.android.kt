package com.aimcode.tilas.core.storage.di

import android.os.StatFs
import com.aimcode.tilas.core.storage.AndroidImageCodec
import com.aimcode.tilas.core.storage.FreeSpaceProvider
import com.aimcode.tilas.core.storage.ImageCodec
import com.aimcode.tilas.core.storage.StoragePaths
import okio.Path.Companion.toOkioPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val storagePlatformModule: Module = module {
    single {
        val context = androidContext()
        StoragePaths(filesDir = context.filesDir.toOkioPath(), cacheDir = context.cacheDir.toOkioPath())
    }
    single<FreeSpaceProvider> { FreeSpaceProvider { path -> StatFs(path.toString()).availableBytes } }
    single<ImageCodec> { AndroidImageCodec(androidContext()) }
}
