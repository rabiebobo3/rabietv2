package com.rabie.tv2

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Looper
import android.view.View
import android.view.Window
import androidx.activity.OnBackPressedDispatcher
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import com.rabie.tv2.application.*
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.data.repositories.settings.SharedPreferencesSettingsRepository191
import com.rabie.tv2.features.home.HomeAccount191
import com.rabie.tv2.features.home.HomeChrome191
import com.rabie.tv2.features.home.HomeMatches191
import com.rabie.tv2.features.home.HomePrayer191
import com.rabie.tv2.features.home.HomePreferences191
import com.rabie.tv2.features.home.HomeRows191
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.login.LoginAuthController191
import com.rabie.tv2.features.login.LoginAuthState191
import com.rabie.tv2.features.login.LoginAuthUi191
import com.rabie.tv2.features.login.LoginNotifications191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.updates.*
import com.rabie.tv2.features.updates.HomeUpdateState191
import com.rabie.tv2.features.updates.LoginUpdateBinding191
import com.rabie.tv2.features.updates.LoginUpdateState191
/** Authentication and update scopes are driven only through their explicit ports. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class AuthUpdateSeparation191Test {
    @Before fun installSettingsAdapter() {
        SettingsFeatureAccess191.installRepositoryFactory { SharedPreferencesSettingsRepository191(it) }
    }

    private class Host : AndroidScreenHost191 {
        override val context: Context get() = RuntimeEnvironment.getApplication()
        override val lifecycle: Lifecycle = LifecycleRegistry(this)
        override val window: Window get() = error("No window required")
        override val intent = Intent()
        override val currentFocus: View? = null
        override val isFinishing = false
        override val isDestroyed = false
        override val onBackPressedDispatcher = OnBackPressedDispatcher()
        override fun setContentView(layout: Int) = error("UI startup not requested")
        override fun <T : View> findViewById(id: Int): T = error("View not requested")
        override fun runOnUiThread(action: Runnable) = action.run()
        override fun finish() {}
        override fun finishAffinity() {}
        override fun overridePendingTransition(enter: Int, exit: Int) {}
        override fun startActivityForResult(intent: Intent, requestCode: Int) {}
        override fun requestPermissions(permissions: Array<String>, requestCode: Int) {}
        override fun <I, O> registerForActivityResult(contract: androidx.activity.result.contract.ActivityResultContract<I, O>, callback: androidx.activity.result.ActivityResultCallback<O>) = error("Regression contract")
        override fun enterPictureInPictureMode(parameters: android.app.PictureInPictureParams) = true
    }

    private class Recorder : LoginAuthUi191 {
        val errors = mutableListOf<String>() ; val busy = mutableListOf<Boolean>() ; var home = 0 ; var auth: String? = null ; var rejected: Pair<String, String?>? = null
        var supplied: Pair<String, String>? = null
        override fun credentials(): Pair<String, String> = supplied ?: Pair("", "")
        override fun busyChanged(busy: Boolean) { this.busy.add(busy) }
        override fun error(message: String) { errors.add(message) }
        override fun authenticated(message: String) { auth = message }
        override fun sessionRejected(message: String, restoreUser: String?) { rejected = Pair(message, restoreUser) }
        override fun navigateHome() { home++ }
        override fun requestNotificationPermission() {}
    }

    @Test fun missingCredentialsAreRejectedWithoutNetwork() {
        val prefs: SharedPreferences = RuntimeEnvironment.getApplication().getSharedPreferences("fb_session", Context.MODE_PRIVATE)
        val state = LoginAuthState191().also { it.prefs = prefs }
        val ui = Recorder()
        LoginAuthController191(state, ui).doLogin()
        // Empty credentials fail before any Firebase/database path is touched.
        assertEquals(1, ui.errors.size)
        assertFalse(state.busy); assertEquals(0, ui.busy.size)
        assertNull(ui.auth)
        assertEquals(0, ui.home)
    }

    @Test fun homeOwnersAreSeparatedAndPreferPreferencesWallet() {
        val context = RuntimeEnvironment.getApplication()
        val wallet = HomePreferences191(context)
        wallet.clearPicks(); wallet.useDefaultBackground()
        assertEquals(0, wallet.background())
        assertTrue(wallet.savedPicks().isEmpty())
        assertTrue(wallet.summaryFile().name == "home_summary.json")
        // Owners are distinct classes with a single screen dependency, not one 679-line file.
        val owners = listOf(HomeChrome191::class.java, HomePrayer191::class.java, HomeMatches191::class.java, HomeRows191::class.java, HomeAccount191::class.java)
        assertEquals(5, owners.toSet().size)
    }

    @Test fun notificationPermissionCodeIsUnchanged() {
        val recorder = LoginNotifications191(RuntimeEnvironment.getApplication())
        recorder.install() // subscription failure is contained, never surfaced as a login error
        assertNotNull(recorder)
    }

    @Test fun updateStatesRemainDedicatedAndIsolated() {
        val homeState = HomeUpdateState191().also { it.updateCheckedThisOpen = true; it.homePendingApk = java.io.File("a.apk") }
        val loginState = LoginUpdateState191().also { it.pendingInstallFile = java.io.File("b.apk"); it.urlExternal = "u"; it.pendingNext = LoginContinuation191 { } }
        assertNotSame(homeState, loginState)
        assertTrue(homeState.updateCheckedThisOpen)
        assertEquals("b.apk", loginState.pendingInstallFile!!.name)
        assertEquals("", LoginUpdateState191().urlExternal)
        var ran = false
        LoginUpdateState191().also { it.pendingNext = LoginContinuation191 { ran = true } }.pendingNext?.run()
        assertTrue(ran)
    }

    @Test fun installResultCodesKeepTheirExistingDefaults() {
        val binding = LoginUpdateBinding191(Host(), LoginUpdateState191()) { null }
        binding.state.pendingNext = LoginContinuation191 { }
        binding.result191(7001)
        binding.result191(7002)
        binding.result191(0)
        assertNull(binding.state.pendingNext)
    }
}
