package com.rabie.tv2.features.downloads.ui

import android.content.Intent

import android.os.Bundle
import android.view.KeyEvent
import com.rabie.tv2.core.lifecycle.AndroidCompatActivityHost191
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
/** Framework entry point only; presentation and feature state are not exposed. */
class OfflinePlayerActivity148 : androidx.appcompat.app.AppCompatActivity() {
    private val screen by lazy {
        OfflinePlayerPresentation191(AndroidCompatActivityHost191(this), OfflinePlayerResourcesAdapter148.create())
    }
    override fun onWindowFocusChanged(hasFocus:Boolean) { screen.onWindowFocusChanged(hasFocus) { super.onWindowFocusChanged(hasFocus) } }
    override fun onCreate(state:Bundle?) { screen.onCreate(state) { super.onCreate(state) } }
    override fun dispatchKeyEvent(event:android.view.KeyEvent): Boolean { return screen.dispatchKeyEvent(event) { super.dispatchKeyEvent(event) } }
    override fun onStart() { screen.onStart() { super.onStart() } }
    override fun onStop() { screen.onStop() { super.onStop() } }
}
