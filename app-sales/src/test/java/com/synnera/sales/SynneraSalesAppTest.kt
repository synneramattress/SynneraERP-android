package com.synnera.sales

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
class SynneraSalesAppTest {

    @Test
    fun `sales app target identity and shared module linkage are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.synnera.sales", context.packageName)
        assertEquals("com.synnera.sales", BuildConfig.APPLICATION_ID)
        assertEquals(SynneraAppTarget.SALES.applicationId, BuildConfig.APPLICATION_ID)
        assertEquals("Synnera Sales", context.getString(R.string.app_name))
    }
}
