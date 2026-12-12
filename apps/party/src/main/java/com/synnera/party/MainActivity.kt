package com.synnera.party

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.synnera.core.auth.LoginViewModel
import com.synnera.core.data.SynneraAuthRepository
import com.synnera.core.data.SynneraFirebaseBackendReader
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.party.feature.auth.ui.PartyAuthRoot

class MainActivity : ComponentActivity() {

    private val authRepository by lazy {
        SynneraAuthRepository.create(applicationContext)
    }

    private val loginViewModel: LoginViewModel by lazy {
        ViewModelProvider(
            this,
            LoginViewModel.factory(authRepository),
        )[LoginViewModel::class.java]
    }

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
            val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()
            SynneraTheme {
                PartyAuthRoot(
                    appInfo = appInfo,
                    backendProjectId = backendInfo.projectId,
                    uiState = uiState,
                    onEmailChange = loginViewModel::onEmailChange,
                    onPasswordChange = loginViewModel::onPasswordChange,
                    onLoginClick = loginViewModel::onLoginClick,
                    onForgotPasswordClick = loginViewModel::onForgotPasswordClick,
                    onSignOutClick = loginViewModel::signOut,
                )
            }
        }
    }
}
