package com.clintmod.mobiledemo.android

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildInfoTest {
    @Test
    fun showsWhatThePipelinePassed() {
        val info = BuildInfo("1.2.3", 1790000000, "abcdef1234567890")
        assertEquals(Instant.parse("2026-09-21T14:13:20Z"), info.builtAt)
        assertTrue(info.toString().contains("Version: 1.2.3"))
        assertTrue(info.toString().endsWith("Commit: abcdef1"))
    }

    @Test
    fun aBuildWithoutACommitIsLocal() {
        assertEquals("Local build", BuildInfo("0.0.0", 1, "").toString())
    }
}
