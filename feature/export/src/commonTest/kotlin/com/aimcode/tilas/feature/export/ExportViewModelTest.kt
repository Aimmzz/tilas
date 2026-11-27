package com.aimcode.tilas.feature.export

import app.cash.turbine.test
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.ExportRepository
import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.domain.usecase.document.MoveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.EstimateExportSizeUseCase
import com.aimcode.tilas.core.domain.usecase.export.ExportDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.OpenSavedExportUseCase
import com.aimcode.tilas.core.domain.usecase.export.SaveExportUseCase
import com.aimcode.tilas.core.domain.usecase.export.ShareDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.ShareExportUseCase
import com.aimcode.tilas.core.domain.usecase.folder.ObserveFoldersUseCase
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.ExportFormat
import com.aimcode.tilas.core.model.ExportRequest
import com.aimcode.tilas.core.model.ExportedFiles
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SaveLocation
import com.aimcode.tilas.core.model.SavedExport
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkOptions
import com.aimcode.tilas.core.model.WatermarkStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ExportViewModelTest {

    private val documents = FakeDocuments()
    private val settings = FakeSettings()
    private val exports = FakeExports()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(): ExportViewModel {
        val exportDocument = ExportDocumentUseCase(exports, settings)
        return ExportViewModel(
            observeDocument = ObserveDocumentUseCase(documents),
            observeFolders = ObserveFoldersUseCase(FakeFolders()),
            observeSettings = ObserveSettingsUseCase(settings),
            estimateSize = EstimateExportSizeUseCase(exports),
            exportDocument = exportDocument,
            saveExport = SaveExportUseCase(exports),
            shareExport = ShareExportUseCase(exports),
            openSavedExport = OpenSavedExportUseCase(exports),
            shareDocument = ShareDocumentUseCase(documents, settings, exportDocument, exports),
            moveDocument = MoveDocumentUseCase(documents),
        )
    }

    @Test
    fun watermarkAlwaysStartsOffAndPrefillsLastText() = runTest {
        settings.settings.update {
            it.copy(lastWatermarkText = "Hanya untuk CPNS", lastWatermarkOpacity = 0.4f, lastWatermarkStyle = WatermarkStyle.TILED)
        }
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))

        val state = vm.state.value
        assertTrue(state.visible)
        assertFalse(state.watermarkEnabled)
        assertEquals("Hanya untuk CPNS", state.watermarkText)
        assertEquals(0.4f, state.watermarkOpacity)
        assertEquals(WatermarkStyle.TILED, state.watermarkStyle)
    }

    @Test
    fun cardDocumentUsesLayoutFromCallerAndSendsItWithRequest() = runTest {
        documents.document.update { it?.copy(type = DocumentType.CARD, cardType = CardType.KTP) }
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1", CardLayout.SIDE_BY_SIDE))
        assertEquals(CardLayout.SIDE_BY_SIDE, vm.state.value.cardLayout)
        assertEquals(CardLayout.SIDE_BY_SIDE, exports.lastEstimateLayout)

        vm.onAction(ExportAction.SelectCardLayout(CardLayout.STACKED))
        assertEquals(CardLayout.STACKED, exports.lastEstimateLayout)
        vm.onAction(ExportAction.SelectFormat(ExportFormat.JPG))
        vm.onAction(ExportAction.Save)
        assertEquals(CardLayout.STACKED, exports.lastRequest?.cardLayout)
        assertEquals(ExportFormat.JPG, exports.lastRequest?.format)
    }

    @Test
    fun cardDocumentDefaultsToStackedAndOtherDocumentsIgnoreLayout() = runTest {
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1", CardLayout.SIDE_BY_SIDE))
        assertNull(vm.state.value.cardLayout)
        vm.onAction(ExportAction.SelectCardLayout(CardLayout.STACKED))
        assertNull(vm.state.value.cardLayout)
        vm.onAction(ExportAction.Dismiss)

        documents.document.update { it?.copy(type = DocumentType.CARD, cardType = CardType.SIM) }
        vm.onAction(ExportAction.Open("d1"))
        assertEquals(CardLayout.STACKED, vm.state.value.cardLayout)
    }

    @Test
    fun watermarkIsOffAgainAfterExportingWithIt() = runTest {
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))
        vm.onAction(ExportAction.SetWatermarkEnabled(true))
        vm.onAction(ExportAction.WatermarkTextChange("Hanya untuk bank"))
        vm.onAction(ExportAction.Share)

        assertEquals(WatermarkOptions("Hanya untuk bank", UserSettings.DEFAULT_WATERMARK_OPACITY, WatermarkStyle.DIAGONAL_CENTER), exports.lastRequest?.watermark)
        assertEquals("Hanya untuk bank", settings.settings.value.lastWatermarkText)
        assertFalse(vm.state.value.visible)

        vm.onAction(ExportAction.Open("d1"))
        assertFalse(vm.state.value.watermarkEnabled)
        assertEquals("Hanya untuk bank", vm.state.value.watermarkText)
    }

    @Test
    fun exportWithoutWatermarkSendsNoWatermarkAndKeepsLastText() = runTest {
        settings.settings.update { it.copy(lastWatermarkText = "Lama") }
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))
        vm.onAction(ExportAction.Share)

        assertNull(exports.lastRequest?.watermark)
        assertEquals("Lama", settings.settings.value.lastWatermarkText)
    }

    @Test
    fun defaultsFollowDocumentTypeAndSettings() = runTest {
        settings.settings.update { it.copy(defaultPaper = PaperSize.F4, defaultQuality = Quality.SMALL) }
        documents.document.value = document(type = DocumentType.IMAGE)
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))

        val state = vm.state.value
        assertEquals(ExportFormat.JPG, state.format)
        assertEquals(PaperSize.F4, state.paper)
        assertEquals(Quality.SMALL, state.quality)
        assertEquals("KTP Budi", state.fileName)
    }

    @Test
    fun fileNameIsFilteredAndBlankNameBlocksSubmit() = runTest {
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))
        vm.onAction(ExportAction.FileNameChange("Surat/kuasa:2026"))
        assertEquals("Suratkuasa2026", vm.state.value.fileName)

        vm.onAction(ExportAction.FileNameChange("   "))
        assertFalse(vm.state.value.canSubmit)
        vm.onAction(ExportAction.Save)
        assertNull(exports.lastRequest)
    }

    @Test
    fun watermarkOnWithBlankTextBlocksSubmit() = runTest {
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))
        vm.onAction(ExportAction.SetWatermarkEnabled(true))
        vm.onAction(ExportAction.WatermarkTextChange(" "))
        assertFalse(vm.state.value.canSubmit)
    }

    @Test
    fun estimatesFollowSelectedFormat() = runTest {
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))
        assertEquals(1_000L, vm.state.value.estimates[Quality.SMALL])

        vm.onAction(ExportAction.SelectFormat(ExportFormat.PNG))
        assertEquals(ExportFormat.PNG, exports.lastEstimateFormat)
        assertEquals(3_000L, vm.state.value.estimates[Quality.SMALL])
        assertFalse(vm.state.value.estimating)
    }

    @Test
    fun saveClosesSheetAndReportsLocation() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(ExportAction.Open("d1"))
            vm.onAction(ExportAction.Save)
            assertEquals(ExportEffect.Saved(SaveLocation.DOWNLOADS), awaitItem())
        }
        assertFalse(vm.state.value.visible)
        assertFalse(vm.state.value.working)

        vm.onAction(ExportAction.OpenSaved)
        assertEquals(1, exports.openCount)
    }

    @Test
    fun saveAsksPermissionThenRetries() = runTest {
        exports.needsPermission = true
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(ExportAction.Open("d1"))
            vm.onAction(ExportAction.Save)
            assertEquals(ExportEffect.RequestStoragePermission, awaitItem())
            assertTrue(vm.state.value.visible)

            exports.needsPermission = false
            vm.onAction(ExportAction.StoragePermissionResult(granted = true))
            assertEquals(ExportEffect.Saved(SaveLocation.DOWNLOADS), awaitItem())
        }
        assertEquals(1, exports.exportCount)
    }

    @Test
    fun deniedPermissionReportsError() = runTest {
        exports.needsPermission = true
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(ExportAction.Open("d1"))
            vm.onAction(ExportAction.Save)
            assertEquals(ExportEffect.RequestStoragePermission, awaitItem())
            vm.onAction(ExportAction.StoragePermissionResult(granted = false))
            assertEquals(ExportEffect.Failed(AppError.PermissionRequired), awaitItem())
        }
    }

    @Test
    fun changedFolderMovesDocumentOnSubmit() = runTest {
        val vm = viewModel()
        vm.onAction(ExportAction.Open("d1"))
        vm.onAction(ExportAction.Share)
        assertNull(documents.movedTo)

        vm.onAction(ExportAction.Open("d1"))
        vm.onAction(ExportAction.OpenFolderPicker)
        vm.onAction(ExportAction.SelectFolder("f1"))
        assertFalse(vm.state.value.folderPickerVisible)
        vm.onAction(ExportAction.Share)
        assertEquals("f1", documents.movedTo)
    }

    @Test
    fun quickShareUsesDefaultsWithoutWatermark() = runTest {
        settings.settings.update { it.copy(lastWatermarkText = "Lama") }
        val vm = viewModel()
        vm.onAction(ExportAction.QuickShare("d1"))

        assertNull(exports.lastRequest?.watermark)
        assertEquals(1, exports.shareCount)
        assertFalse(vm.state.value.visible)
        assertFalse(vm.state.value.working)
    }
}

private fun document(type: DocumentType = DocumentType.DOCUMENT) = Document(
    id = "d1",
    title = "KTP Budi",
    type = type,
    cardType = null,
    folderId = null,
    pageCount = 2,
    coverThumbPath = null,
    createdAt = Instant.fromEpochMilliseconds(0),
    updatedAt = Instant.fromEpochMilliseconds(0),
)

private class FakeDocuments : DocumentRepository {
    val document = MutableStateFlow<Document?>(document())
    var movedTo: String? = null

    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> = error("not used")
    override fun observeDocument(id: String): Flow<Document?> = document
    override fun observeDocumentCount(): Flow<Int> = error("not used")
    override suspend fun getAllTitles(): Result<List<String>, AppError> = error("not used")
    override suspend fun createDocument(title: String, type: DocumentType, cardType: CardType?, folderId: String?): Result<Document, AppError> =
        error("not used")
    override suspend fun renameDocument(id: String, title: String): Result<Unit, AppError> = error("not used")
    override suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError> {
        movedTo = folderId
        document.update { it?.copy(folderId = folderId) }
        return Result.Success(Unit)
    }
    override suspend fun deleteDocument(id: String): Result<Unit, AppError> = error("not used")
}

private class FakeFolders : FolderRepository {
    override fun observeFolders(): Flow<List<Folder>> =
        flowOf(listOf(Folder("f1", "Pribadi", FolderColor.entries.first(), Instant.fromEpochMilliseconds(0), 0)))
    override suspend fun createFolder(name: String, color: FolderColor): Result<Folder, AppError> = error("not used")
    override suspend fun renameFolder(id: String, name: String): Result<Unit, AppError> = error("not used")
    override suspend fun setFolderColor(id: String, color: FolderColor): Result<Unit, AppError> = error("not used")
    override suspend fun deleteFolder(id: String): Result<Unit, AppError> = error("not used")
}

private class FakeSettings : SettingsRepository {
    override val settings = MutableStateFlow(UserSettings())

    private fun write(change: (UserSettings) -> UserSettings): Result<Unit, AppError> {
        settings.update(change)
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
    var lastEstimateFormat: ExportFormat? = null
    var lastEstimateLayout: CardLayout? = null
    var needsPermission = false
    var exportCount = 0
    var shareCount = 0
    var openCount = 0

    override suspend fun clearTemporaryExports(): Result<Unit, AppError> = Result.Success(Unit)

    override suspend fun estimateSizes(
        documentId: String,
        format: ExportFormat,
        cardLayout: CardLayout?,
    ): Result<Map<Quality, Long>, AppError> {
        lastEstimateFormat = format
        lastEstimateLayout = cardLayout
        val base = (format.ordinal + 1) * 1_000L
        return Result.Success(Quality.entries.associateWith { base * (it.ordinal + 1) })
    }

    override suspend fun export(request: ExportRequest): Result<ExportedFiles, AppError> {
        lastRequest = request
        exportCount++
        return Result.Success(ExportedFiles(listOf("/cache/exports/${request.fileName}.${request.format.name.lowercase()}"), request.format))
    }

    override suspend fun save(files: ExportedFiles): Result<SavedExport, AppError> =
        if (needsPermission) Result.Failure(AppError.PermissionRequired)
        else Result.Success(SavedExport(SaveLocation.DOWNLOADS, listOf("content://saved/1"), files.format))

    override suspend fun share(files: ExportedFiles): Result<Unit, AppError> {
        shareCount++
        return Result.Success(Unit)
    }

    override suspend fun open(saved: SavedExport): Result<Unit, AppError> {
        openCount++
        return Result.Success(Unit)
    }
}
