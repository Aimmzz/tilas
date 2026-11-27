package com.aimcode.tilas.core.domain.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkOptions
import kotlinx.coroutines.flow.Flow

public interface SettingsRepository {
    public val settings: Flow<UserSettings>

    public suspend fun setThemeMode(mode: ThemeMode): Result<Unit, AppError>
    public suspend fun setDynamicColor(enabled: Boolean): Result<Unit, AppError>
    public suspend fun setAppLanguage(language: AppLanguage): Result<Unit, AppError>
    public suspend fun setDefaultPaper(paper: PaperSize): Result<Unit, AppError>
    public suspend fun setDefaultQuality(quality: Quality): Result<Unit, AppError>
    public suspend fun setSortOrder(order: SortOrder): Result<Unit, AppError>

    /** Ingat teks, opacity, dan gaya watermark terakhir. Status nyala/mati sengaja tidak disimpan. */
    public suspend fun setLastWatermark(options: WatermarkOptions): Result<Unit, AppError>
}
