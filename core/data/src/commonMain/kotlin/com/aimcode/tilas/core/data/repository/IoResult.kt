package com.aimcode.tilas.core.data.repository

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.DispatcherProvider
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.common.runCatchingApp
import kotlinx.coroutines.withContext

/** Jalankan [block] di dispatcher I/O. Exception menjadi [AppError.Unknown], [Result.Failure] dari block diteruskan. */
internal suspend fun <T> DispatcherProvider.ioResult(block: suspend () -> Result<T, AppError>): Result<T, AppError> =
    withContext(io) {
        when (val outcome = runCatchingApp { block() }) {
            is Result.Success -> outcome.data
            is Result.Failure -> outcome
        }
    }

/** Seperti [ioResult] untuk block yang selalu sukses kalau tidak melempar exception. */
internal suspend fun <T> DispatcherProvider.io(block: suspend () -> T): Result<T, AppError> =
    ioResult { Result.Success(block()) }
