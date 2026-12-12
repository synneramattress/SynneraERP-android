package com.synnera.party

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.synnera.core.auth.LoginViewModel
import com.synnera.core.auth.SessionViewModel
import com.synnera.core.common.AppLanguageController
import com.synnera.core.common.SynneraLocaleHelper
import com.synnera.core.data.FirestoreUserProfileRepository
import com.synnera.core.data.SynneraAuthRepository
import com.synnera.core.data.SynneraFirebaseBackendReader
import com.synnera.core.designsystem.component.SynneraLocalizedContent
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.party.feature.auth.ui.PartyAuthRoot

class MainActivity : ComponentActivity() {

    private val languageController by lazy {
        AppLanguageController.create(applicationContext)
    }

    private val authRepository by lazy {
        SynneraAuthRepository.create(applicationContext)
    }

    private val userProfileRepository by lazy {
        FirestoreUserProfileRepository.create(applicationContext)
    }

    private val sessionViewModel: SessionViewModel by lazy {
        ViewModelProvider(
            this,
            SessionViewModel.factory(
                appType = SynneraAppType.PARTY,
                authRepository = authRepository,
                userProfileRepository = userProfileRepository,
            ),
        )[SessionViewModel::class.java]
    }

    private val loginViewModel: LoginViewModel by lazy {
        ViewModelProvider(
            this,
            LoginViewModel.factory(
                authRepository = authRepository,
                onSignInSuccess = { user -> sessionViewModel.onSignedIn(user) },
            ),
        )[LoginViewModel::class.java]
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(SynneraLocaleHelper.wrapBaseContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val backendInfo = SynneraFirebaseBackendReader.readBackendInfo(this)
        setContent {
            val currentLanguage by languageController.language.collectAsStateWithLifecycle()
            val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
            val loginUiState by loginViewModel.uiState.collectAsStateWithLifecycle()

            SynneraLocalizedContent(language = currentLanguage) {
                val appInfo = SynneraAppInfo(
                    appName = stringResource(id = R.string.app_name),
                    applicationId = BuildConfig.APPLICATION_ID,
                    environment = SynneraEnvironment.fromKey(BuildConfig.SYNNERA_ENV),
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                )
                SynneraTheme {
                    PartyAuthRoot(
                        appInfo = appInfo,
                        backendProjectId = backendInfo.projectId,
                        sessionState = sessionState,
                        loginUiState = loginUiState,
                        onEmailChange = loginViewModel::onEmailChange,
                        onPasswordChange = loginViewModel::onPasswordChange,
                        onLoginClick = loginViewModel::onLoginClick,
                        onForgotPasswordClick = loginViewModel::onForgotPasswordClick,
                        onRetrySessionClick = sessionViewModel::retry,
                        onSignOutClick = {
                            sessionViewModel.signOut()
                            loginViewModel.clearSessionState()
                        },
                        onBackToLoginClick = {
                            sessionViewModel.dismissBlockedAndReturnToLogin()
                            loginViewModel.clearSessionState()
                        },
                        currentLanguage = currentLanguage,
                        onLanguageSelected = languageController::setLanguage,
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        sessionViewModel.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            sessionViewModel.onAppBackgrounded()
        }
    }
}
