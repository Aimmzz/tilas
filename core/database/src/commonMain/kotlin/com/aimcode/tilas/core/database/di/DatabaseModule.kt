package com.aimcode.tilas.core.database.di

import androidx.room.RoomDatabase
import com.aimcode.tilas.core.database.TilasDatabase
import com.aimcode.tilas.core.database.buildTilasDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/** Menyediakan `RoomDatabase.Builder<TilasDatabase>` dengan lokasi file per platform. */
internal expect val databasePlatformModule: Module

public val databaseModule: Module = module {
    includes(databasePlatformModule)
    single<TilasDatabase> { get<RoomDatabase.Builder<TilasDatabase>>().buildTilasDatabase() }
    single { get<TilasDatabase>().folderDao() }
    single { get<TilasDatabase>().documentDao() }
    single { get<TilasDatabase>().pageDao() }
}
