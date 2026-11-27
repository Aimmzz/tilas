package com.aimcode.tilas.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Enum disimpan sebagai `name`, waktu sebagai epoch millis. */
@Entity(tableName = "folders")
public data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val color: String,
    val createdAt: Long,
    val sortOrder: Int,
)

@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("folderId"), Index("updatedAt")],
)
public data class DocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String,
    val cardType: String?,
    val folderId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val lastExportPath: String?,
)

/** Path file disimpan relatif terhadap `filesDir` supaya tetap valid kalau lokasi sandbox berubah (iOS). */
@Entity(
    tableName = "pages",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("documentId", "pageIndex")],
)
public data class PageEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val pageIndex: Int,
    val originalPath: String,
    val processedPath: String,
    val thumbPath: String,
    val filter: String,
    val rotation: Int,
    val cropJson: String?,
    val widthPx: Int,
    val heightPx: Int,
)

public data class FolderWithCount(
    @Embedded val folder: FolderEntity,
    @ColumnInfo(name = "documentCount") val documentCount: Int,
)

public data class DocumentWithMeta(
    @Embedded val document: DocumentEntity,
    @ColumnInfo(name = "pageCount") val pageCount: Int,
    @ColumnInfo(name = "coverThumbPath") val coverThumbPath: String?,
)
