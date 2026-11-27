package com.aimcode.tilas.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.aimcode.tilas.core.database.dao.DocumentDao
import com.aimcode.tilas.core.database.dao.FolderDao
import com.aimcode.tilas.core.database.dao.PageDao
import com.aimcode.tilas.core.database.entity.DocumentEntity
import com.aimcode.tilas.core.database.entity.FolderEntity
import com.aimcode.tilas.core.database.entity.PageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * Database Tilas. Schema diekspor ke `core/database/schemas/`.
 * Migrasi eksplisit dimulai dari versi 2: tambahkan ke [TILAS_MIGRATIONS].
 */
@Database(
    entities = [FolderEntity::class, DocumentEntity::class, PageEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(TilasDatabaseConstructor::class)
public abstract class TilasDatabase : RoomDatabase() {
    public abstract fun folderDao(): FolderDao
    public abstract fun documentDao(): DocumentDao
    public abstract fun pageDao(): PageDao

    public companion object {
        public const val FILE_NAME: String = "tilas.db"
    }
}

// Implementasi actual dibuat oleh compiler Room (KSP) per target.
@Suppress("KotlinNoActualForExpect")
public expect object TilasDatabaseConstructor : RoomDatabaseConstructor<TilasDatabase> {
    override fun initialize(): TilasDatabase
}

/** Daftar migrasi. Versi 1 belum butuh migrasi. */
internal val TILAS_MIGRATIONS = emptyArray<androidx.room.migration.Migration>()

/** Pengaturan builder yang sama untuk semua platform (SPEC §6). */
public fun RoomDatabase.Builder<TilasDatabase>.buildTilasDatabase(): TilasDatabase =
    addMigrations(*TILAS_MIGRATIONS)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
