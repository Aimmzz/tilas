package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository

/** Hapus dokumen beserta semua halaman dan file-nya. */
public class DeleteDocumentUseCase(private val documents: DocumentRepository) {
    public suspend operator fun invoke(id: String): Result<Unit, AppError> = documents.deleteDocument(id)
}
