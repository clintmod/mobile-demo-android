package com.clintmod.mobiledemo.android

import android.util.Log
import android.view.ViewGroup
import android.widget.TextView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import timber.log.Timber

/** Opens the real screen, on the copy of Android that Robolectric runs without a phone. */
@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    /** The tests share one Timber, and each one starts the app again. */
    @After
    fun stopLogging() {
        Timber.uprootAll()
    }

    @Test
    @Config(application = PipelineBuild::class)
    fun aPipelineBuildShowsWhichBuildItIs() {
        assertEquals(
            "Version: 1.2.3\nBuild number: 1790000000\nBuilt at: 2026-09-21T14:13:20Z\nCommit: abcdef1",
            textOnScreen()
        )
    }

    @Test
    @Config(application = LocalBuild::class)
    fun aLocalBuildSaysSo() {
        assertEquals("Local build", textOnScreen())
    }

    /** With the app class from the manifest, and whatever values Gradle built this with. */
    @Test
    fun theAppShowsTheValuesGradleBuiltItWith() {
        val build = BuildInfo(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE, BuildConfig.GIT_SHA)
        assertEquals(build.toString(), textOnScreen())
    }

    @Test
    @Config(application = PipelineBuild::class)
    fun theLogSaysWhichBuildStarted() {
        val log = ShadowLog.getLogsForTag("Build").single()
        assertEquals(Log.INFO, log.type)
        assertTrue(log.msg, log.msg.contains("Build number: 1790000000"))
    }

    private fun textOnScreen(): String {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val view = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as TextView
        assertTrue("The text isn't on the screen", view.isShown && view.width > 0 && view.height > 0)
        return view.text.toString()
    }

    class PipelineBuild : DemoApp() {
        override val build = BuildInfo("1.2.3", 1790000000, "abcdef1234567890")
    }

    class LocalBuild : DemoApp() {
        override val build = BuildInfo("0.0.0", 1, "")
    }
}
