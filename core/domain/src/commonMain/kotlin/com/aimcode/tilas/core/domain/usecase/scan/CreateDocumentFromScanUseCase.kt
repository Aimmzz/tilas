package com.aimcode.tilas.core.domain.usecase.scan

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.usecase.card.AutoCropCardPagesUseCase
import com.aimcode.tilas.core.domain.usecase.document.GenerateDefaultTitleUseCase
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType

/**
 * Hasil scan atau gambar galeri yang akan dijadikan dokumen baru.
 * @param language bahasa app yang sudah di-resolve, untuk judul default.
 * @param cardType hanya untuk [DocumentType.CARD].
 */
public data class ScanImport(
    val type: DocumentType,
    val cardType: CardType?,
    val folderId: String?,
    val sourceUris: List<String>,
    val language: AppLanguage,
)

/**
 * Buat dokumen dengan judul default lalu salin semua halaman ke storage app.
 * Kalau penyalinan gagal, dokumen yang baru dibuat dihapus lagi sehingga tidak ada dokumen kosong.
 * Kartu: setiap sisi di-crop otomatis ke ID-1 kalau rasionya dalam toleransi (SPEC §7.6).
 */
public class CreateDocumentFromScanUseCase(
    private val documents: DocumentRepository,
    private val pages: PageRepository,
    private val generateTitle: GenerateDefaultTitleUseCase,
    private val autoCropCard: AutoCropCardPagesUseCase,
) {
    public suspend operator fun invoke(request: ScanImport): Result<Document, AppError> {
        if (request.sourceUris.isEmpty()) return Result.Failure(AppError.ScanCancelled)
        val cardType = request.cardType.takeIf { request.type == DocumentType.CARD }

        val title = when (val result = generateTitle(request.language, cardType)) {
            is Result.Success -> result.data
            is Result.Failure -> return result
        }
        val document = when (val result = documents.createDocument(title, request.type, cardType, request.folderId)) {
            is Result.Success -> result.data
            is Result.Failure -> return result
        }
        return when (val imported = pages.importPages(document.id, request.sourceUris)) {
            is Result.Success -> {
                val created = if (request.type == DocumentType.CARD) autoCropCard(imported.data) else imported.data
                Result.Success(document.copy(pageCount = created.size, coverThumbPath = created.firstOrNull()?.thumbPath))
            }
            is Result.Failure -> {
                documents.deleteDocument(document.id)
                imported
            }
        }
    }
}
