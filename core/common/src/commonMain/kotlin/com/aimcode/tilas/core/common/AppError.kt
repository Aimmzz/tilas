package com.aimcode.tilas.core.common

import kotlin.coroutines.cancellation.CancellationException

public sealed interface AppError {
    public data object StorageFull : AppError
    public data object ScannerUnavailable : AppError
    public data object ScanCancelled : AppError
    public data object FileMissing : AppError

    /** Butuh izin runtime (Android 8–9: tulis ke penyimpanan bersama) sebelum operasi bisa diulang. */
    public data object PermissionRequired : AppError

    /** Tidak ada app yang bisa membuka file. */
    public data object NoAppToOpen : AppError
    public data class Unknown(val cause: Throwable? = null) : AppError
}

/**
 * Menjalankan [block] dan membungkus exception jadi [AppError.Unknown].
 * `CancellationException` selalu dilempar ulang supaya pembatalan coroutine tetap jalan.
 */
public suspend inline fun <T> runCatchingApp(block: () -> T): Result<T, AppError> = try {
    Result.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.Failure(AppError.Unknown(e))
}
