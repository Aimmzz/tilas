package com.aimcode.tilas.core.domain.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result

/** Export lengkap (PDF/JPG/PNG, watermark) dikerjakan di M6. */
public interface ExportRepository {
    /** Hapus hasil export sementara di `cacheDir/exports`. Dipanggil saat app start. */
    public suspend fun clearTemporaryExports(): Result<Unit, AppError>
}
