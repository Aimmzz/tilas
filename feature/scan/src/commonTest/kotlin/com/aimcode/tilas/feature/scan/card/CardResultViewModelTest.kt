package com.aimcode.tilas.feature.scan.card

import app.cash.turbine.test
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.usecase.card.CropCardSideUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.page.ObservePagesUseCase
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CardResultViewModelTest {

    private val documents = FakeDocuments()
    private val pages = FakePages()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    /** `state` memakai `WhileSubscribed`, jadi harus dikoleksi seperti di layar. */
    private fun TestScope.viewModel(): CardResultViewModel =
        CardResultViewModel("d1", ObserveDocumentUseCase(documents), ObservePagesUseCase(pages), CropCardSideUseCase(pages)).also { vm ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        }

    @Test
    fun uncroppedSideOpensRequiredCropOnlyOnce() = runTest {
        pages.flow.value = listOf(page("p1", crop = null))
        val vm = viewModel()
        val crop = assertNotNull(vm.state.value.crop)
        assertEquals("p1", crop.pageId)
        assertTrue(crop.required)

        vm.onAction(CardResultAction.CancelCrop)
        assertNull(vm.state.value.crop)
        // Halaman yang sama dipancarkan ulang: tidak dibuka lagi.
        pages.flow.update { it.map { page -> page.copy(thumbPath = "/t/new.jpg") } }
        assertNull(vm.state.value.crop)
    }

    @Test
    fun applyingCropSavesFrameAndOpensNextUncroppedSide() = runTest {
        pages.flow.value = listOf(page("p1", crop = null), page("p2", index = 1, crop = null))
        val vm = viewModel()
        assertEquals("p1", vm.state.value.crop?.pageId)

        vm.onAction(CardResultAction.ApplyCrop)
        val saved = pages.edited.single()
        assertEquals("p1", saved.id)
        assertNotNull(saved.crop)
        assertEquals("p2", vm.state.value.crop?.pageId)
        assertEquals(1, vm.state.value.crop?.sideIndex)
    }

    @Test
    fun tappingMissingBackRequestsAddBack() = runTest {
        pages.flow.value = listOf(page("p1"))
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(CardResultAction.TapSide(1))
            assertEquals(CardResultEffect.RequestAddBack("d1"), awaitItem())
        }
        vm.onAction(CardResultAction.TapSide(0))
        assertEquals(CardResultSheet.SideOptions(0), vm.state.value.sheet)
    }

    @Test
    fun redoRescansOnlySideOrAsksWhichSide() = runTest {
        pages.flow.value = listOf(page("p1"))
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(CardResultAction.StartRedo)
            assertEquals(CardResultEffect.RequestRescan("d1", "p1"), awaitItem())

            pages.flow.value = listOf(page("p1"), page("p2", index = 1))
            vm.onAction(CardResultAction.StartRedo)
            assertEquals(CardResultSheet.RedoSide, vm.state.value.sheet)
            vm.onAction(CardResultAction.RescanSide(1))
            assertEquals(CardResultEffect.RequestRescan("d1", "p2"), awaitItem())
        }
        assertNull(vm.state.value.sheet)
    }

    @Test
    fun continueOpensExportWithSelectedLayout() = runTest {
        pages.flow.value = listOf(page("p1"), page("p2", index = 1))
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(CardResultAction.SelectLayout(CardLayout.SIDE_BY_SIDE))
            vm.onAction(CardResultAction.Continue)
            assertEquals(CardResultEffect.RequestExport("d1", CardLayout.SIDE_BY_SIDE), awaitItem())
        }
    }

    @Test
    fun deletedDocumentNavigatesBack() = runTest {
        pages.flow.value = listOf(page("p1"))
        val vm = viewModel()
        vm.effects.test {
            documents.document.value = null
            assertEquals(CardResultEffect.NavigateBack, awaitItem())
        }
    }
}

private val FULL = CropQuad(PointF(0.1f, 0.1f), PointF(0.9f, 0.1f), PointF(0.9f, 0.9f), PointF(0.1f, 0.9f))

private fun page(id: String, index: Int = 0, crop: CropQuad? = FULL) =
    Page(id, "d1", index, "/o/$id.jpg", "/p/$id.jpg", "/t/$id.jpg", PageFilter.ORIGINAL, 0, crop, 1600, 1200)

private class FakeDocuments : DocumentRepository {
    private val now = Instant.parse("2026-11-27T08:00:00Z")
    val document = MutableStateFlow<Document?>(Document("d1", "KTP", DocumentType.CARD, CardType.KTP, null, 2, null, now, now))

    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> = error("not used")
    override fun observeDocument(id: String): Flow<Document?> = document
    override fun observeDocumentCount(): Flow<Int> = error("not used")
    override suspend fun getAllTitles(): Result<List<String>, AppError> = error("not used")
    override suspend fun createDocument(title: String, type: DocumentType, cardType: CardType?, folderId: String?): Result<Document, AppError> =
        error("not used")
    override suspend fun renameDocument(id: String, title: String): Result<Unit, AppError> = error("not used")
    override suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError> = error("not used")
    override suspend fun deleteDocument(id: String): Result<Unit, AppError> = error("not used")
}

private class FakePages : PageRepository {
    val flow = MutableStateFlow<List<Page>>(emptyList())
    val edited = mutableListOf<Page>()

    override fun observePages(documentId: String): Flow<List<Page>> = flow
    override suspend fun getPages(documentId: String): Result<List<Page>, AppError> = Result.Success(flow.value)
    override suspend fun addPages(documentId: String, pages: List<Page>): Result<Unit, AppError> = error("not used")
    override suspend fun importPages(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> = error("not used")
    override suspend fun updatePage(page: Page): Result<Unit, AppError> = error("not used")
    override suspend fun applyEdits(page: Page): Result<Page, AppError> {
        edited += page
        flow.update { list -> list.map { if (it.id == page.id) page else it } }
        return Result.Success(page)
    }
    override suspend fun replacePage(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> = error("not used")
    override suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError> = error("not used")
    override suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError> = error("not used")
}
