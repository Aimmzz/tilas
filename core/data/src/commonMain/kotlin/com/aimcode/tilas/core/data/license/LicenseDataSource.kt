package com.aimcode.tilas.core.data.license

/**
 * Sumber JSON AboutLibraries dari platform. Android: `R.raw.aboutlibraries` (dibuat plugin saat build).
 * `null` = belum tersedia (iOS sementara).
 */
public fun interface LicenseDataSource {
    public suspend fun readJson(): String?
}
