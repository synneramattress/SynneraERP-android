package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.synnera.core.utilities.SynneraAppTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `preview host app name and target switcher work across all four Synnera apps`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Synnera", context.getString(R.string.app_name))

        val viewModel = PreviewHostViewModel()
        assertEquals(SynneraAppTarget.PARTY, viewModel.uiState.value.selectedTarget)
        assertEquals("com.synnera.party", viewModel.uiState.value.snapshot.appConfig.applicationId)

        viewModel.selectTarget(SynneraAppTarget.ADMIN)
        assertEquals("com.synnera.admin", viewModel.uiState.value.snapshot.appConfig.applicationId)

        viewModel.selectTarget(SynneraAppTarget.SALES)
        assertEquals("com.synnera.sales", viewModel.uiState.value.snapshot.appConfig.applicationId)

        viewModel.selectTarget(SynneraAppTarget.EMPLOYEE)
        assertEquals("com.synnera.employee", viewModel.uiState.value.snapshot.appConfig.applicationId)
        assertFalse(viewModel.uiState.value.snapshot.backendBoundaries.any { it.isConfigured })
    }
}
