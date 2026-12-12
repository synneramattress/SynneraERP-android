package com.synnera.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transformLatest

const val DEFAULT_SEARCH_DEBOUNCE_MS: Long = 300L

/**
 * Pure coroutine-testable debounce operator for search query streams (default 300 ms).
 *
 * Waits [delayMillis] after the latest emission before forwarding it downstream,
 * cancelling any pending wait if a newer query arrives sooner.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun Flow<String>.debounceSearchQuery(
    delayMillis: Long = DEFAULT_SEARCH_DEBOUNCE_MS,
): Flow<String> = distinctUntilChanged().transformLatest { query ->
    if (delayMillis > 0L) {
        delay(delayMillis)
    }
    emit(query)
}

/**
 * Compose state helper that debounces [query] by [delayMillis] (default 300 ms)
 * before triggering list filtering or network searches.
 */
@Composable
fun rememberDebouncedSearchQuery(
    query: String,
    delayMillis: Long = DEFAULT_SEARCH_DEBOUNCE_MS,
): State<String> {
    val debouncedState = remember { mutableStateOf(query) }
    LaunchedEffect(query, delayMillis) {
        if (query != debouncedState.value) {
            if (delayMillis > 0L) {
                delay(delayMillis)
            }
            debouncedState.value = query
        }
    }
    return debouncedState
}
