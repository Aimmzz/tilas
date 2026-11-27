package com.aimcode.tilas.core.model

import kotlin.time.Instant

public enum class DocumentType { DOCUMENT, IMAGE, CARD }

public enum class CardType { KTP, SIM, DEBIT_CREDIT, NPWP, OTHER }

public enum class PageFilter { ORIGINAL, GRAYSCALE, BLACK_WHITE, SHARP }

public data class Folder(
    val id: String,
    val name: String,
    val color: FolderColor,
    val createdAt: Instant,
    val documentCount: Int,
)

public data class Document(
    val id: String,
    val title: String,
    val type: DocumentType,
    val cardType: CardType?,
    val folderId: String?,
    val pageCount: Int,
    /** Path absolut thumbnail halaman pertama, `null` kalau dokumen belum punya halaman. */
    val coverThumbPath: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** Titik relatif terhadap gambar asli, nilai 0..1. */
public data class PointF(val x: Float, val y: Float)

/** Area crop empat sudut, relatif (0..1) terhadap gambar asli. */
public data class CropQuad(val tl: PointF, val tr: PointF, val br: PointF, val bl: PointF)

public data class Page(
    val id: String,
    val documentId: String,
    val index: Int,
    /** Path absolut. Hasil scanner, tidak pernah ditimpa. */
    val originalPath: String,
    /** Path absolut. Hasil filter + rotasi + crop. */
    val processedPath: String,
    /** Path absolut. Sisi panjang 256 px. */
    val thumbPath: String,
    val filter: PageFilter,
    /** 0, 90, 180, atau 270. */
    val rotation: Int,
    val crop: CropQuad?,
    val widthPx: Int,
    val heightPx: Int,
)
