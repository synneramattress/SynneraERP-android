package com.synnera.employee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.synnera.core.common.FoundationPlaceholderScreen
import com.synnera.core.common.SynneraAppInfo
import com.synnera.core.common.SynneraEnvironment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appInfo = SynneraAppInfo(
            appName = getString(R.string.app_name),
            applicationId = BuildConfig.APPLICATION_ID,
            environment = SynneraEnvironment.fromKey(BuildConfig.SYNNERA_ENV),
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
        )
        setContent {
            FoundationPlaceholderScreen(appInfo = appInfo)
        }
    }
}
