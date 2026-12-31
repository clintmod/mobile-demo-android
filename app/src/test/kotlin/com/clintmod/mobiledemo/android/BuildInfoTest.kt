package com.clintmod.mobiledemo.android

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BuildInfoTest {
    @Test
    fun showsWhatThePipelinePassed() {
        val info = BuildInfo("1.2.3", 1790000000, "abcdef1234567890")
        assertEquals(Instant.parse("2026-09-21T14:13:20Z"), info.builtAt)
        assertEquals(
            "Version: 1.2.3\nBuild number: 1790000000\nBuilt at: 2026-09-21T14:13:20Z\nCommit: abcdef1",
            info.toString()
        )
    }

    @Test
    fun aBuildWithoutACommitIsLocal() {
        assertEquals("Local build", BuildInfo("0.0.0", 1, "").toString())
    }

    @Test
    fun aBuildNumberThatIsNotATimeHasNoBuildTime() {
        for (number in listOf(-1, 0, 1, 20260921)) {
            assertNull("$number", BuildInfo("1.2.3", number, "abcdef1").builtAt)
        }
        assertEquals(
            "Version: 1.2.3\nBuild number: 1\nBuilt at: unknown\nCommit: abcdef1",
            BuildInfo("1.2.3", 1, "abcdef1234567890").toString()
        )
    }

    @Test
    fun theLargestBuildNumberIsStillATime() {
        assertEquals(Instant.parse("2038-01-19T03:14:07Z"), BuildInfo("1.2.3", Int.MAX_VALUE, "abcdef1").builtAt)
    }

    @Test
    fun aCommitShorterThanSevenLettersIsShownWhole() {
        assertEquals("Commit: abc", BuildInfo("1.2.3", 1790000000, "abc").toString().lines().last())
    }
}
