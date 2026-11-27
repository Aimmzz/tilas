package com.aimcode.tilas.core.domain.usecase.page

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.Page

/** Tambah hasil scan di akhir dokumen yang sudah ada. */
public class AddPagesUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> =
        if (sourceUris.isEmpty()) Result.Failure(AppError.ScanCancelled) else pages.importPages(documentId, sourceUris)
}

/** Scan ulang satu halaman: gambar baru menggantikan halaman lama di posisi yang sama. */
public class ReplacePageUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> =
        pages.replacePage(documentId, pageId, sourceUri)
}
