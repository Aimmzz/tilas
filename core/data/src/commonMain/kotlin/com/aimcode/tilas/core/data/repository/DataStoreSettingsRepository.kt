package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.common.runCatchingApp
import com.aimcode.tilas.core.datastore.SettingsDataSource
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

internal class DataStoreSettingsRepository(
    private val dataSource: SettingsDataSource,
    private val dispatchers: DispatcherProvider,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataSource.settings.flowOn(dispatchers.io)

    override suspend fun setThemeMode(mode: ThemeMode) = write { dataSource.setThemeMode(mode) }

    override suspend fun setDynamicColor(enabled: Boolean) = write { dataSource.setDynamicColor(enabled) }

    override suspend fun setAppLanguage(language: AppLanguage) = write { dataSource.setAppLanguage(language) }

    override suspend fun setDefaultPaper(paper: PaperSize) = write { dataSource.setDefaultPaper(paper) }

    override suspend fun setDefaultQuality(quality: Quality) = write { dataSource.setDefaultQuality(quality) }

    override suspend fun setSortOrder(order: SortOrder) = write { dataSource.setSortOrder(order) }

    override suspend fun setLastWatermark(options: WatermarkOptions) =
        write { dataSource.setLastWatermark(options.text, options.opacity, options.style) }

    private suspend fun write(block: suspend () -> Unit): Result<Unit, AppError> =
        withContext(dispatchers.io) { runCatchingApp { block() } }
}
