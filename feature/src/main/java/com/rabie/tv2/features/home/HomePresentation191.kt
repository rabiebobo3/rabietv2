package com.rabie.tv2.features.home

import com.rabie.tv2.R

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import android.app.Activity.RESULT_OK
import com.rabie.tv2.application.*
import com.rabie.tv2.application.CrashGuard
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.memory.MemoryManager
import com.rabie.tv2.navigation.ExitConfirm154
import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.downloads.core.OfflineDownloads148
import com.rabie.tv2.features.updates.*
import com.rabie.tv2.features.updates.HomeUpdateBinding191
import com.rabie.tv2.features.updates.HomeUpdateState191
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.sources.*
/**
 * Home composition: launcher wiring, lifecycle forwarding and the owners below.
 * Feature logic lives in HomeChrome191 / HomePrayer191 / HomeMatches191 / HomeRows191 / HomeAccount191 / features/updates.
 */
internal class HomePresentation191(host: AndroidScreenHost191, backgrounds: HomeBackgroundAccess191) : AndroidBindingContext191(host) {
internal val preferences = HomePreferences191(applicationContext)
internal val chrome = HomeChrome191(this, backgrounds)
internal val prayer = HomePrayer191(this)
internal val matches = HomeMatches191(this)
internal val rows = HomeRows191(this)
internal val account = HomeAccount191(this)

private val updateState191 = HomeUpdateState191()
private val updates191 by lazy { HomeUpdateBinding191(host, updateState191) }
internal val accountGateway = HomeAccountGateway191()

internal val accountRequest185 get() = accountTicket191
internal val accountDialog185 get() = accountDialog191
private var accountTicket191 = 0L
private var accountDialog191: AlertDialog? = null
private var exitDialog154: AlertDialog? = null

fun onStop(callSuper: () -> Unit) { account.invalidateOnStop(); callSuper() }

internal var handler: Handler = Handler()

 fun onCreate(savedInstanceState: Bundle?, callSuper: () -> Unit) {
callSuper();
CrashGuard.install(getApplicationContext());
MemoryManager.start(getApplicationContext());
setContentView(R.layout.activity_home);
onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
    override fun handleOnBackPressed() { showUnifiedExitDialog() }
})

OfflineDownloads148.installEntry(this, findViewById(R.id.btn_offline_entry150));
hideSystemUI();
var cards: IntArray = intArrayOf(R.id.btn_home_live, R.id.btn_home_movies, R.id.btn_home_series, R.id.btn_home_account, R.id.btn_home_change, R.id.btn_home_settings, R.id.btn_home_refresh, R.id.btn_home_exit)
for (id in cards) setupCard(id);
bind(R.id.btn_home_live, { ->  openMain(      "live"      , null) });
bind(R.id.btn_home_movies, { ->  openMain(      "movie"      , null) });
bind(R.id.btn_home_series, { ->  openMain(      "series"      , null) });
bind(R.id.btn_home_account, this::showAccountDialog);
bind(R.id.btn_home_change, { ->  openMain(null,       "cloud"      ) });
bind(R.id.btn_home_settings, { ->  openMain(null,       "settings"      ) });
bind(R.id.btn_home_refresh, { ->
openMain(null,"refresh_network151")
});
bind(R.id.btn_home_exit, this::showUnifiedExitDialog);
var first: View = findViewById(R.id.btn_home_live)
if (first != null) first.requestFocus();
animateEntrance();
showWelcomeOnce();
chrome.setupLauncherUI();
updates191.checkAppUpdate();
try { if (intent != null && intent.getBooleanExtra("open_rows_picker", false)) { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ -> try { rows.showPicker() } catch (eP: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP) } }, 700); } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

fun onNewIntent(intent: android.content.Intent?, callSuper: () -> Unit) {
callSuper();
try { if (intent != null && intent.getBooleanExtra("open_rows_picker", false)) { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ -> try { rows.showPicker() } catch (eP: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP) } }, 500); } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}


 fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray, callSuper: () -> Unit) {
callSuper();
prayer.onPermissionResult(requestCode, grantResults)
}

 fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?, callSuper: () -> Unit) {
callSuper();
if (requestCode == 7101) {
try {
var okG: Boolean = true
try { if (android.os.Build.VERSION.SDK_INT >= 26) okG = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var f7: java.io.File? = updateState191.homePendingApk
if (okG && f7 != null && f7.exists()) { updateState191.homePendingApk = null; updates191.homeInstallFromFile(f7) } else Toast.makeText(this, "🔐 لم يُمنح الإذن — فعّل «السماح من هذا المصدر» ثم أعد المحاولة", Toast.LENGTH_LONG).show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
return
}
if (requestCode == 8801 && resultCode == RESULT_OK && data != null && data.getData() != null) { chrome.handleCustomBackground(data); return }
}

/** One-time splash per process session. */
private fun showWelcomeOnce() {
val sp = findViewById<View>(R.id.home_splash) ?: return
if (WELCOME_SHOWN) { sp.visibility = View.GONE; return }
WELCOME_SHOWN = true
sp.alpha = 1f
sp.visibility = View.VISIBLE
sp.post {
    if (isFinishing || isDestroyed) return@post
    sp.animate().alpha(0f).setDuration(180).withEndAction { sp.visibility = View.GONE }.start()
}
}

internal fun accountTicket(): Long = accountTicket191
internal fun accountOpen(): Boolean = !isFinishing && !isDestroyed && lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
internal fun nextAccountTicket(): Long { accountTicket191++; return accountTicket191 }
internal fun accountDialog(): AlertDialog? = accountDialog191
internal fun showAccountDialog(dialog: AlertDialog?) { accountDialog191?.dismiss(); accountDialog191 = dialog?.also { it.show() } }
internal fun dropAccountDialog() { accountDialog191?.dismiss(); accountDialog191 = null }

private fun setupCard(id: Int) {
var v: View? = findViewById(id!!)
if (v == null) return;
v.setClickable(true); v.setFocusable(true);
}

private fun bind(id: Int?, action: Runnable) {
var v: View? = findViewById(id!!)
if (v == null) return;
v.setOnClickListener({ v2 ->  action.run() });
}

private fun animateEntrance() {
var ids: IntArray = intArrayOf(R.id.btn_home_live, R.id.btn_home_movies, R.id.btn_home_series, R.id.btn_home_account, R.id.btn_home_change, R.id.btn_home_settings, R.id.btn_home_refresh, R.id.btn_home_exit)
var delay: Long = 100
for (id in ids) {
var v: View? = findViewById(id!!)
if (v == null) continue;
v.setAlpha(0f);
v.setTranslationY(60f);
v.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(430).setInterpolator(android.view.animation.DecelerateInterpolator(1.4f)).start();
delay += 70;
}
}

// فتح الرئيسية دون إعادة إنشائها إن كانت حية: لا شاشة ترحيب ولا إعادة تحميل
private fun openMain(mode: String?, action: String?) {
try {
var i: Intent = Intent(this, MainActivity::class.java)
i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
if (mode != null) i.putExtra(      "home_mode"      , mode);
if (action != null) i.putExtra(      "home_action"      , action);
startActivity(i);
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

private fun hideSystemUI() {
try { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

 fun onResume(callSuper: () -> Unit) { callSuper(); hideSystemUI(); try { rows.loadHomeRows() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }

 fun onWindowFocusChanged(hasFocus: Boolean, callSuper: () -> Unit) { callSuper(); if (hasFocus) hideSystemUI(); }

 fun onKeyDown(keyCode: Int, event: KeyEvent, fallback: () -> Boolean): Boolean {
// الرجوع لا يصغّر التطبيق ولا يغلقه؛ التأكيد مطلوب.
if (keyCode == KeyEvent.KEYCODE_BACK) { if (event.repeatCount == 0) showUnifiedExitDialog(); return true; }
return fallback();
}

}

// Stable process-session splash flag shared with main-screen startup.
var WELCOME_SHOWN: Boolean = false
