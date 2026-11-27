package com.aimcode.tilas.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.aimcode.tilas.core.database.entity.DocumentEntity
import com.aimcode.tilas.core.database.entity.DocumentWithMeta
import kotlinx.coroutines.flow.Flow

@Dao
public interface DocumentDao {

    /**
     * Daftar dokumen untuk Beranda.
     * - [query]: substring judul dokumen atau nama folder, sudah di-escape dengan [escapeLike]. String kosong = semua.
     *   `LIKE` SQLite tidak peka huruf besar/kecil untuk ASCII.
     * - [folderId]: `null` = semua folder.
     * - [sortByName]: `true` = judul A–Z, `false` = terbaru dulu.
     */
    @Query(
        """
        SELECT d.*,
            (SELECT COUNT(*) FROM pages p WHERE p.documentId = d.id) AS pageCount,
            (SELECT p.thumbPath FROM pages p WHERE p.documentId = d.id ORDER BY p.pageIndex ASC LIMIT 1) AS coverThumbPath
        FROM documents d
        LEFT JOIN folders f ON f.id = d.folderId
        WHERE (:folderId IS NULL OR d.folderId = :folderId)
            AND (:query = ''
                OR d.title LIKE '%' || :query || '%' ESCAPE '\'
                OR f.name LIKE '%' || :query || '%' ESCAPE '\')
        ORDER BY
            CASE WHEN :sortByName THEN d.title END COLLATE NOCASE ASC,
            d.updatedAt DESC
        """,
    )
    public fun observe(query: String, folderId: String?, sortByName: Boolean): Flow<List<DocumentWithMeta>>

    @Query(
        """
        SELECT d.*,
            (SELECT COUNT(*) FROM pages p WHERE p.documentId = d.id) AS pageCount,
            (SELECT p.thumbPath FROM pages p WHERE p.documentId = d.id ORDER BY p.pageIndex ASC LIMIT 1) AS coverThumbPath
        FROM documents d WHERE d.id = :id
        """,
    )
    public fun observeById(id: String): Flow<DocumentWithMeta?>

    @Query("SELECT COUNT(*) FROM documents")
    public fun observeCount(): Flow<Int>

    @Query("SELECT * FROM documents WHERE id = :id")
    public suspend fun getById(id: String): DocumentEntity?

    @Query("SELECT title FROM documents")
    public suspend fun getAllTitles(): List<String>

    @Insert
    public suspend fun insert(document: DocumentEntity)

    @Query("UPDATE documents SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    public suspend fun rename(id: String, title: String, updatedAt: Long): Int

    @Query("UPDATE documents SET folderId = :folderId, updatedAt = :updatedAt WHERE id = :id")
    public suspend fun moveToFolder(id: String, folderId: String?, updatedAt: Long): Int

    @Query("UPDATE documents SET updatedAt = :updatedAt WHERE id = :id")
    public suspend fun touch(id: String, updatedAt: Long): Int

    @Query("UPDATE documents SET lastExportPath = :path WHERE id = :id")
    public suspend fun setLastExportPath(id: String, path: String?): Int

    /** Halaman ikut terhapus (FK `CASCADE`). File di disk diurus repository. */
    @Query("DELETE FROM documents WHERE id = :id")
    public suspend fun delete(id: String): Int
}

/** Escape `\`, `%`, dan `_` untuk dipakai dengan `LIKE ... ESCAPE '\'`. */
public fun escapeLike(raw: String): String = buildString(raw.length) {
    raw.forEach { c ->
        if (c == '\\' || c == '%' || c == '_') append('\\')
        append(c)
    }
}
