package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

class GenerateDefaultTitleUseCaseTest {

    private val now = Instant.parse("2026-11-26T09:33:00Z") // 16.33 WIB
    private val clock = object : Clock {
        override fun now(): Instant = now
    }

    private fun useCase(titles: Result<List<String>, AppError>) = GenerateDefaultTitleUseCase(
        documents = FakeDocumentRepository(titles),
        clock = clock,
        timeZone = { TimeZone.of("Asia/Jakarta") },
    )

    @Test
    fun usesLocalTimeAndLanguage() = runTest {
        assertEquals(
            Result.Success("Scan 26 Nov 2026 16.33"),
            useCase(Result.Success(emptyList()))(AppLanguage.INDONESIAN),
        )
        assertEquals(
            Result.Success("Debit-Credit 26 Nov 2026 16.33"),
            useCase(Result.Success(emptyList()))(AppLanguage.ENGLISH, CardType.DEBIT_CREDIT),
        )
    }

    @Test
    fun addsSuffixWhenTitleExists() = runTest {
        val existing = listOf("KTP 26 Nov 2026 16.33", "KTP 26 Nov 2026 16.33 (2)")
        assertEquals(
            Result.Success("KTP 26 Nov 2026 16.33 (3)"),
            useCase(Result.Success(existing))(AppLanguage.INDONESIAN, CardType.KTP),
        )
    }

    @Test
    fun propagatesRepositoryFailure() = runTest {
        assertEquals(Result.Failure(AppError.StorageFull), useCase(Result.Failure(AppError.StorageFull))(AppLanguage.ENGLISH))
    }
}

private class FakeDocumentRepository(private val titles: Result<List<String>, AppError>) : DocumentRepository {
    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> = emptyFlow()
    override fun observeDocument(id: String): Flow<Document?> = emptyFlow()
    override fun observeDocumentCount(): Flow<Int> = emptyFlow()
    override suspend fun getAllTitles(): Result<List<String>, AppError> = titles
    override suspend fun createDocument(
        title: String,
        type: DocumentType,
        cardType: CardType?,
        folderId: String?,
    ): Result<Document, AppError> = error("not used")
    override suspend fun renameDocument(id: String, title: String): Result<Unit, AppError> = error("not used")
    override suspend fun moveDocument(id: String, folderId: String?): Result<Unit, AppError> = error("not used")
    override suspend fun deleteDocument(id: String): Result<Unit, AppError> = error("not used")
}
