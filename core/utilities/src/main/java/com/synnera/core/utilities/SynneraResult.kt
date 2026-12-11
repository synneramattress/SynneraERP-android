package com.synnera.core.utilities

/**
 * Type-safe domain error taxonomy shared across all Synnera Android applications.
 * Keeps data, backend, and validation errors strongly typed without exposing raw exceptions to UI.
 */
sealed interface SynneraError {
    val message: String

    data class Configuration(
        override val message: String,
    ) : SynneraError

    data class Validation(
        val field: String,
        override val message: String,
    ) : SynneraError

    data class Network(
        override val message: String,
        val isRetryable: Boolean = true,
    ) : SynneraError

    data class Unauthorized(
        override val message: String,
    ) : SynneraError

    data class Unexpected(
        override val message: String,
        val cause: Throwable? = null,
    ) : SynneraError
}

/**
 * Standard async operation wrapper for domain and repository boundaries.
 */
sealed interface SynneraResult<out T> {
    data object Loading : SynneraResult<Nothing>
    data class Success<T>(val data: T) : SynneraResult<T>
    data class Failure(val error: SynneraError) : SynneraResult<Nothing>
}

inline fun <T, R> SynneraResult<T>.map(transform: (T) -> R): SynneraResult<R> = when (this) {
    is SynneraResult.Loading -> SynneraResult.Loading
    is SynneraResult.Success -> SynneraResult.Success(transform(data))
    is SynneraResult.Failure -> this
}

fun <T> SynneraResult<T>.getOrNull(): T? = when (this) {
    is SynneraResult.Success -> data
    else -> null
}

inline fun <T> SynneraResult<T>.onSuccess(action: (T) -> Unit): SynneraResult<T> {
    if (this is SynneraResult.Success) action(data)
    return this
}

inline fun <T> SynneraResult<T>.onFailure(action: (SynneraError) -> Unit): SynneraResult<T> {
    if (this is SynneraResult.Failure) action(error)
    return this
}
