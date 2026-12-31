package com.rabie.tv2.features.home

import com.rabie.tv2.R

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import com.rabie.tv2.application.CrashGuard
import com.rabie.tv2.core.common.memory.MemoryManager
import com.rabie.tv2.navigation.ExitConfirm154
import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
/**
 * Home composition: launcher wiring, lifecycle forwarding and the owners below.
 * Feature logic lives in HomeChrome191 / HomePrayer191 / HomeMatches191 / HomeRows191 / HomeAccount191; Guide and Updates are accessed through injected capabilities.
 */
internal class HomePresentation191(
    host: AndroidScreenHost191,
    backgrounds: HomeBackgroundAccess191,
    prayerAccess: HomePrayerAccess191,
    prayerBackgroundAccess: HomePrayerBackgroundAccess191,
    private val updateAccess: HomeUpdateAccess191,
    private val offlineDownloadsAccess: HomeOfflineDownloadsAccess191,
    private val mainNavigator: HomeMainNavigator191
) : AndroidBindingContext191(host) {
internal val preferences = HomePreferences191(applicationContext)
internal val accountGateway = HomeAccountGateway191()
private val featureHost = HomePresentationFeatureHost191(this, prayerAccess, prayerBackgroundAccess, backgrounds, mainNavigator)
internal val chrome = HomeChrome191(featureHost)
internal val prayer = HomePrayer191(featureHost)
internal val matches = HomeMatches191(featureHost)
internal val rows = HomeRows191(featureHost)
internal val account = HomeAccount191(featureHost, preferences, accountGateway)

private var exitDialog154: AlertDialog? = null

fun onStop(callSuper: () -> Unit) { account.invalidateOnStop(); callSuper() }

internal var handler: Handler = Handler(Looper.getMainLooper())

 fun onCreate(savedInstanceState: Bundle?, callSuper: () -> Unit) {
callSuper();
CrashGuard.install(getApplicationContext());
MemoryManager.start(getApplicationContext());
setContentView(R.layout.activity_home);
onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
    override fun handleOnBackPressed() { chrome.onBackRequested(this@HomePresentation191::showUnifiedExitDialog) }
})

offlineDownloadsAccess.installEntry(this, findViewById(R.id.btn_offline_entry150));
chrome.applyImmersiveSystemUi();
chrome.setupHomeActions(
    { request -> openMain(request.mode, request.action) },
    this::showAccountDialog,
    this::showUnifiedExitDialog
)
chrome.showWelcomeOnce();
chrome.setupLauncherUI();
updateAccess.checkAppUpdate();
chrome.handleHomeIntent(intent)
}

fun onNewIntent(intent: android.content.Intent?, callSuper: () -> Unit) {
callSuper();
chrome.handleHomeIntent(intent, isNewIntent = true)
}


 fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray, callSuper: () -> Unit) {
callSuper();
prayer.onPermissionResult(requestCode, grantResults)
}

 fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?, callSuper: () -> Unit) {
callSuper();
if (requestCode == HOME_UPDATE_INSTALL_PERMISSION_REQUEST191) {
try { updateAccess.resumePendingUpdate() }
catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
return
}
if (chrome.handleActivityResult(requestCode, resultCode, data)) return
}

// فتح الرئيسية دون إعادة إنشائها إن كانت حية: لا شاشة ترحيب ولا إعادة تحميل
private fun openMain(mode: String?, action: String?) {
try {
mainNavigator.open(HomeMainRequest191(mode = mode, action = action));
try { overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
} catch (e: Exception) {
Toast.makeText(this,       "❌ خطأ: "       + e.message, Toast.LENGTH_SHORT).show();
}
}

private fun showAccountDialog() = account.showAccountDialog()

// نافذة الخروج الذهبية الموحدة (نفسها في الإعدادات)
private fun showUnifiedExitDialog() {
exitDialog154 = ExitConfirm154.show(this, { isFinishing || isDestroyed }, { finishAffinity() }, exitDialog154)
}

 fun onResume(callSuper: () -> Unit) { callSuper(); chrome.onScreenResumed() }

 fun onWindowFocusChanged(hasFocus: Boolean, callSuper: () -> Unit) { callSuper(); chrome.onWindowFocusChanged(hasFocus) }

 fun onKeyDown(keyCode: Int, event: KeyEvent, fallback: () -> Boolean): Boolean {
if (chrome.onBackKeyDown(keyCode, event.repeatCount, this::showUnifiedExitDialog)) return true
return fallback()
}

}
