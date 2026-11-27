package com.aimcode.tilas.core.domain.usecase.page

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.usecase.card.AutoCropCardPagesUseCase
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PageEditUseCasesTest {

    private val repo = FakePageRepository(List(3) { page("p$it", it) })

    @Test
    fun rotateAddsQuarterTurnAndWraps() = runTest {
        assertEquals(Result.Success(90), RotatePageUseCase(repo)(page("p0", 0)).map { it.rotation })
        assertEquals(Result.Success(0), RotatePageUseCase(repo)(page("p0", 0).copy(rotation = 270)).map { it.rotation })
        assertEquals(2, repo.edited.size)
    }

    @Test
    fun sameFilterSkipsRendering() = runTest {
        SetPageFilterUseCase(repo)(page("p0", 0), PageFilter.ORIGINAL)
        assertTrue(repo.edited.isEmpty())
        SetPageFilterUseCase(repo)(page("p0", 0), PageFilter.SHARP)
        assertEquals(PageFilter.SHARP, repo.edited.single().filter)
    }

    @Test
    fun fullImageCropIsStoredAsNullAndPointsAreClamped() = runTest {
        val cropped = page("p0", 0).copy(crop = CropQuad(PointF(0.1f, 0.1f), PointF(0.9f, 0.1f), PointF(0.9f, 0.9f), PointF(0.1f, 0.9f)))
        CropPageUseCase(repo)(cropped, CropPageUseCase.FULL_IMAGE)
        assertNull(repo.edited.single().crop)

        val outside = CropQuad(PointF(-0.2f, 0.1f), PointF(1.3f, 0.1f), PointF(0.9f, 0.9f), PointF(0.1f, 0.9f))
        CropPageUseCase(repo)(page("p1", 1), outside)
        assertEquals(PointF(0f, 0.1f), repo.edited.last().crop?.tl)
        assertEquals(PointF(1f, 0.1f), repo.edited.last().crop?.tr)
    }

    @Test
    fun applyFilterToAllRendersOnlyChangedPagesAndReportsProgress() = runTest {
        repo.pages[1] = repo.pages[1].copy(filter = PageFilter.GRAYSCALE)
        val progress = mutableListOf<Pair<Int, Int>>()
        val result = ApplyFilterToAllUseCase(repo)("d1", PageFilter.GRAYSCALE) { done, total -> progress += done to total }
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf("p0", "p2"), repo.edited.map { it.id })
        assertEquals(listOf(0 to 2, 1 to 2, 2 to 2), progress)
    }

    @Test
    fun applyFilterToAllStopsAtFirstFailure() = runTest {
        repo.failOn = "p1"
        assertEquals(Result.Failure(AppError.FileMissing), ApplyFilterToAllUseCase(repo)("d1", PageFilter.SHARP))
        assertEquals(listOf("p0"), repo.edited.map { it.id })
    }

    @Test
    fun deletingLastPageDeletesDocument() = runTest {
        val documents = FakeDocuments()
        val delete = DeletePageUseCase(documents, repo)
        assertEquals(Result.Success(false), delete("d1", "p0"))
        assertEquals(Result.Success(false), delete("d1", "p1"))
        assertTrue(documents.deleted.isEmpty())
        assertEquals(Result.Success(true), delete("d1", "p2"))
        assertEquals(listOf("d1"), documents.deleted)
    }

    @Test
    fun addPagesRejectsEmptySelection() = runTest {
        assertEquals(Result.Failure(AppError.ScanCancelled), AddPagesUseCase(FakeDocuments(), repo, AutoCropCardPagesUseCase(repo))("d1", emptyList()))
    }
}

private fun <T, R> Result<T, AppError>.map(transform: (T) -> R): Result<R, AppError> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Failure -> this
}

private fun page(id: String, index: Int) = Page(
    id = id,
    documentId = "d1",
    index = index,
    originalPath = "/o/$id",
    processedPath = "/p/$id",
    thumbPath = "/t/$id",
    filter = PageFilter.ORIGINAL,
    rotation = 0,
    crop = null,
    widthPx = 100,
    heightPx = 140,
)

private class FakePageRepository(initial: List<Page>) : PageRepository {
    val pages = initial.toMutableList()
    val edited = mutableListOf<Page>()
    var failOn: String? = null

    override fun observePages(documentId: String): Flow<List<Page>> = emptyFlow()
    override suspend fun getPages(documentId: String): Result<List<Page>, AppError> = Result.Success(pages.toList())
    override suspend fun importPages(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> = error("not used")
    override suspend fun addPages(documentId: String, pages: List<Page>): Result<Unit, AppError> = error("not used")
    override suspend fun updatePage(page: Page): Result<Unit, AppError> = error("not used")

    override suspend fun applyEdits(page: Page): Result<Page, AppError> {
        if (page.id == failOn) return Result.Failure(AppError.FileMissing)
        edited += page
        return Result.Success(page)
    }

    override suspend fun replacePage(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> =
        error("not used")

    override suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError> = error("not used")

    override suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError> {
        pages.removeAll { it.id == pageId }
        return Result.Success(Unit)
    }
}

private class FakeDocuments : DocumentRepository {
    val deleted = mutableListOf<String>()
    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> = emptyFlow()
    override fun observeDocument(id: String): Flow<Document?> = emptyFlow()
    override fun observeDocumentCount(): Flow<Int> = emptyFlow()
    override suspend fun getAllTitles(): Result<List<String>, AppError> = error("not used")
    override suspend fun createDocument(title: String, type: DocumentType, cardType: CardType?, folderId: String?): Result<Document, AppError> =
        error("not used")
    override suspend fun renameDocument(id: String, title: String): Result<Unit, AppError> = error("not used")
    override suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError> = error("not used")
    override suspend fun deleteDocument(id: String): Result<Unit, AppError> {
        deleted += id
        return Result.Success(Unit)
    }
}
