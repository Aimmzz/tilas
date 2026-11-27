package com.aimcode.tilas.core.domain.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.model.Page
import kotlinx.coroutines.flow.Flow

public interface PageRepository {
    /** Halaman urut berdasarkan [Page.index]. */
    public fun observePages(documentId: String): Flow<List<Page>>

    public suspend fun getPages(documentId: String): Result<List<Page>, AppError>

    /** Tambahkan halaman di akhir dokumen. File-nya harus sudah ada di lokasi [Page] (path absolut di storage app). */
    public suspend fun addPages(documentId: String, pages: List<Page>): Result<Unit, AppError>

    /** Simpan perubahan filter, rotasi, crop, atau ukuran. */
    public suspend fun updatePage(page: Page): Result<Unit, AppError>

    /** [orderedIds] harus berisi tepat semua halaman dokumen, kalau tidak hasilnya gagal dan urutan tidak berubah. */
    public suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError>

    /** Hapus halaman beserta file-nya, lalu rapatkan indeks halaman lain. */
    public suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError>
}
