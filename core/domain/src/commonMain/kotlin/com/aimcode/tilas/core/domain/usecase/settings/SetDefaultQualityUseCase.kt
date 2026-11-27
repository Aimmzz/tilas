package com.aimcode.tilas.core.domain.usecase.settings

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.Quality

public class SetDefaultQualityUseCase(private val repository: SettingsRepository) {
    public suspend operator fun invoke(value: Quality): Result<Unit, AppError> = repository.setDefaultQuality(value)
}
