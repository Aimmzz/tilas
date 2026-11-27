package com.aimcode.tilas.core.domain.usecase.settings

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.PaperSize

public class SetDefaultPaperUseCase(private val repository: SettingsRepository) {
    public suspend operator fun invoke(value: PaperSize): Result<Unit, AppError> = repository.setDefaultPaper(value)
}
