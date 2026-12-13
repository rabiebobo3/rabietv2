package com.rabie.tv2

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import com.rabie.tv2.application.CrashReportPresentation191
import com.rabie.tv2.core.ui.AndroidActivityHost191

/** Framework entry point only; presentation and feature state are not exposed. */
class CrashReportActivity : android.app.Activity() {
    private val screen by lazy { CrashReportPresentation191(AndroidActivityHost191(this)) }
    override fun onCreate(savedInstanceState: Bundle?) { screen.onCreate(savedInstanceState) { super.onCreate(savedInstanceState) } }
}
