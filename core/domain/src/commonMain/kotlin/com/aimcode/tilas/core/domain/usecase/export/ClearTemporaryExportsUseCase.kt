package com.aimcode.tilas.core.domain.usecase.export

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.ExportRepository

public class ClearTemporaryExportsUseCase(private val exports: ExportRepository) {
    public suspend operator fun invoke(): Result<Unit, AppError> = exports.clearTemporaryExports()
}
