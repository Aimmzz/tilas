package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.flow.Flow

/** Daftar dokumen Beranda: cari judul/nama folder, filter folder (`null` = semua), urutan. */
public class ObserveDocumentsUseCase(private val documents: DocumentRepository) {
    public operator fun invoke(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> =
        documents.observeDocuments(query.trim(), folderId, sortOrder)
}
