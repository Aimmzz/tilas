package com.aimcode.tilas.core.model

public enum class ExportFormat { PDF, JPG, PNG }

public val ExportFormat.extension: String
    get() = when (this) {
        ExportFormat.PDF -> "pdf"
        ExportFormat.JPG -> "jpg"
        ExportFormat.PNG -> "png"
    }

public val ExportFormat.mimeType: String
    get() = when (this) {
        ExportFormat.PDF -> "application/pdf"
        ExportFormat.JPG -> "image/jpeg"
        ExportFormat.PNG -> "image/png"
    }

/** Format awal sheet export (SPEC §7.5): JPG untuk gambar, PDF untuk dokumen dan kartu. */
public fun DocumentType.defaultExportFormat(): ExportFormat = if (this == DocumentType.IMAGE) ExportFormat.JPG else ExportFormat.PDF

public enum class CardLayout { STACKED, SIDE_BY_SIDE }

/** Opacity 0.10–0.60 (default 0.25, lihat [UserSettings]). */
public data class WatermarkOptions(
    val text: String,
    val opacity: Float,
    val style: WatermarkStyle,
)

public data class ExportRequest(
    val documentId: String,
    val fileName: String,
    val format: ExportFormat,
    val paperSize: PaperSize,
    val quality: Quality,
    /** `null` = tanpa watermark (default setiap export). */
    val watermark: WatermarkOptions?,
    val cardLayout: CardLayout?,
)

/** Hasil export sementara di `cacheDir/exports` (path absolut), siap disimpan atau dibagikan. */
public data class ExportedFiles(val paths: List<String>, val format: ExportFormat)

/** Folder publik tempat hasil export disimpan: `Download/Tilas` (PDF) atau `Pictures/Tilas` (gambar). */
public enum class SaveLocation { DOWNLOADS, PICTURES }

public data class SavedExport(val location: SaveLocation, val uris: List<String>, val format: ExportFormat)
