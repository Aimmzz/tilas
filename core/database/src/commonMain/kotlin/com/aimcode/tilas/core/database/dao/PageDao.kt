package com.aimcode.tilas.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.aimcode.tilas.core.database.entity.PageEntity
import kotlinx.coroutines.flow.Flow

@Dao
public interface PageDao {

    @Query("SELECT * FROM pages WHERE documentId = :documentId ORDER BY pageIndex ASC")
    public fun observeByDocument(documentId: String): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE documentId = :documentId ORDER BY pageIndex ASC")
    public suspend fun getByDocument(documentId: String): List<PageEntity>

    @Query("SELECT * FROM pages WHERE id = :id")
    public suspend fun getById(id: String): PageEntity?

    @Query("SELECT COALESCE(MAX(pageIndex), -1) FROM pages WHERE documentId = :documentId")
    public suspend fun maxIndex(documentId: String): Int

    @Insert
    public suspend fun insert(pages: List<PageEntity>)

    @Update
    public suspend fun update(page: PageEntity): Int

    @Query("UPDATE pages SET pageIndex = :index WHERE id = :id AND documentId = :documentId")
    public suspend fun setIndex(documentId: String, id: String, index: Int): Int

    @Query("DELETE FROM pages WHERE id = :id")
    public suspend fun deleteById(id: String): Int

    /**
     * Susun ulang halaman dalam satu transaksi. [orderedIds] harus berisi tepat semua halaman dokumen.
     * Kalau tidak cocok, tidak ada yang diubah dan hasilnya `false`.
     */
    @Transaction
    public suspend fun reorder(documentId: String, orderedIds: List<String>): Boolean {
        val currentIds = getByDocument(documentId).map { it.id }
        if (orderedIds.size != currentIds.size || orderedIds.toSet() != currentIds.toSet()) return false
        orderedIds.forEachIndexed { index, id -> setIndex(documentId, id, index) }
        return true
    }

    /** Hapus satu halaman lalu rapatkan indeks halaman sisanya (0..n-1), dalam satu transaksi. */
    @Transaction
    public suspend fun deleteAndReindex(documentId: String, pageId: String): Boolean {
        if (deleteById(pageId) == 0) return false
        getByDocument(documentId).forEachIndexed { index, page ->
            if (page.pageIndex != index) setIndex(documentId, page.id, index)
        }
        return true
    }

    /** Ganti satu halaman dengan halaman baru di indeks yang sama (scan ulang), dalam satu transaksi. */
    @Transaction
    public suspend fun replace(oldId: String, replacement: PageEntity): Boolean {
        val old = getById(oldId) ?: return false
        deleteById(oldId)
        insert(listOf(replacement.copy(documentId = old.documentId, pageIndex = old.pageIndex)))
        return true
    }
}
