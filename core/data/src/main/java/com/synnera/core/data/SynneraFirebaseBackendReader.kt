package com.synnera.core.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.synnera.core.domain.SynneraBackendInfo

/**
 * Reads the connected Firebase project ID from the initialised FirebaseApp and returns it
 * as a plain pure-Kotlin SynneraBackendInfo model. All Firebase SDK access stays inside :core:data.
 */
object SynneraFirebaseBackendReader {

    fun readBackendInfo(context: Context): SynneraBackendInfo {
        val firebaseApp = FirebaseApp.getApps(context).firstOrNull()
            ?: FirebaseApp.initializeApp(context)
        val projectId = firebaseApp?.options?.projectId?.takeIf { it.isNotBlank() }
        return SynneraBackendInfo(projectId = projectId)
    }
}
