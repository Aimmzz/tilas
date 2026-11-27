package com.aimcode.tilas.core.domain.usecase.settings

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.SortOrder

public class SetSortOrderUseCase(private val repository: SettingsRepository) {
    public suspend operator fun invoke(value: SortOrder): Result<Unit, AppError> = repository.setSortOrder(value)
}
