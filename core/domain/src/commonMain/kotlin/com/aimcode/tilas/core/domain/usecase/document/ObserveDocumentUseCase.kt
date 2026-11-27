package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.model.Document
import kotlinx.coroutines.flow.Flow

/** Satu dokumen; `null` kalau sudah dihapus. */
public class ObserveDocumentUseCase(private val documents: DocumentRepository) {
    public operator fun invoke(id: String): Flow<Document?> = documents.observeDocument(id)
}
