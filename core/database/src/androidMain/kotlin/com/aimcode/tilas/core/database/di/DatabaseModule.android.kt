package com.aimcode.tilas.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.aimcode.tilas.core.database.TilasDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val databasePlatformModule: Module = module {
    single<RoomDatabase.Builder<TilasDatabase>> {
        val context = androidContext().applicationContext
        Room.databaseBuilder<TilasDatabase>(
            context = context,
            name = context.getDatabasePath(TilasDatabase.FILE_NAME).absolutePath,
        )
    }
}
