package com.rabie.tv2.features.login

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import com.rabie.tv2.application.composition.login.LoginScreenComposition191
import com.rabie.tv2.core.lifecycle.AndroidCompatActivityHost191

/** Framework entry point only; presentation and feature state are not exposed. */
class LoginActivity : androidx.appcompat.app.AppCompatActivity() {
    private val featureHost by lazy { LoginPresentationFeatureHost191(this) }
    private val screen by lazy {
        LoginPresentation191(
            AndroidCompatActivityHost191(this),
            LoginPresentationResourcesAdapter191.create(),
            LoginScreenComposition191.offlineEntryAccess(this),
            LoginScreenComposition191.updateResultFactory191(),
            featureHost,
            featureHost,
            featureHost
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) { screen.onCreate(savedInstanceState) { setTheme(LoginPresentationResourcesAdapter191.theme); super.onCreate(savedInstanceState) } }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        screen.onActivityResult(requestCode, resultCode, data) { super.onActivityResult(requestCode, resultCode, data) }
    }
    override fun onResume() { screen.onResume() { super.onResume() } }
    override fun onWindowFocusChanged(hasFocus: Boolean) { screen.onWindowFocusChanged(hasFocus) { super.onWindowFocusChanged(hasFocus) } }
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean { return screen.onKeyDown(keyCode, event) { super.onKeyDown(keyCode, event) } }
}
