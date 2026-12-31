package com.rabie.tv2.features.login

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class LoginAuthController191Test {
    private class Recorder : LoginAuthUi191 {
        val errors = mutableListOf<String>()
        val busy = mutableListOf<Boolean>()
        var home = 0
        var auth: String? = null

        override fun credentials(): Pair<String, String> = Pair("", "")
        override fun busyChanged(busy: Boolean) { this.busy.add(busy) }
        override fun error(message: String) { errors.add(message) }
        override fun authenticated(message: String) { auth = message }
        override fun sessionRejected(message: String, restoreUser: String?) {}
        override fun navigateHome() { home++ }
        override fun requestNotificationPermission() {}
    }

    @Test fun missingCredentialsAreRejectedBeforeFirebaseAccess() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("fb_session", Context.MODE_PRIVATE)
        val state = LoginAuthState191().also { it.configure(preferences, null) { "" } }
        val ui = Recorder()

        LoginAuthController191(state, ui).doLogin()

        assertEquals(1, ui.errors.size)
        assertFalse(state.busy)
        assertEquals(0, ui.busy.size)
        assertNull(ui.auth)
        assertEquals(0, ui.home)
    }
}
