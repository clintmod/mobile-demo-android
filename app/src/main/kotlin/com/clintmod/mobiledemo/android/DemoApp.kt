package com.clintmod.mobiledemo.android

import android.app.Application
import timber.log.Timber

open class DemoApp : Application() {
    /** Open so that a test can show the screen for a different build. */
    open val build = BuildInfo(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE, BuildConfig.GIT_SHA)

    override fun onCreate() {
        super.onCreate()
        // Release builds log too. There's nothing here that isn't on the screen, and it puts the
        // build in the log that comes with a bug report.
        Timber.plant(Timber.DebugTree())
        Timber.tag("Build").i("%s", build)
    }
}
