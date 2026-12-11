package com.synnera.core.domain

/**
 * Shared one-way state and operation result type used across all Synnera applications.
 *
 * Lives in :core:domain (pure Kotlin/JVM) so domain use cases, repositories, data sources,
 * and UI ViewModels can all share the exact same Loading / Success / Error contract.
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
