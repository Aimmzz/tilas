package com.aimcode.tilas.core.domain.usecase.page

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.usecase.card.AutoCropCardPagesUseCase
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import kotlinx.coroutines.flow.firstOrNull

/** Tambah hasil scan di akhir dokumen yang sudah ada. Sisi kartu baru langsung di-crop otomatis. */
public class AddPagesUseCase(
    private val documents: DocumentRepository,
    private val pages: PageRepository,
    private val autoCropCard: AutoCropCardPagesUseCase,
) {
    public suspend operator fun invoke(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> {
        if (sourceUris.isEmpty()) return Result.Failure(AppError.ScanCancelled)
        return when (val result = pages.importPages(documentId, sourceUris)) {
            is Result.Success -> Result.Success(
                if (documents.isCard(documentId)) autoCropCard(result.data) else result.data,
            )
            is Result.Failure -> result
        }
    }
}

/** Scan ulang satu halaman: gambar baru menggantikan halaman lama di posisi yang sama. Sisi kartu di-crop otomatis. */
public class ReplacePageUseCase(
    private val documents: DocumentRepository,
    private val pages: PageRepository,
    private val autoCropCard: AutoCropCardPagesUseCase,
) {
    public suspend operator fun invoke(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> =
        when (val result = pages.replacePage(documentId, pageId, sourceUri)) {
            is Result.Success -> Result.Success(
                if (documents.isCard(documentId)) autoCropCard(listOf(result.data)).first() else result.data,
            )
            is Result.Failure -> result
        }
}

private suspend fun DocumentRepository.isCard(documentId: String): Boolean =
    observeDocument(documentId).firstOrNull()?.type == DocumentType.CARD
