package com.aimcode.tilas.core.domain.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.ExportFormat
import com.aimcode.tilas.core.model.ExportRequest
import com.aimcode.tilas.core.model.ExportedFiles
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SavedExport

/** Export dokumen (SPEC §7.5). Watermark hanya digambar di hasil export, tidak pernah di file halaman. */
public interface ExportRepository {
    /** Hapus hasil export sementara di `cacheDir/exports`. Dipanggil saat app start. */
    public suspend fun clearTemporaryExports(): Result<Unit, AppError>

    /**
     * Perkiraan ukuran hasil untuk tiap preset: halaman pertama di-encode × jumlah halaman (+2% untuk PDF). Kartu
     * ([cardLayout] tidak `null`): lembar kartu di-render penuh.
     */
    public suspend fun estimateSizes(
        documentId: String,
        format: ExportFormat,
        cardLayout: CardLayout?,
    ): Result<Map<Quality, Long>, AppError>

    /**
     * Tulis hasil export ke `cacheDir/exports`: satu PDF, atau satu gambar per halaman (`Nama (1).jpg`, ...).
     * Kalau [ExportRequest.cardLayout] diisi: satu lembar A4 berisi semua sisi kartu ukuran asli (PDF satu halaman
     * atau satu gambar).
     */
    public suspend fun export(request: ExportRequest): Result<ExportedFiles, AppError>

    /** Salin ke `Download/Tilas` (PDF) atau `Pictures/Tilas` (gambar). [AppError.PermissionRequired] kalau perlu izin dulu. */
    public suspend fun save(files: ExportedFiles): Result<SavedExport, AppError>

    /** Buka share sheet sistem. */
    public suspend fun share(files: ExportedFiles): Result<Unit, AppError>

    /** Buka file tersimpan (file pertama untuk export gambar). [AppError.NoAppToOpen] kalau tidak ada app. */
    public suspend fun open(saved: SavedExport): Result<Unit, AppError>
}
