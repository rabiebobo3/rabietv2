package com.rabie.tv2

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import com.rabie.tv2.core.ui.AndroidActivityHost191
import com.rabie.tv2.features.offline.ui.OfflineLibraryPresentation191

/** Framework entry point only; presentation and feature state are not exposed. */
class OfflineLibraryActivity148 : android.app.Activity() {
    private val screen by lazy { OfflineLibraryPresentation191(AndroidActivityHost191(this)) }
    override fun onCreate(savedInstanceState:Bundle?) { screen.onCreate(savedInstanceState) { super.onCreate(savedInstanceState) } }
    override fun onResume() { screen.onResume() { super.onResume() } }
    override fun onPause() { screen.onPause() { super.onPause() } }
}
