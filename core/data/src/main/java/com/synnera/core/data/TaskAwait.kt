package com.synnera.core.data

import com.google.android.gms.tasks.Task
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

internal suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { completedTask ->
        val exception = completedTask.exception
        when {
            exception != null -> continuation.resumeWithException(exception)
            completedTask.isCanceled -> continuation.cancel()
            else -> continuation.resume(completedTask.result)
        }
    }
}
