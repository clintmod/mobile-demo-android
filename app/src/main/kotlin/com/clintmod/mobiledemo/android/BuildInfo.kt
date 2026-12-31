package com.clintmod.mobiledemo.android

import java.time.Instant

/** Which build this is, from the values the pipeline passes to Gradle. */
data class BuildInfo(val version: String, val number: Int, val commit: String) {
    /** Only the pipeline passes a commit. */
    val isLocal get() = commit.isEmpty()

    /**
     * The pipeline's build number is the time of the build, in seconds since 1970. A small one, like
     * the 1 that Gradle uses when it isn't given any, is only a number, so there's no time to show.
     */
    val builtAt: Instant?
        get() = if (number < FIRST_TIMESTAMP) null else Instant.ofEpochSecond(number.toLong())

    override fun toString() =
        if (isLocal) "Local build"
        else "Version: $version\nBuild number: $number\nBuilt at: ${builtAt ?: "unknown"}\nCommit: ${commit.take(7)}"

    private companion object {
        const val FIRST_TIMESTAMP = 1_500_000_000 // July 2017, before any build of this app
    }
}
