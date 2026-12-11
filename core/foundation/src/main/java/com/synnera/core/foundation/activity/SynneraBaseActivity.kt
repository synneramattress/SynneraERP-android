package com.synnera.core.foundation.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.foundation.config.SynneraAppConfig
import com.synnera.core.foundation.state.SynneraFoundationViewModel
import com.synnera.core.foundation.ui.SynneraFoundationShell

/**
 * Reusable base Activity for all four independent Synnera applications.
 * Eliminates Activity/edge-to-edge/theme boilerplate across app targets.
 */
abstract class SynneraBaseActivity : ComponentActivity() {

    protected abstract fun provideAppConfig(): SynneraAppConfig

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val config = provideAppConfig()
        setContent {
            val viewModel: SynneraFoundationViewModel = viewModel {
                SynneraFoundationViewModel(initialConfig = config)
            }
            val snapshot by viewModel.uiState.collectAsStateWithLifecycle()
            SynneraTheme {
                SynneraFoundationShell(snapshot = snapshot)
            }
        }
    }
}
