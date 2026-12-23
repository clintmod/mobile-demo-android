package com.clintmod.mobiledemo.android

import java.time.Instant

/** Which build this is, from the values the pipeline passes to Gradle. */
data class BuildInfo(val version: String, val number: Int, val commit: String) {
    /** Only the pipeline passes a commit. */
    val isLocal get() = commit.isEmpty()

    /** The build number is the time of the build, in seconds since 1970. */
    val builtAt: Instant get() = Instant.ofEpochSecond(number.toLong())

    override fun toString() =
        if (isLocal) "Local build"
        else "Version: $version\nBuild number: $number\nBuilt at: $builtAt\nCommit: ${commit.take(7)}"
}
