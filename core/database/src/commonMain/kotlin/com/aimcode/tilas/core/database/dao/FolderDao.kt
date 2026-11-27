package com.aimcode.tilas.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.aimcode.tilas.core.database.entity.FolderEntity
import com.aimcode.tilas.core.database.entity.FolderWithCount
import kotlinx.coroutines.flow.Flow

@Dao
public interface FolderDao {

    @Query(
        """
        SELECT f.*, (SELECT COUNT(*) FROM documents d WHERE d.folderId = f.id) AS documentCount
        FROM folders f
        ORDER BY f.sortOrder ASC, f.createdAt ASC
        """,
    )
    public fun observeAll(): Flow<List<FolderWithCount>>

    @Query("SELECT * FROM folders WHERE id = :id")
    public suspend fun getById(id: String): FolderEntity?

    @Query("SELECT name FROM folders")
    public suspend fun getAllNames(): List<String>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM folders")
    public suspend fun maxSortOrder(): Int

    @Insert
    public suspend fun insert(folder: FolderEntity)

    @Query("UPDATE folders SET name = :name WHERE id = :id")
    public suspend fun rename(id: String, name: String): Int

    @Query("UPDATE folders SET color = :color WHERE id = :id")
    public suspend fun setColor(id: String, color: String): Int

    /** Dokumen di dalamnya tidak ikut terhapus: `folderId` menjadi NULL (FK `SET NULL`). */
    @Query("DELETE FROM folders WHERE id = :id")
    public suspend fun delete(id: String): Int
}
