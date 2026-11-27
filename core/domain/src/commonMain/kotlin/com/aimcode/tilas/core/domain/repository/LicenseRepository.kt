package com.aimcode.tilas.core.domain.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.model.OpenSourceLibrary

public interface LicenseRepository {
    /** Library yang dibundel app, urut nama. Kosong kalau platform belum menyediakan datanya. */
    public suspend fun libraries(): Result<List<OpenSourceLibrary>, AppError>
}
