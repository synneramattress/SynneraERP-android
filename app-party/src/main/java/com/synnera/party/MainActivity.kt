package com.synnera.party

import com.synnera.core.foundation.activity.SynneraBaseActivity
import com.synnera.core.foundation.config.SynneraAppConfig
import com.synnera.core.utilities.SynneraAppTarget

class MainActivity : SynneraBaseActivity() {
    override fun provideAppConfig(): SynneraAppConfig = SynneraAppConfig(
        target = SynneraAppTarget.PARTY,
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        isDebugBuild = BuildConfig.DEBUG,
    )
}
