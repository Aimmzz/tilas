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

    /**
     * Salin gambar dari [sourceUris] (URI sementara scanner/galeri) ke storage app, buat gambar proses dan thumbnail,
     * lalu tambahkan sebagai halaman di akhir dokumen. Semua atau tidak sama sekali: kalau satu gagal, file yang
     * sudah dibuat dihapus dan tidak ada halaman yang ditambahkan.
     * Gagal [AppError.StorageFull] kalau ruang < 50 MB, [AppError.FileMissing] kalau sumber tidak bisa dibaca.
     */
    public suspend fun importPages(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError>

    /** Simpan perubahan data halaman tanpa membuat ulang gambar. */
    public suspend fun updatePage(page: Page): Result<Unit, AppError>

    /**
     * Terapkan [Page.filter], [Page.rotation], dan [Page.crop] yang baru: gambar proses dan thumbnail dibuat ulang
     * dari gambar asli (yang tidak pernah diubah), lalu halaman disimpan. Satu halaman diproses dalam satu waktu.
     */
    public suspend fun applyEdits(page: Page): Result<Page, AppError>

    /**
     * Scan ulang: gambar dari [sourceUri] menggantikan halaman [pageId] di posisi yang sama.
     * Halaman pengganti punya id baru dan mulai tanpa filter, rotasi, atau crop. File halaman lama dihapus.
     */
    public suspend fun replacePage(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError>

    /** [orderedIds] harus berisi tepat semua halaman dokumen, kalau tidak hasilnya gagal dan urutan tidak berubah. */
    public suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError>

    /** Hapus halaman beserta file-nya, lalu rapatkan indeks halaman lain. */
    public suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError>
}
