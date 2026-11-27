package com.aimcode.tilas.feature.documents

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

internal val T0: Instant = Instant.parse("2026-11-26T09:33:00Z")

internal fun doc(id: String, title: String, folderId: String? = null, updatedAtSec: Long = 0) = Document(
    id = id,
    title = title,
    type = DocumentType.DOCUMENT,
    cardType = null,
    folderId = folderId,
    pageCount = 1,
    coverThumbPath = null,
    createdAt = T0,
    updatedAt = Instant.fromEpochSeconds(T0.epochSeconds + updatedAtSec),
)

/** Meniru query DAO: cari judul/nama folder (tidak peka huruf), filter folder, urutan. */
internal class FakeDocumentRepository(private val folders: FakeFolderRepository) : DocumentRepository {
    val documents = MutableStateFlow<List<Document>>(emptyList())
    val queries = mutableListOf<String>()
    var fail = false

    override fun observeDocuments(query: String, folderId: String?, sortOrder: SortOrder): Flow<List<Document>> {
        queries += query
        return combine(documents, folders.folders) { docs, allFolders ->
            val names = allFolders.associate { it.id to it.name }
            docs.filter { folderId == null || it.folderId == folderId }
                .filter {
                    query.isEmpty() ||
                        it.title.contains(query, ignoreCase = true) ||
                        names[it.folderId]?.contains(query, ignoreCase = true) == true
                }
                .let { list ->
                    if (sortOrder == SortOrder.NAME_ASC) list.sortedBy { it.title.lowercase() } else list.sortedByDescending { it.updatedAt }
                }
        }
    }

    override fun observeDocument(id: String): Flow<Document?> = documents.map { list -> list.firstOrNull { it.id == id } }
    override fun observeDocumentCount(): Flow<Int> = documents.map { it.size }
    override suspend fun getAllTitles(): Result<List<String>, AppError> = Result.Success(documents.value.map { it.title })

    override suspend fun createDocument(
        title: String,
        type: DocumentType,
        cardType: CardType?,
        folderId: String?,
    ): Result<Document, AppError> = error("not used")

    override suspend fun renameDocument(id: String, title: String) = change { list ->
        list.map { if (it.id == id) it.copy(title = title) else it }
    }

    override suspend fun moveDocument(id: String, folderId: String?) = change { list ->
        list.map { if (it.id == id) it.copy(folderId = folderId) else it }
    }

    override suspend fun deleteDocument(id: String) = change { list -> list.filterNot { it.id == id } }

    private fun change(transform: (List<Document>) -> List<Document>): Result<Unit, AppError> {
        if (fail) return Result.Failure(AppError.Unknown())
        documents.update(transform)
        return Result.Success(Unit)
    }
}

internal class FakeFolderRepository : FolderRepository {
    val folders = MutableStateFlow<List<Folder>>(emptyList())
    private var nextId = 1

    override fun observeFolders(): Flow<List<Folder>> = folders

    override suspend fun createFolder(name: String, color: FolderColor): Result<Folder, AppError> {
        val folder = Folder("new${nextId++}", name, color, T0, documentCount = 0)
        folders.update { it + folder }
        return Result.Success(folder)
    }

    override suspend fun renameFolder(id: String, name: String) = change { f -> if (f.id == id) f.copy(name = name) else f }

    override suspend fun setFolderColor(id: String, color: FolderColor) = change { f -> if (f.id == id) f.copy(color = color) else f }

    override suspend fun deleteFolder(id: String): Result<Unit, AppError> {
        folders.update { list -> list.filterNot { it.id == id } }
        return Result.Success(Unit)
    }

    private fun change(transform: (Folder) -> Folder): Result<Unit, AppError> {
        folders.update { list -> list.map(transform) }
        return Result.Success(Unit)
    }
}

internal class FakeSettingsRepository : SettingsRepository {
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
