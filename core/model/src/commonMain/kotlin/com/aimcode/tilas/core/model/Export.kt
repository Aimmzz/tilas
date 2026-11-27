package com.aimcode.tilas.core.model

public enum class ExportFormat { PDF, JPG, PNG }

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
