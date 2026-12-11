package com.synnera.employee

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.synnera.core.utilities.SynneraAppTarget
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SynneraEmployeeAppTest {

    @Test
    fun `employee app target identity and shared module linkage are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.synnera.employee", context.packageName)
        assertEquals("com.synnera.employee", BuildConfig.APPLICATION_ID)
        assertEquals(SynneraAppTarget.EMPLOYEE.applicationId, BuildConfig.APPLICATION_ID)
        assertEquals("Synnera Employee", context.getString(R.string.app_name))
    }
}
