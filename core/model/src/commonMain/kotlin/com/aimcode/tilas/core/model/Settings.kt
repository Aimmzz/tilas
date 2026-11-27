package com.aimcode.tilas.core.model

public enum class ThemeMode { SYSTEM, LIGHT, DARK }

public enum class AppLanguage { SYSTEM, INDONESIAN, ENGLISH }

public enum class PaperSize { A4, F4, LETTER, FIT_IMAGE }

public enum class Quality { SMALL, MEDIUM, ORIGINAL }

public enum class WatermarkStyle { DIAGONAL_CENTER, TILED }

public enum class SortOrder { DATE_DESC, NAME_ASC }

/**
 * Semua setelan yang disimpan (SPEC §6 "Settings"). Nilai default = default SPEC.
 * Status nyala/mati watermark sengaja TIDAK ada di sini: setiap export mulai dengan watermark mati.
 */
public data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val defaultPaper: PaperSize = PaperSize.A4,
    val defaultQuality: Quality = Quality.MEDIUM,
    val lastWatermarkText: String = "",
    val lastWatermarkOpacity: Float = DEFAULT_WATERMARK_OPACITY,
    val lastWatermarkStyle: WatermarkStyle = WatermarkStyle.DIAGONAL_CENTER,
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
) {
    public companion object {
        public const val DEFAULT_WATERMARK_OPACITY: Float = 0.25f
        public const val MIN_WATERMARK_OPACITY: Float = 0.10f
        public const val MAX_WATERMARK_OPACITY: Float = 0.60f
    }
}
