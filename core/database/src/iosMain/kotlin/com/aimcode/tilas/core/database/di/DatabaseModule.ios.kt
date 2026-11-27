package com.aimcode.tilas.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.aimcode.tilas.core.database.TilasDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val databasePlatformModule: Module = module {
    single<RoomDatabase.Builder<TilasDatabase>> {
        Room.databaseBuilder<TilasDatabase>(name = "${documentDirectory()}/${TilasDatabase.FILE_NAME}")
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "Documents directory unavailable" }
}
