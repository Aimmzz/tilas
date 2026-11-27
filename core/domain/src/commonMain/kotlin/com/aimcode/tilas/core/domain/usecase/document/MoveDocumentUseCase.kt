package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository

/** [folderId] `null` = keluarkan dari folder ("Tanpa folder"). */
public class MoveDocumentUseCase(private val documents: DocumentRepository) {
    public suspend operator fun invoke(id: String, folderId: String?): Result<Unit, AppError> =
        documents.moveDocument(id, folderId)
}
