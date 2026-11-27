package com.aimcode.tilas.feature.documents.preview

import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.feature.documents.folders.FoldersUiState
import com.aimcode.tilas.feature.documents.home.HomeUiState
import kotlin.time.Instant

/** Data contoh untuk `@Preview` (tidak dipakai di runtime). */
internal object PreviewData {
    private val now = Instant.parse("2026-11-26T09:33:00Z")

    val folders = listOf(
        Folder("f1", "Kantor", FolderColor.PRIMARY, now, documentCount = 6),
        Folder("f2", "KTP & Kartu", FolderColor.TERTIARY, now, documentCount = 3),
        Folder("f3", "Kuliah", FolderColor.EMERALD, now, documentCount = 9),
        Folder("f4", "Pribadi", FolderColor.SECONDARY, now, documentCount = 0),
    )

    val documents = listOf(
        document("d1", "Scan 26 Nov 2026 16.33", pages = 3, folderId = "f1"),
        document("d2", "KTP Aim (depan-belakang)", pages = 2, folderId = "f2", type = DocumentType.CARD),
        document("d3", "Transkrip nilai semester 7 — Universitas Contoh", pages = 2, folderId = "f3"),
        document("d4", "Kuitansi servis motor", pages = 1, folderId = null),
    )

    val homeState = HomeUiState(
        isLoading = false,
        totalCount = 24,
        folders = folders,
        documents = documents,
    )

    val foldersState = FoldersUiState(isLoading = false, folders = folders)

    private fun document(
        id: String,
        title: String,
        pages: Int,
        folderId: String?,
        type: DocumentType = DocumentType.DOCUMENT,
    ) = Document(
        id = id,
        title = title,
        type = type,
        cardType = if (type == DocumentType.CARD) CardType.KTP else null,
        folderId = folderId,
        pageCount = pages,
        coverThumbPath = null,
        createdAt = now,
        updatedAt = now,
    )
}
