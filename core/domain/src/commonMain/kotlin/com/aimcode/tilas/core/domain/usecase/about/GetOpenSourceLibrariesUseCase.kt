package com.aimcode.tilas.core.domain.usecase.about

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.LicenseRepository
import com.aimcode.tilas.core.model.OpenSourceLibrary

public class GetOpenSourceLibrariesUseCase(private val repository: LicenseRepository) {
    public suspend operator fun invoke(): Result<List<OpenSourceLibrary>, AppError> = repository.libraries()
}
