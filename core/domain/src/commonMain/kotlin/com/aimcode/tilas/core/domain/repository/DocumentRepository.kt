package com.aimcode.tilas.core.domain.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.flow.Flow

public interface DocumentRepository {
    /**
     * @param query substring judul dokumen atau nama folder (tidak peka huruf besar/kecil). Kosong = semua.
     * @param folderId `null` = semua folder.
     */
    public fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>>

    public fun observeDocument(id: String): Flow<Document?>

    /** Jumlah semua dokumen, tanpa filter. */
    public fun observeDocumentCount(): Flow<Int>

    /** Semua judul yang sudah dipakai, untuk membuat judul unik. */
    public suspend fun getAllTitles(): Result<List<String>, AppError>

    /** Buat dokumen kosong (halaman ditambahkan lewat [PageRepository]). Gagal [AppError.StorageFull] kalau ruang < 50 MB. */
    public suspend fun createDocument(
        title: String,
        type: DocumentType,
        cardType: CardType?,
        folderId: String?,
    ): Result<Document, AppError>

    public suspend fun renameDocument(id: String, title: String): Result<Unit, AppError>

    public suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError>

    /** Hapus baris database beserta semua file halaman. Idempoten. */
    public suspend fun deleteDocument(id: String): Result<Unit, AppError>
}
