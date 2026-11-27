package com.aimcode.tilas.core.domain.usecase.page

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.PageRepository

/**
 * Hapus satu halaman beserta file-nya. Kalau itu halaman terakhir, dokumennya ikut dihapus (SPEC §7.4).
 * Hasil `true` berarti dokumennya ikut terhapus.
 */
public class DeletePageUseCase(
    private val documents: DocumentRepository,
    private val pages: PageRepository,
) {
    public suspend operator fun invoke(documentId: String, pageId: String): Result<Boolean, AppError> {
        val deleted = pages.deletePage(documentId, pageId)
        if (deleted is Result.Failure) return deleted
        val remaining = when (val result = pages.getPages(documentId)) {
            is Result.Success -> result.data
            is Result.Failure -> return result
        }
        if (remaining.isNotEmpty()) return Result.Success(false)
        return when (val result = documents.deleteDocument(documentId)) {
            is Result.Success -> Result.Success(true)
            is Result.Failure -> result
        }
    }
}
