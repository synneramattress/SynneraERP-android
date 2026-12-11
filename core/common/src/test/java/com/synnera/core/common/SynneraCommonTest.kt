package com.synnera.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class SynneraCommonTest {

    @Test
    fun `formatVersionSummary formats version name and version code`() {
        assertEquals("v0.1.0 (1)", SynneraVersionFormatter.formatVersionSummary("0.1.0", 1))
    }

    @Test
    fun `SynneraEnvironment resolves test and main keys`() {
        assertEquals(SynneraEnvironment.TEST, SynneraEnvironment.fromKey("test"))
        assertEquals(SynneraEnvironment.TEST, SynneraEnvironment.fromKey("TEST"))
        assertEquals(SynneraEnvironment.MAIN, SynneraEnvironment.fromKey("main"))
        assertEquals(SynneraEnvironment.MAIN, SynneraEnvironment.fromKey("prod"))
    }
}
