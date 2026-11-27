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
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class CreateDocumentFromScanUseCaseTest {

    private val now = Instant.parse("2026-11-26T09:33:00Z")
    private val documents = RecordingDocumentRepository(now)
    private val pages = RecordingPageRepository()
    private val useCase = CreateDocumentFromScanUseCase(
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
    )

    private fun request(
        type: DocumentType = DocumentType.DOCUMENT,
        cardType: CardType? = null,
        uris: List<String> = listOf("content://a", "content://b"),
    ) = ScanImport(type, cardType, folderId = "f1", sourceUris = uris, language = AppLanguage.INDONESIAN)

    @Test
    fun createsDocumentWithDefaultTitleAndPages() = runTest {
        val result = useCase(request())

        val document = assertIs<Result.Success<Document>>(result).data
        assertEquals("Scan 26 Nov 2026 16.33", document.title)
        assertEquals("f1", document.folderId)
        assertEquals(2, document.pageCount)
        assertEquals("thumb-content://a", document.coverThumbPath)
        assertEquals(listOf("content://a", "content://b"), pages.imported[document.id])
    }

    @Test
    fun cardUsesCardTypeInTitle() = runTest {
        val document = assertIs<Result.Success<Document>>(useCase(request(DocumentType.CARD, CardType.KTP))).data
        assertEquals("KTP 26 Nov 2026 16.33", document.title)
        assertEquals(CardType.KTP, document.cardType)
    }

    @Test
    fun cardSidesWithinToleranceAreAutoCropped() = runTest {
        pages.size = 1600 to 1000
        useCase(request(DocumentType.CARD, CardType.KTP))
        assertEquals(2, pages.edited.size)
        assertTrue(pages.edited.all { it.crop != null })
    }

    @Test
    fun cardSidesOutOfToleranceWaitForManualCrop() = runTest {
        pages.size = 1000 to 1000
        useCase(request(DocumentType.CARD, CardType.KTP))
        assertTrue(pages.edited.isEmpty())
    }

    @Test
    fun documentsAreNeverAutoCropped() = runTest {
        pages.size = 1600 to 1000
        useCase(request(DocumentType.DOCUMENT))
        assertTrue(pages.edited.isEmpty())
    }

    @Test
    fun cardTypeIgnoredForNonCardDocuments() = runTest {
        val document = assertIs<Result.Success<Document>>(useCase(request(DocumentType.IMAGE, CardType.SIM))).data
        assertNull(document.cardType)
        assertEquals("Scan 26 Nov 2026 16.33", document.title)
    }

    @Test
    fun emptySelectionIsCancelled() = runTest {
        assertEquals(Result.Failure(AppError.ScanCancelled), useCase(request(uris = emptyList())))
        assertTrue(documents.created.isEmpty())
    }

    @Test
    fun importFailureDeletesCreatedDocument() = runTest {
        pages.failWith = AppError.FileMissing

        assertEquals(Result.Failure(AppError.FileMissing), useCase(request()))
        assertEquals(documents.created.map { it.id }, documents.deleted)
    }

    @Test
    fun storageFullOnCreateStopsBeforeImport() = runTest {
        documents.createFailure = AppError.StorageFull

        assertEquals(Result.Failure(AppError.StorageFull), useCase(request()))
        assertTrue(pages.imported.isEmpty())
    }
}

private class RecordingDocumentRepository(private val now: Instant) : DocumentRepository {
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
        val document = Document(
            id = "d${created.size + 1}",
            title = title,
            type = type,
            cardType = cardType,
            folderId = folderId,
            pageCount = 0,
            coverThumbPath = null,
            createdAt = now,
            updatedAt = now,
        )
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

private class RecordingPageRepository : PageRepository {
    val imported = mutableMapOf<String, List<String>>()
    val edited = mutableListOf<Page>()
    var failWith: AppError? = null
    var size = 100 to 200

    override fun observePages(documentId: String): Flow<List<Page>> = emptyFlow()
    override suspend fun getPages(documentId: String): Result<List<Page>, AppError> = error("not used")
    override suspend fun addPages(documentId: String, pages: List<Page>): Result<Unit, AppError> = error("not used")

    override suspend fun importPages(documentId: String, sourceUris: List<String>): Result<List<Page>, AppError> {
        failWith?.let { return Result.Failure(it) }
        imported[documentId] = sourceUris
        return Result.Success(
            sourceUris.mapIndexed { index, uri ->
                Page(
                    id = "p$index",
                    documentId = documentId,
                    index = index,
                    originalPath = "orig-$uri",
                    processedPath = "proc-$uri",
                    thumbPath = "thumb-$uri",
                    filter = PageFilter.ORIGINAL,
                    rotation = 0,
                    crop = null,
                    widthPx = size.first,
                    heightPx = size.second,
                )
            },
        )
    }

    override suspend fun updatePage(page: Page): Result<Unit, AppError> = error("not used")
    override suspend fun applyEdits(page: Page): Result<Page, AppError> {
        edited += page
        return Result.Success(page)
    }
    override suspend fun replacePage(documentId: String, pageId: String, sourceUri: String): Result<Page, AppError> =
        error("not used")
    override suspend fun reorderPages(documentId: String, orderedIds: List<String>): Result<Unit, AppError> = error("not used")
    override suspend fun deletePage(documentId: String, pageId: String): Result<Unit, AppError> = error("not used")
}
