package com.clintmod.mobiledemo.android

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as DemoApp
        setContentView(
            TextView(this).apply {
                text = app.build.toString()
                textSize = 20f
                gravity = Gravity.CENTER
            }
        )
    }
}
