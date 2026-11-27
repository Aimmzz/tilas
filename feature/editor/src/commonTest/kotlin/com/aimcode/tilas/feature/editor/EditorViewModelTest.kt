package com.aimcode.tilas.feature.editor

import app.cash.turbine.test
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.RenameDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.page.ApplyFilterToAllUseCase
import com.aimcode.tilas.core.domain.usecase.page.CropPageUseCase
import com.aimcode.tilas.core.domain.usecase.page.DeletePageUseCase
import com.aimcode.tilas.core.domain.usecase.page.ObservePagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.ReorderPagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.RotatePageUseCase
import com.aimcode.tilas.core.domain.usecase.page.SetPageFilterUseCase
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModelTest {

    private val documents = FakeDocuments()
    private val pages = FakePages(List(3) { page("p$it", it) })

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(startPage: Int = 0): EditorViewModel {
        val vm = EditorViewModel(
            documentId = "d1",
            startPage = startPage,
            observeDocument = ObserveDocumentUseCase(documents),
            observePages = ObservePagesUseCase(pages),
            renameDocument = RenameDocumentUseCase(documents),
            rotatePage = RotatePageUseCase(pages),
            setPageFilter = SetPageFilterUseCase(pages),
            applyFilterToAll = ApplyFilterToAllUseCase(pages),
            cropPage = CropPageUseCase(pages),
            deletePage = DeletePageUseCase(documents, pages),
            reorderPages = ReorderPagesUseCase(pages),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        return vm
    }

    @Test
    fun loadsDocumentAndStartsAtRequestedPage() = runTest {
        val vm = viewModel(startPage = 2)
        val state = vm.state.value
        assertEquals("Scan 1", state.title)
        assertEquals(3, state.pages.size)
        assertEquals("p2", state.currentPage?.id)
        assertEquals(EditorMode.Filter, state.mode)
    }

    @Test
    fun rotateAndFilterEditCurrentPage() = runTest {
        val vm = viewModel()
        vm.onAction(EditorAction.SelectPage(1))
        vm.onAction(EditorAction.Rotate)
        assertEquals(90, pages.current()[1].rotation)
        vm.onAction(EditorAction.SetFilter(PageFilter.BLACK_WHITE))
        assertEquals(PageFilter.BLACK_WHITE, pages.current()[1].filter)
        assertFalse(vm.state.value.isBusy)
    }

    @Test
    fun progressAppearsOnlyAfter300ms() = runTest {
        val gate = CompletableDeferred<Unit>()
        pages.gate = gate
        val vm = viewModel()
        vm.onAction(EditorAction.Rotate)
        assertTrue(vm.state.value.isBusy)
        advanceTimeBy(EditorViewModel.PROGRESS_DELAY_MS - 1)
        assertNull(vm.state.value.progress)
        advanceTimeBy(2)
        assertEquals(EditorProgress.SinglePage, vm.state.value.progress)
        // Selama sibuk, aksi lain diabaikan.
        vm.onAction(EditorAction.SetFilter(PageFilter.SHARP))
        gate.complete(Unit)
        assertFalse(vm.state.value.isBusy)
        assertNull(vm.state.value.progress)
        assertEquals(1, pages.edits)
    }

    @Test
    fun applyFilterToAllPages() = runTest {
        val vm = viewModel()
        vm.onAction(EditorAction.SetFilter(PageFilter.GRAYSCALE))
        vm.onAction(EditorAction.ApplyFilterToAll)
        assertTrue(pages.current().all { it.filter == PageFilter.GRAYSCALE })
    }

    @Test
    fun cropDraftIsAppliedInOriginalCoordinates() = runTest {
        val vm = viewModel()
        vm.onAction(EditorAction.SelectMode(EditorMode.Crop))
        assertEquals(CropGeometry.FULL, vm.state.value.cropDraft)
        vm.onAction(EditorAction.MoveCropCorner(0, PointF(0.1f, 0.2f)))
        vm.onAction(EditorAction.ApplyCrop)
        assertEquals(PointF(0.1f, 0.2f), pages.current()[0].crop?.tl)
        assertEquals(EditorMode.Filter, vm.state.value.mode)
        assertNull(vm.state.value.cropDraft)
    }

    @Test
    fun backInCropModeCancelsInsteadOfLeaving() = runTest {
        val vm = viewModel()
        vm.onAction(EditorAction.SelectMode(EditorMode.Crop))
        vm.effects.test {
            vm.onAction(EditorAction.Back)
            expectNoEvents()
            assertEquals(EditorMode.Filter, vm.state.value.mode)
            vm.onAction(EditorAction.Back)
            assertEquals(EditorEffect.NavigateBack, awaitItem())
        }
        assertNull(pages.current()[0].crop)
    }

    @Test
    fun deleteAsksForConfirmationAndLastPageClosesEditor() = runTest {
        pages.flow.value = listOf(page("p0", 0))
        val vm = viewModel()
        vm.onAction(EditorAction.StartDelete)
        assertEquals(EditorDialog.DeletePage(pageNumber = 1, isLastPage = true), vm.state.value.dialog)
        vm.effects.test {
            vm.onAction(EditorAction.ConfirmDialog)
            assertEquals(EditorEffect.NavigateBack, awaitItem())
        }
        assertEquals(listOf("d1"), documents.deleted)
    }

    @Test
    fun reorderKeepsCurrentPageSelected() = runTest {
        val vm = viewModel()
        vm.onAction(EditorAction.SelectPage(0))
        vm.onAction(EditorAction.Reorder(listOf("p1", "p2", "p0")))
        assertEquals(listOf("p1", "p2", "p0"), pages.current().map { it.id })
        assertEquals("p0", vm.state.value.currentPage?.id)
    }

    @Test
    fun addPagesRequestsScannerAndJumpsToFirstNewPage() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(EditorAction.AddPages)
            assertEquals(EditorEffect.RequestAddPages("d1"), awaitItem())
        }
        pages.flow.value = pages.current() + page("p3", 3) + page("p4", 4)
        assertEquals("p3", vm.state.value.currentPage?.id)
    }

    @Test
    fun rescanRequestsScannerForCurrentPage() = runTest {
        val vm = viewModel(startPage = 1)
        vm.effects.test {
            vm.onAction(EditorAction.Rescan)
            assertEquals(EditorEffect.RequestRescan("d1", "p1"), awaitItem())
        }
    }

    @Test
    fun renameUpdatesTitleAndRejectsBlank() = runTest {
        val vm = viewModel()
        vm.onAction(EditorAction.StartRename)
        assertIs<EditorDialog.Rename>(vm.state.value.dialog)
        vm.onAction(EditorAction.RenameTextChange("Surat lamaran"))
        vm.onAction(EditorAction.ConfirmDialog)
        assertEquals("Surat lamaran", vm.state.value.title)
        assertNull(vm.state.value.dialog)
    }

    @Test
    fun failedEditShowsError() = runTest {
        pages.failure = AppError.FileMissing
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(EditorAction.Rotate)
            assertEquals(EditorEffect.ShowError, awaitItem())
        }
        assertFalse(vm.state.value.isBusy)
    }
}

private val T0 = Instant.parse("2026-11-26T09:33:00Z")

private fun page(id: String, index: Int) = Page(id, "d1", index, "/o/$id", "/p/$id", "/t/$id", PageFilter.ORIGINAL, 0, null, 1000, 1400)

private class FakeDocuments : DocumentRepository {
    val document = MutableStateFlow<Document?>(Document("d1", "Scan 1", DocumentType.DOCUMENT, null, null, 3, null, T0, T0))
    val deleted = mutableListOf<String>()

    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> = error("not used")
    override fun observeDocument(id: String): Flow<Document?> = document
    override fun observeDocumentCount(): Flow<Int> = error("not used")
    override suspend fun getAllTitles(): Result<List<String>, AppError> = Result.Success(emptyList())
    override suspend fun createDocument(title: String, type: DocumentType, cardType: CardType?, folderId: String?): Result<Document, AppError> =
        error("not used")
    override suspend fun renameDocument(id: String, title: String): Result<Unit, AppError> {
        document.value = document.value?.copy(title = title)
        return Result.Success(Unit)
    }
    override suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError> = error("not used")
    override suspend fun deleteDocument(id: String): Result<Unit, AppError> {
        deleted += id
        document.value = null
        return Result.Success(Unit)
    }
}

private class FakePages(initial: List<Page>) : PageRepository {
    val flow = MutableStateFlow(initial)
    var gate: CompletableDeferred<Unit>? = null
    var failure: AppError? = null
    var edits = 0

    fun current() = flow.value

    override fun observePages(documentId: String): Flow<List<Page>> = flow.map { it.sortedBy { p -> p.index } }
    override suspend fun getPages(documentId: String): Result<List<Page>, AppError> = Result.Success(current())
    override suspend fun importPages(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> = error("not used")
    override suspend fun addPages(documentId: String, pages: List<Page>): Result<Unit, AppError> = error("not used")
    override suspend fun updatePage(page: Page): Result<Unit, AppError> = error("not used")

    override suspend fun applyEdits(page: Page): Result<Page, AppError> {
        gate?.await()
        failure?.let { return Result.Failure(it) }
        edits++
        flow.value = current().map { if (it.id == page.id) page else it }
        return Result.Success(page)
    }

    override suspend fun replacePage(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> = error("not used")

    override suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError> {
        val byId = current().associateBy { it.id }
        flow.value = orderedIds.mapIndexed { index, id -> byId.getValue(id).copy(index = index) }
        return Result.Success(Unit)
    }

    override suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError> {
        flow.value = current().filterNot { it.id == pageId }.mapIndexed { i, p -> p.copy(index = i) }
        return Result.Success(Unit)
    }
}
