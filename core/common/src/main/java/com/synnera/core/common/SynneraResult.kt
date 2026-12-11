package com.synnera.core.common

/**
 * Shared one-way state and operation result type used across all Synnera applications.
 *
 * Represents loading, successful data, or an error in a single consistent structure so
 * features do not invent duplicate result or loading wrappers.
 */
sealed interface SynneraResult<out T> {

    data object Loading : SynneraResult<Nothing>

    data class Success<out T>(val data: T) : SynneraResult<T>

    data class Error(
        val message: String? = null,
        val cause: Throwable? = null,
    ) : SynneraResult<Nothing>
}

val <T> SynneraResult<T>.isLoading: Boolean
    get() = this is SynneraResult.Loading

val <T> SynneraResult<T>.isSuccess: Boolean
    get() = this is SynneraResult.Success

val <T> SynneraResult<T>.isError: Boolean
    get() = this is SynneraResult.Error

fun <T> SynneraResult<T>.dataOrNull(): T? =
    (this as? SynneraResult.Success)?.data

inline fun <T, R> SynneraResult<T>.map(transform: (T) -> R): SynneraResult<R> = when (this) {
    is SynneraResult.Loading -> SynneraResult.Loading
    is SynneraResult.Success -> SynneraResult.Success(transform(data))
    is SynneraResult.Error -> this
}
