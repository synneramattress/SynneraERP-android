package com.synnera.party

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.synnera.core.data.SynneraFirebaseBackendReader
import com.synnera.core.designsystem.FoundationPlaceholderScreen
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val backendInfo = SynneraFirebaseBackendReader.readBackendInfo(this)
        val appInfo = SynneraAppInfo(
            appName = getString(R.string.app_name),
            applicationId = BuildConfig.APPLICATION_ID,
            environment = SynneraEnvironment.fromKey(BuildConfig.SYNNERA_ENV),
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
        )
        setContent {
            SynneraTheme {
                FoundationPlaceholderScreen(
                    appInfo = appInfo,
                    backendProjectId = backendInfo.projectId,
                )
            }
        }
    }
}
