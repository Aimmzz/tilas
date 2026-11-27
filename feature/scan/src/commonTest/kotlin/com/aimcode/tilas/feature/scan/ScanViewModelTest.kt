package com.aimcode.tilas.feature.scan

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.usecase.card.AutoCropCardPagesUseCase
import com.aimcode.tilas.core.domain.usecase.document.GenerateDefaultTitleUseCase
import com.aimcode.tilas.core.domain.usecase.page.AddPagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.ReplacePageUseCase
import com.aimcode.tilas.core.domain.usecase.scan.CreateDocumentFromScanUseCase
import com.aimcode.tilas.core.i18n.LocaleController
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.scanner.ScanConfig
import com.aimcode.tilas.core.scanner.ScanResult
import com.aimcode.tilas.core.scanner.ScannedPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ScanViewModelTest {

    private val now = Instant.parse("2026-11-26T09:33:00Z")
    private val documents = FakeDocuments(now)
    private val pages = FakePages()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(saved: SavedStateHandle = SavedStateHandle()) = ScanViewModel(
        savedState = saved,
        createDocument = CreateDocumentFromScanUseCase(
            documents = documents,
            pages = pages,
            generateTitle = GenerateDefaultTitleUseCase(
                documents = documents,
                clock = object : Clock {
                    override fun now(): Instant = now
                },
                timeZone = { TimeZone.of("Asia/Jakarta") },
            ),
            autoCropCard = AutoCropCardPagesUseCase(pages),
        ),
        addPages = AddPagesUseCase(documents, pages, AutoCropCardPagesUseCase(pages)),
        replacePage = ReplacePageUseCase(documents, pages, AutoCropCardPagesUseCase(pages)),
        localeController = FakeLocale,
    )

    @Test
    fun openShowsSheetAndStartLaunchesScannerWithoutLimitForDocuments() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.Open(folderId = null))
        assertTrue(vm.state.value.sheetVisible)

        vm.effects.test {
            vm.onAction(ScanAction.StartScan)
            assertEquals(ScanEffect.LaunchScanner(ScanConfig(pageLimit = 0, allowGalleryImport = true)), awaitItem())
        }
        assertFalse(vm.state.value.sheetVisible)
    }

    @Test
    fun cardModeLimitsToTwoPages() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.SelectMode(DocumentType.CARD))
        vm.effects.test {
            vm.onAction(ScanAction.StartScan)
            assertEquals(ScanEffect.LaunchScanner(ScanConfig(pageLimit = 2, allowGalleryImport = true)), awaitItem())
            vm.onAction(ScanAction.PickFromGallery)
            assertEquals(ScanEffect.LaunchPicker(maxItems = 2), awaitItem())
        }
    }

    @Test
    fun scanSuccessCreatesDocumentInFolderWithResolvedLanguage() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.Open(folderId = "f1"))
        vm.onAction(ScanAction.SelectMode(DocumentType.CARD))
        vm.onAction(ScanAction.SelectCardType(CardType.SIM))

        vm.effects.test {
            vm.onAction(ScanAction.ScannerFinished(ScanResult.Success(listOf(ScannedPage("content://1"), ScannedPage("content://2")))))
            assertEquals(ScanEffect.DocumentCreated("d1", DocumentType.CARD), awaitItem())
        }
        val created = documents.created.single()
        assertEquals("SIM 26 Nov 2026 16.33", created.title)
        assertEquals("f1", created.folderId)
        assertEquals(CardType.SIM, created.cardType)
        assertEquals(listOf("content://1", "content://2"), pages.imported["d1"])
        assertFalse(vm.state.value.isImporting)
    }

    @Test
    fun cancelledScanDoesNothing() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.ScannerFinished(ScanResult.Cancelled))
        assertNull(vm.state.value.dialog)
        assertTrue(documents.created.isEmpty())
    }

    @Test
    fun unavailableScannerOffersGalleryAndPickedImagesAreImported() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.ScannerFinished(ScanResult.Failed(AppError.ScannerUnavailable)))
        assertEquals(ScanDialog.ScannerUnavailable, vm.state.value.dialog)

        vm.effects.test {
            vm.onAction(ScanAction.PickFromGallery)
            assertEquals(ScanEffect.LaunchPicker(maxItems = ScanViewModel.MAX_GALLERY_PICK), awaitItem())
            assertNull(vm.state.value.dialog)
            vm.onAction(ScanAction.GalleryPicked(listOf("content://g")))
            assertEquals(ScanEffect.DocumentCreated("d1", DocumentType.DOCUMENT), awaitItem())
        }
    }

    @Test
    fun emptyGalleryPickDoesNothing() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.GalleryPicked(emptyList()))
        assertTrue(documents.created.isEmpty())
        assertNull(vm.state.value.dialog)
    }

    @Test
    fun storageFullShowsDialog() = runTest {
        documents.createFailure = AppError.StorageFull
        val vm = viewModel()
        vm.onAction(ScanAction.ScannerFinished(ScanResult.Success(listOf(ScannedPage("content://1")))))
        assertEquals(ScanDialog.StorageFull, vm.state.value.dialog)
        assertFalse(vm.state.value.isImporting)
    }

    @Test
    fun importFailureShowsDialogAndRemovesDocument() = runTest {
        pages.failure = AppError.FileMissing
        val vm = viewModel()
        vm.onAction(ScanAction.ScannerFinished(ScanResult.Success(listOf(ScannedPage("content://1")))))
        assertEquals(ScanDialog.ImportFailed, vm.state.value.dialog)
        assertEquals(listOf("d1"), documents.deleted)
    }

    @Test
    fun addPagesOpensScannerDirectlyAndAppendsToDocument() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.SelectMode(DocumentType.CARD))
        vm.effects.test {
            vm.onAction(ScanAction.AddPages("d7"))
            assertEquals(ScanEffect.LaunchScanner(ScanConfig(pageLimit = 0, allowGalleryImport = true)), awaitItem())
            vm.onAction(ScanAction.ScannerFinished(ScanResult.Success(listOf(ScannedPage("content://a"), ScannedPage("content://b")))))
            expectNoEvents()
        }
        assertFalse(vm.state.value.sheetVisible)
        assertEquals(listOf("content://a", "content://b"), pages.imported["d7"])
        assertTrue(documents.created.isEmpty())
    }

    @Test
    fun addingCardBackIsLimitedToOnePage() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(ScanAction.AddPages("d7", maxPages = 1))
            assertEquals(ScanEffect.LaunchScanner(ScanConfig(pageLimit = 1, allowGalleryImport = true)), awaitItem())
            vm.onAction(ScanAction.PickFromGallery)
            assertEquals(ScanEffect.LaunchPicker(maxItems = 1), awaitItem())
        }
        vm.onAction(ScanAction.GalleryPicked(listOf("content://back", "content://extra")))
        assertEquals(listOf("content://back"), pages.imported["d7"])
    }

    @Test
    fun rescanReplacesOnePage() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(ScanAction.RescanPage("d7", "p3"))
            assertEquals(ScanEffect.LaunchScanner(ScanConfig(pageLimit = 1, allowGalleryImport = true)), awaitItem())
            vm.onAction(ScanAction.PickFromGallery)
            assertEquals(ScanEffect.LaunchPicker(maxItems = 1), awaitItem())
        }
        vm.onAction(ScanAction.GalleryPicked(listOf("content://new", "content://extra")))
        assertEquals(listOf(Triple("d7", "p3", "content://new")), pages.replaced)
    }

    @Test
    fun openingSheetAfterAddPagesCreatesNewDocumentAgain() = runTest {
        val vm = viewModel()
        vm.onAction(ScanAction.AddPages("d7"))
        vm.onAction(ScanAction.Open(folderId = null))
        vm.onAction(ScanAction.ScannerFinished(ScanResult.Success(listOf(ScannedPage("content://1")))))
        assertEquals(1, documents.created.size)
        assertNull(pages.imported["d7"])
    }

    @Test
    fun modeAndFolderSurviveProcessDeath() = runTest {
        val saved = SavedStateHandle()
        viewModel(saved).apply {
            onAction(ScanAction.Open(folderId = "f9"))
            onAction(ScanAction.SelectMode(DocumentType.CARD))
            onAction(ScanAction.SelectCardType(CardType.NPWP))
            onAction(ScanAction.StartScan)
        }
        // ViewModel baru dengan state tersimpan yang sama, seperti setelah proses dimatikan.
        val restored = viewModel(SavedStateHandle(saved.keys().associateWith { saved.get<Any?>(it) }))
        assertEquals(DocumentType.CARD, restored.state.value.mode)
        assertEquals(CardType.NPWP, restored.state.value.cardType)
        restored.onAction(ScanAction.ScannerFinished(ScanResult.Success(listOf(ScannedPage("content://1")))))
        assertEquals("f9", documents.created.single().folderId)
        assertEquals(CardType.NPWP, documents.created.single().cardType)
    }
}

private object FakeLocale : LocaleController {
    override fun current(): AppLanguage = AppLanguage.SYSTEM
    override fun systemLanguage(): AppLanguage = AppLanguage.INDONESIAN
    override fun apply(language: AppLanguage) = Unit
}

private class FakeDocuments(private val now: Instant) : DocumentRepository {
    val created = mutableListOf<Document>()
    val deleted = mutableListOf<String>()
    var createFailure: AppError? = null

    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> = emptyFlow()
    override fun observeDocument(id: String): Flow<Document?> = emptyFlow()
    override fun observeDocumentCount(): Flow<Int> = emptyFlow()
    override suspend fun getAllTitles(): Result<List<String>, AppError> = Result.Success(created.map { it.title })

    override suspend fun createDocument(
        title: String,
        type: DocumentType,
        cardType: CardType?,
        folderId: String?,
    ): Result<Document, AppError> {
        createFailure?.let { return Result.Failure(it) }
        val document = Document("d${created.size + 1}", title, type, cardType, folderId, 0, null, now, now)
        created += document
        return Result.Success(document)
    }

    override suspend fun renameDocument(id: String, title: String): Result<Unit, AppError> = error("not used")
    override suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError> = error("not used")
    override suspend fun deleteDocument(id: String): Result<Unit, AppError> {
        deleted += id
        return Result.Success(Unit)
    }
}

private class FakePages : PageRepository {
    val imported = mutableMapOf<String, List<String>>()
    val replaced = mutableListOf<Triple<String, String, String>>()
    var failure: AppError? = null

    override fun observePages(documentId: String): Flow<List<Page>> = emptyFlow()
    override suspend fun getPages(documentId: String): Result<List<Page>, AppError> = error("not used")
    override suspend fun addPages(documentId: String, pages: List<Page>): Result<Unit, AppError> = error("not used")
    override suspend fun importPages(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> {
        failure?.let { return Result.Failure(it) }
        imported[documentId] = sourceUris
        return Result.Success(emptyList())
    }

    override suspend fun updatePage(page: Page): Result<Unit, AppError> = error("not used")
    override suspend fun applyEdits(page: Page): Result<Page, AppError> = error("not used")
    override suspend fun replacePage(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> {
        failure?.let { return Result.Failure(it) }
        replaced += Triple(documentId, pageId, sourceUri)
        return Result.Success(Page(pageId, documentId, 0, "", "", "", PageFilter.ORIGINAL, 0, null, 1, 1))
    }
    override suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError> = error("not used")
    override suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError> = error("not used")
}
