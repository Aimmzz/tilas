package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.data.license.AboutLibrariesParser
import com.aimcode.tilas.core.data.license.LicenseDataSource
import com.aimcode.tilas.core.domain.repository.LicenseRepository
import com.aimcode.tilas.core.model.OpenSourceLibrary

internal class AboutLibrariesLicenseRepository(
    private val source: LicenseDataSource,
    private val dispatchers: DispatcherProvider,
) : LicenseRepository {
    override suspend fun libraries(): Result<List<OpenSourceLibrary>, AppError> = dispatchers.io {
        source.readJson()?.let(AboutLibrariesParser::parse).orEmpty()
    }
}
