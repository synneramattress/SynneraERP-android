package com.synnera.core.common

import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.SynneraVersionFormatter
import com.synnera.core.domain.dataOrNull
import com.synnera.core.domain.isError
import com.synnera.core.domain.isLoading
import com.synnera.core.domain.isSuccess
import com.synnera.core.domain.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SynneraCommonTest {

    @Test
    fun `formatVersionSummary formats version name and version code`() {
        assertEquals("v0.1.3 (3)", SynneraVersionFormatter.formatVersionSummary("0.1.3", 3))
    }

    @Test
    fun `SynneraEnvironment resolves test and main keys`() {
        assertEquals(SynneraEnvironment.TEST, SynneraEnvironment.fromKey("test"))
        assertEquals(SynneraEnvironment.TEST, SynneraEnvironment.fromKey("TEST"))
        assertEquals(SynneraEnvironment.MAIN, SynneraEnvironment.fromKey("main"))
        assertEquals(SynneraEnvironment.MAIN, SynneraEnvironment.fromKey("prod"))
    }

    @Test
    fun `SynneraResult represents Loading, Success, and Error states cleanly`() {
        val loading: SynneraResult<Int> = SynneraResult.Loading
        assertTrue(loading.isLoading)
        assertFalse(loading.isSuccess)
        assertNull(loading.dataOrNull())

        val success: SynneraResult<Int> = SynneraResult.Success(42)
        assertTrue(success.isSuccess)
        assertEquals(42, success.dataOrNull())
        assertEquals(SynneraResult.Success("42"), success.map { it.toString() })

        val error: SynneraResult<Int> = SynneraResult.Error(message = "Network unavailable")
        assertTrue(error.isError)
        assertNull(error.dataOrNull())
        assertEquals(error, error.map { it.toString() })
    }
}
