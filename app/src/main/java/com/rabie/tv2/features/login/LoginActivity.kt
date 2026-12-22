package com.rabie.tv2.features.login

import android.os.Bundle
import android.content.Intent
import android.view.KeyEvent
import com.rabie.tv2.core.lifecycle.AndroidCompatActivityHost191
import com.rabie.tv2.features.downloads.core.OfflineDownloads148

/** Framework entry point only; presentation and feature state are not exposed. */
class LoginActivity : androidx.appcompat.app.AppCompatActivity() {
    private val screen by lazy {
        LoginPresentation191(
            AndroidCompatActivityHost191(this),
            LoginOfflineEntryAccess191 { entry -> OfflineDownloads148.installEntry(this, entry) },
        )
    }
    override fun onCreate(savedInstanceState: Bundle?) { screen.onCreate(savedInstanceState) { super.onCreate(savedInstanceState) } }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) { screen.onActivityResult(requestCode, resultCode, data) { super.onActivityResult(requestCode, resultCode, data) } }
    override fun onResume() { screen.onResume() { super.onResume() } }
    override fun onWindowFocusChanged(hasFocus: Boolean) { screen.onWindowFocusChanged(hasFocus) { super.onWindowFocusChanged(hasFocus) } }
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean { return screen.onKeyDown(keyCode, event) { super.onKeyDown(keyCode, event) } }
}
