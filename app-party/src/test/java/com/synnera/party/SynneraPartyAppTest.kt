package com.synnera.party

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
class SynneraPartyAppTest {

    @Test
    fun `party app target identity and shared module linkage are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.synnera.party", context.packageName)
        assertEquals("com.synnera.party", BuildConfig.APPLICATION_ID)
        assertEquals(SynneraAppTarget.PARTY.applicationId, BuildConfig.APPLICATION_ID)
        assertEquals("Synnera Party", context.getString(R.string.app_name))
    }
}
