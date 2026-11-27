package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository

/** Judul dibersihkan dengan [FileNameFormatter.sanitize] (judul jadi nama file saat export). Judul kosong ditolak. */
public class RenameDocumentUseCase(private val documents: DocumentRepository) {
    public suspend operator fun invoke(id: String, title: String): Result<Unit, AppError> {
        val clean = FileNameFormatter.sanitize(title)
        if (clean.isEmpty()) return Result.Failure(AppError.Unknown(IllegalArgumentException("Blank title")))
        return documents.renameDocument(id, clean)
    }
}
