package com.aimcode.tilas.core.domain.usecase.export

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.ExportRepository
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.ExportFormat
import com.aimcode.tilas.core.model.ExportRequest
import com.aimcode.tilas.core.model.ExportedFiles
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SavedExport
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.defaultExportFormat
import kotlinx.coroutines.flow.first

/** Nama file cadangan kalau judul dokumen kosong setelah dibersihkan. */
public const val FALLBACK_EXPORT_NAME: String = "Tilas"

/**
 * Permintaan export awal untuk [document] (SPEC §7.5): nama dari judul, format sesuai jenis, kertas dan kualitas dari
 * setelan, **tanpa watermark**. Kartu: lembar bertumpuk (SPEC §7.6).
 */
public fun defaultExportRequest(document: Document, settings: UserSettings): ExportRequest = ExportRequest(
    documentId = document.id,
    fileName = FileNameFormatter.sanitize(document.title).ifEmpty { FALLBACK_EXPORT_NAME },
    format = document.type.defaultExportFormat(),
    paperSize = settings.defaultPaper,
    quality = settings.defaultQuality,
    watermark = null,
    cardLayout = if (document.type == DocumentType.CARD) CardLayout.STACKED else null,
)

public class EstimateExportSizeUseCase(private val exports: ExportRepository) {
    public suspend operator fun invoke(
        documentId: String,
        format: ExportFormat,
        cardLayout: CardLayout? = null,
    ): Result<Map<Quality, Long>, AppError> = exports.estimateSizes(documentId, format, cardLayout)
}

/** Export ke file sementara. Kalau watermark dipakai, teks/opacity/gayanya diingat untuk export berikutnya. */
public class ExportDocumentUseCase(
    private val exports: ExportRepository,
    private val settings: SettingsRepository,
) {
    public suspend operator fun invoke(request: ExportRequest): Result<ExportedFiles, AppError> {
        val name = FileNameFormatter.sanitize(request.fileName).ifEmpty { FALLBACK_EXPORT_NAME }
        val result = exports.export(request.copy(fileName = name))
        val watermark = request.watermark
        // Gagal mengingat setelan tidak boleh menggagalkan export yang sudah jadi.
        if (result is Result.Success && watermark != null) settings.setLastWatermark(watermark)
        return result
    }
}

public class SaveExportUseCase(private val exports: ExportRepository) {
    public suspend operator fun invoke(files: ExportedFiles): Result<SavedExport, AppError> = exports.save(files)
}

public class ShareExportUseCase(private val exports: ExportRepository) {
    public suspend operator fun invoke(files: ExportedFiles): Result<Unit, AppError> = exports.share(files)
}

public class OpenSavedExportUseCase(private val exports: ExportRepository) {
    public suspend operator fun invoke(saved: SavedExport): Result<Unit, AppError> = exports.open(saved)
}

/** "Bagikan" dari menu dokumen: export dengan pengaturan awal (tanpa watermark) lalu buka share sheet. */
public class ShareDocumentUseCase(
    private val documents: DocumentRepository,
    private val settings: SettingsRepository,
    private val exportDocument: ExportDocumentUseCase,
    private val exports: ExportRepository,
) {
    public suspend operator fun invoke(documentId: String): Result<Unit, AppError> {
        val document = documents.observeDocument(documentId).first() ?: return Result.Failure(AppError.FileMissing)
        val request = defaultExportRequest(document, settings.settings.first())
        return when (val files = exportDocument(request)) {
            is Result.Success -> exports.share(files.data)
            is Result.Failure -> files
        }
    }
}
