package com.synnera.admin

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
class SynneraAdminAppTest {

    @Test
    fun `admin app target identity and shared module linkage are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.synnera.admin", context.packageName)
        assertEquals("com.synnera.admin", BuildConfig.APPLICATION_ID)
        assertEquals(SynneraAppTarget.ADMIN.applicationId, BuildConfig.APPLICATION_ID)
        assertEquals("Synnera Admin", context.getString(R.string.app_name))
    }
}
