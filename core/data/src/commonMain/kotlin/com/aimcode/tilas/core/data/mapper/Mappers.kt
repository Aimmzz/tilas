package com.aimcode.tilas.core.data.mapper

import com.aimcode.tilas.core.database.entity.DocumentEntity
import com.aimcode.tilas.core.database.entity.DocumentWithMeta
import com.aimcode.tilas.core.database.entity.FolderEntity
import com.aimcode.tilas.core.database.entity.FolderWithCount
import com.aimcode.tilas.core.database.entity.PageEntity
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF
import com.aimcode.tilas.core.storage.FileStore
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath
import kotlin.time.Instant

// Nilai enum yang tidak dikenal (mis. data dari versi app lain) jatuh ke default, bukan crash.
internal inline fun <reified E : Enum<E>> enumOrDefault(name: String?, default: E): E =
    enumValues<E>().firstOrNull { it.name == name } ?: default

internal fun FolderWithCount.toModel(): Folder = Folder(
    id = folder.id,
    name = folder.name,
    color = enumOrDefault(folder.color, FolderColor.PRIMARY),
    createdAt = Instant.fromEpochMilliseconds(folder.createdAt),
    documentCount = documentCount,
)

internal fun FolderEntity.toModel(documentCount: Int): Folder = FolderWithCount(this, documentCount).toModel()

internal fun DocumentWithMeta.toModel(fileStore: FileStore): Document = document.toModel(
    pageCount = pageCount,
    coverThumbPath = coverThumbPath?.let { fileStore.resolve(it).toString() },
)

internal fun DocumentEntity.toModel(pageCount: Int, coverThumbPath: String?): Document = Document(
    id = id,
    title = title,
    type = enumOrDefault(type, DocumentType.DOCUMENT),
    cardType = cardType?.let { enumOrDefault(it, CardType.OTHER) },
    folderId = folderId,
    pageCount = pageCount,
    coverThumbPath = coverThumbPath,
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    updatedAt = Instant.fromEpochMilliseconds(updatedAt),
)

internal fun PageEntity.toModel(fileStore: FileStore): Page = Page(
    id = id,
    documentId = documentId,
    index = pageIndex,
    originalPath = fileStore.resolve(originalPath).toString(),
    processedPath = fileStore.resolve(processedPath).toString(),
    thumbPath = fileStore.resolve(thumbPath).toString(),
    filter = enumOrDefault(filter, PageFilter.ORIGINAL),
    rotation = rotation,
    crop = CropJson.decode(cropJson),
    widthPx = widthPx,
    heightPx = heightPx,
)

/** Path absolut di model diubah jadi relatif terhadap `filesDir` untuk disimpan. */
internal fun Page.toEntity(fileStore: FileStore, index: Int = this.index): PageEntity = PageEntity(
    id = id,
    documentId = documentId,
    pageIndex = index,
    originalPath = fileStore.toRelative(originalPath.toPath()),
    processedPath = fileStore.toRelative(processedPath.toPath()),
    thumbPath = fileStore.toRelative(thumbPath.toPath()),
    filter = filter.name,
    rotation = rotation,
    cropJson = CropJson.encode(crop),
    widthPx = widthPx,
    heightPx = heightPx,
)

internal object CropJson {
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class PointDto(val x: Float, val y: Float)

    @Serializable
    private data class CropDto(val tl: PointDto, val tr: PointDto, val br: PointDto, val bl: PointDto)

    fun encode(crop: CropQuad?): String? = crop?.let {
        json.encodeToString(CropDto.serializer(), CropDto(it.tl.dto(), it.tr.dto(), it.br.dto(), it.bl.dto()))
    }

    /** JSON rusak dianggap tanpa crop. */
    fun decode(value: String?): CropQuad? {
        if (value.isNullOrBlank()) return null
        val dto = try {
            json.decodeFromString(CropDto.serializer(), value)
        } catch (_: SerializationException) {
            return null
        } catch (_: IllegalArgumentException) {
            return null
        }
        return CropQuad(dto.tl.model(), dto.tr.model(), dto.br.model(), dto.bl.model())
    }

    private fun PointF.dto() = PointDto(x, y)
    private fun PointDto.model() = PointF(x, y)
}
