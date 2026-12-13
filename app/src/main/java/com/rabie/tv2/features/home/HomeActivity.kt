package com.rabie.tv2

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import com.rabie.tv2.core.ui.AndroidCompatActivityHost191
import com.rabie.tv2.features.home.HomePresentation191

/** Framework entry point only; presentation and feature state are not exposed. */
class HomeActivity : androidx.appcompat.app.AppCompatActivity() {
    private val screen by lazy { HomePresentation191(AndroidCompatActivityHost191(this)) }
    override fun onStop() { screen.onStop() { super.onStop() } }
    override fun onCreate(savedInstanceState: Bundle?) { screen.onCreate(savedInstanceState) { super.onCreate(savedInstanceState) } }
    override fun onNewIntent(intent: android.content.Intent?) { screen.onNewIntent(intent) { super.onNewIntent(intent) } }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) { screen.onRequestPermissionsResult(requestCode, permissions, grantResults) { super.onRequestPermissionsResult(requestCode, permissions, grantResults) } }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) { screen.onActivityResult(requestCode, resultCode, data) { super.onActivityResult(requestCode, resultCode, data) } }
    override fun onResume() { screen.onResume() { super.onResume() } }
    override fun onWindowFocusChanged(hasFocus: Boolean) { screen.onWindowFocusChanged(hasFocus) { super.onWindowFocusChanged(hasFocus) } }
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean { return screen.onKeyDown(keyCode, event) { super.onKeyDown(keyCode, event) } }
}
