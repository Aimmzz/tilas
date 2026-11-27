package com.aimcode.tilas.core.domain.usecase.export

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.ExportRepository
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.ExportFormat
import com.aimcode.tilas.core.model.ExportRequest
import com.aimcode.tilas.core.model.ExportedFiles
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SavedExport
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkOptions
import com.aimcode.tilas.core.model.WatermarkStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Instant

class ExportUseCasesTest {

    private val settings = FakeSettings()
    private val exports = FakeExports()
    private val exportDocument = ExportDocumentUseCase(exports, settings)

    @Test
    fun defaultRequestHasNoWatermarkAndFollowsTypeAndSettings() {
        val prefs = UserSettings(defaultPaper = PaperSize.LETTER, defaultQuality = Quality.ORIGINAL, lastWatermarkText = "Lama")
        val pdf = defaultExportRequest(document(DocumentType.DOCUMENT, "Surat: kuasa"), prefs)
        assertNull(pdf.watermark)
        assertEquals(ExportFormat.PDF, pdf.format)
        assertEquals(PaperSize.LETTER, pdf.paperSize)
        assertEquals(Quality.ORIGINAL, pdf.quality)
        assertEquals("Surat kuasa", pdf.fileName)

        assertEquals(ExportFormat.JPG, defaultExportRequest(document(DocumentType.IMAGE), prefs).format)
        assertEquals(ExportFormat.PDF, defaultExportRequest(document(DocumentType.CARD), prefs).format)
        assertNull(pdf.cardLayout)
        assertEquals(CardLayout.STACKED, defaultExportRequest(document(DocumentType.CARD), prefs).cardLayout)
        assertEquals(FALLBACK_EXPORT_NAME, defaultExportRequest(document(title = "///"), prefs).fileName)
    }

    @Test
    fun exportSanitizesNameAndRemembersWatermark() = runTest {
        val watermark = WatermarkOptions("Hanya untuk bank", 0.3f, WatermarkStyle.TILED)
        val result = exportDocument(request(fileName = " KTP*Budi ", watermark = watermark))

        assertIs<Result.Success<ExportedFiles>>(result)
        assertEquals("KTPBudi", exports.lastRequest?.fileName)
        assertEquals("Hanya untuk bank", settings.settings.value.lastWatermarkText)
        assertEquals(WatermarkStyle.TILED, settings.settings.value.lastWatermarkStyle)
    }

    @Test
    fun failedExportDoesNotRememberWatermark() = runTest {
        exports.fail = true
        exportDocument(request(fileName = "", watermark = WatermarkOptions("Baru", 0.3f, WatermarkStyle.TILED)))

        assertEquals(FALLBACK_EXPORT_NAME, exports.lastRequest?.fileName)
        assertEquals("", settings.settings.value.lastWatermarkText)
    }

    private fun request(fileName: String, watermark: WatermarkOptions?) = ExportRequest(
        documentId = "d1",
        fileName = fileName,
        format = ExportFormat.PDF,
        paperSize = PaperSize.A4,
        quality = Quality.MEDIUM,
        watermark = watermark,
        cardLayout = null,
    )
}

private fun document(type: DocumentType = DocumentType.DOCUMENT, title: String = "Dokumen") = Document(
    id = "d1",
    title = title,
    type = type,
    cardType = null,
    folderId = null,
    pageCount = 1,
    coverThumbPath = null,
    createdAt = Instant.fromEpochMilliseconds(0),
    updatedAt = Instant.fromEpochMilliseconds(0),
)

private class FakeSettings : SettingsRepository {
    override val settings = MutableStateFlow(UserSettings())
    private fun write(change: (UserSettings) -> UserSettings): Result<Unit, AppError> {
        settings.value = change(settings.value)
        return Result.Success(Unit)
    }

    override suspend fun setThemeMode(mode: ThemeMode) = write { it.copy(themeMode = mode) }
    override suspend fun setDynamicColor(enabled: Boolean) = write { it.copy(dynamicColor = enabled) }
    override suspend fun setAppLanguage(language: AppLanguage) = write { it.copy(appLanguage = language) }
    override suspend fun setDefaultPaper(paper: PaperSize) = write { it.copy(defaultPaper = paper) }
    override suspend fun setDefaultQuality(quality: Quality) = write { it.copy(defaultQuality = quality) }
    override suspend fun setSortOrder(order: SortOrder) = write { it.copy(sortOrder = order) }
    override suspend fun setLastWatermark(options: WatermarkOptions) = write {
        it.copy(lastWatermarkText = options.text, lastWatermarkOpacity = options.opacity, lastWatermarkStyle = options.style)
    }
}

private class FakeExports : ExportRepository {
    var lastRequest: ExportRequest? = null
    var fail = false

    override suspend fun clearTemporaryExports(): Result<Unit, AppError> = Result.Success(Unit)
    override suspend fun estimateSizes(
        documentId: String,
        format: ExportFormat,
        cardLayout: CardLayout?,
    ): Result<Map<Quality, Long>, AppError> = Result.Success(emptyMap())
    override suspend fun export(request: ExportRequest): Result<ExportedFiles, AppError> {
        lastRequest = request
        return if (fail) Result.Failure(AppError.StorageFull) else Result.Success(ExportedFiles(listOf("/x.pdf"), request.format))
    }
    override suspend fun save(files: ExportedFiles): Result<SavedExport, AppError> = error("not used")
    override suspend fun share(files: ExportedFiles): Result<Unit, AppError> = error("not used")
    override suspend fun open(saved: SavedExport): Result<Unit, AppError> = error("not used")
}
