package com.clintmod.mobiledemo.android

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = BuildInfo(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE, BuildConfig.GIT_SHA)
        setContentView(
            TextView(this).apply {
                text = info.toString()
                textSize = 20f
                gravity = Gravity.CENTER
            }
        )
    }
}
