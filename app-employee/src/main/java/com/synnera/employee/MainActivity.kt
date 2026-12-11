package com.synnera.employee

import com.synnera.core.foundation.activity.SynneraBaseActivity
import com.synnera.core.foundation.config.SynneraAppConfig
import com.synnera.core.utilities.SynneraAppTarget

class MainActivity : SynneraBaseActivity() {
    override fun provideAppConfig(): SynneraAppConfig = SynneraAppConfig(
        target = SynneraAppTarget.EMPLOYEE,
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        isDebugBuild = BuildConfig.DEBUG,
    )
}
