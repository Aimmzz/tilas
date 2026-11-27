package com.aimcode.tilas.core.common

/** Hasil operasi yang bisa gagal dengan error yang diketahui (SPEC §5). */
public sealed interface Result<out T, out E> {
    public data class Success<out T>(val data: T) : Result<T, Nothing>
    public data class Failure<out E>(val error: E) : Result<Nothing, E>
}

public inline fun <T, E, R> Result<T, E>.map(transform: (T) -> R): Result<R, E> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Failure -> this
}

public inline fun <T, E> Result<T, E>.onSuccess(action: (T) -> Unit): Result<T, E> {
    if (this is Result.Success) action(data)
    return this
}

public inline fun <T, E> Result<T, E>.onFailure(action: (E) -> Unit): Result<T, E> {
    if (this is Result.Failure) action(error)
    return this
}

public fun <T> T.asSuccess(): Result<T, Nothing> = Result.Success(this)
