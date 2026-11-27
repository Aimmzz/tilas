package com.aimcode.tilas.core.storage.di

import android.os.StatFs
import com.aimcode.tilas.core.storage.AndroidExportGateway
import com.aimcode.tilas.core.storage.AndroidImageCodec
import com.aimcode.tilas.core.storage.FreeSpaceProvider
import com.aimcode.tilas.core.storage.ImageCodec
import com.aimcode.tilas.core.storage.StoragePaths
import com.aimcode.tilas.core.storage.export.ExportGateway
import com.aimcode.tilas.core.storage.export.WatermarkFont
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
    // WatermarkFont didaftarkan di `shared` (font ada di designsystem); tanpa itu pakai font tebal sistem.
    single<ImageCodec> { AndroidImageCodec(androidContext(), getOrNull<WatermarkFont>() ?: WatermarkFont(null)) }
    single<ExportGateway> { AndroidExportGateway(androidContext()) }
}
