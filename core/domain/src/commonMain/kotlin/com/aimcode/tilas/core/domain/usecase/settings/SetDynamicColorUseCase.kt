package com.aimcode.tilas.core.domain.usecase.settings

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.SettingsRepository

public class SetDynamicColorUseCase(private val repository: SettingsRepository) {
    public suspend operator fun invoke(value: Boolean): Result<Unit, AppError> = repository.setDynamicColor(value)
}
