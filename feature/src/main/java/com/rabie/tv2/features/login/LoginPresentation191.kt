package com.rabie.tv2.features.login

import android.content.pm.PackageManager;
import androidx.core.content.ContextCompat;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.rabie.tv2.features.updates.LoginContinuation191 as Next
import android.app.Activity.RESULT_OK
import com.rabie.tv2.R

import android.app.UiModeManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.application.*
import com.rabie.tv2.application.CrashGuard
import com.rabie.tv2.navigation.ExitConfirm154
import com.rabie.tv2.core.common.ui.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.home.HomeActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.downloads.core.OfflineDownloads148
import com.rabie.tv2.features.updates.*
import com.rabie.tv2.features.updates.LoginUpdateBinding191
import com.rabie.tv2.features.updates.LoginUpdateState191
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*




/** Screen-local presentation. Other features receive only their dedicated state/contracts. */
internal class LoginPresentation191(host: AndroidScreenHost191) : AndroidBindingContext191(host) {

private val updateState191 = LoginUpdateState191()
private val updates191 by lazy { LoginUpdateBinding191(host, updateState191, { authState191.db }) }
private val notify191 = LoginNotifications191(applicationContext)
private val authState191 = LoginAuthState191()
private val authUi191 = object : LoginAuthUi191 {
    override fun credentials(): Pair<String, String> = Pair(
        if (this@LoginPresentation191::edtUser.isInitialized) edtUser.text.toString().trim() else "",
        if (this@LoginPresentation191::edtPass.isInitialized) edtPass.text.toString() else ""
    )
    override fun busyChanged(busy: Boolean) { this@LoginPresentation191.busy = busy; refreshUi() }
    override fun error(message: String) = showError(message)
    override fun authenticated(message: String) = Toast.makeText(this@LoginPresentation191, message, Toast.LENGTH_SHORT).show()
    override fun sessionRejected(message: String, restoreUser: String?) {
        this@LoginPresentation191.busy = false; refreshUi()
        if (this@LoginPresentation191::edtUser.isInitialized && !restoreUser.isNullOrEmpty()) edtUser.setText(restoreUser)
        if (this@LoginPresentation191::edtPass.isInitialized) edtPass.setText("")
        showError(message)
    }
    override fun requestNotificationPermission() { notify191.install(); if (notify191.needsPrompt()) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101) }
    override fun navigateHome() {
        try { startActivity(Intent(this@LoginPresentation191, HomeActivity::class.java)); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); finish() }
        catch (e: Exception) { Toast.makeText(this@LoginPresentation191, "❌ خطأ: " + e.message, Toast.LENGTH_SHORT).show() }
    }
}
private val auth191 = LoginAuthController191(authState191, authUi191)

private var exitDialog154: AlertDialog? = null
private var busy: Boolean = false

private  lateinit var edtUser: EditText
private  lateinit var edtPass: EditText
private  lateinit var btnEye: Button
private  lateinit var btnLogin: Button
private  lateinit var progress: ProgressBar
private  lateinit var txtError: TextView
private  val prefs191 = LoginPreferences191(applicationContext)
private  val prefs: SharedPreferences get() = prefs191.store

 fun onCreate(savedInstanceState: Bundle?, callSuper: () -> Unit) {
setTheme(R.style.RabieGoldTheme);
callSuper();
CrashGuard.install(getApplicationContext());
setContentView(R.layout.activity_login);
onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
    override fun handleOnBackPressed() { showUnifiedExitDialog() }
})

OfflineDownloads148.installEntry(this, findViewById(R.id.btn_offline_entry150));
hideSystemUI();
authState191.prefs = prefs;
authState191.db = LoginAuthProviders191.database()
edtUser = findViewById(R.id.edt_login_user);
edtPass = findViewById(R.id.edt_login_pass);
btnEye = findViewById(R.id.btn_eye);
btnLogin = findViewById(R.id.btn_login);
progress = findViewById(R.id.login_progress);
txtError = findViewById(R.id.txt_login_error);
// على الهاتف: لا تركيز تلقائي (لوحة الكتابة تظهر فقط عند لمس الخانة) — على التلفاز: تركيز على زر الدخول للريموت
if (isTV()) { if (this@LoginPresentation191::btnLogin.isInitialized) btnLogin.requestFocus(); }

if (this@LoginPresentation191::btnEye.isInitialized) btnEye.setOnClickListener({ v ->
try {
if (edtPass.getInputType() == (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)) { edtPass.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD); btnEye.setText(      "🙈"      ); }
else { edtPass.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD); btnEye.setText(      "👁"      ); }
edtPass.setSelection(edtPass.getText().length);
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
});
if (this@LoginPresentation191::btnLogin.isInitialized) btnLogin.setOnClickListener({ v ->  auth191.doLogin() });
if (this@LoginPresentation191::edtPass.isInitialized) edtPass.setOnEditorActionListener({ v, actionId, event ->  auth191.doLogin(); return@setOnEditorActionListener true; });
setupFocusGlow();
authUi191.requestNotificationPermission();
if (prefs.getBoolean(      "logged_in"      , false) ?: false) auth191.revalidateSession();
}

private fun showError(msg: String) {
if (!this@LoginPresentation191::txtError.isInitialized) return;
try {
if (msg == null || msg.isEmpty()) { txtError.setVisibility(View.GONE); return; }
txtError.setText(msg);
txtError.setVisibility(View.VISIBLE);
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

private fun refreshUi() {
var b: Boolean = busy
if (this@LoginPresentation191::progress.isInitialized) progress.setVisibility((if (b) View.VISIBLE else View.GONE));
if (this@LoginPresentation191::btnLogin.isInitialized) btnLogin.setEnabled(!b);
if (this@LoginPresentation191::edtUser.isInitialized) edtUser.setEnabled(!b);
if (this@LoginPresentation191::edtPass.isInitialized) edtPass.setEnabled(!b);
}

private fun setupFocusGlow() {
// إبراز واضح للعنصر المحدد بالريموت
try {
var l: View.OnFocusChangeListener = View.OnFocusChangeListener { v, has ->  try { v.setScaleX((if (has) 1.05f else 1f)); v.setScaleY((if (has) 1.05f else 1f)); v.setAlpha((if (has) 1f else 0.88f)); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
if (this@LoginPresentation191::btnLogin.isInitialized) btnLogin.setOnFocusChangeListener(l);
if (this@LoginPresentation191::btnEye.isInitialized) btnEye.setOnFocusChangeListener(l);
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

private fun showUnifiedExitDialog() {
exitDialog154 = ExitConfirm154.show(this, { isFinishing || isDestroyed }, { finishAffinity() }, exitDialog154)
}

private fun isTV(): Boolean {
try { var um: UiModeManager = getSystemService(UI_MODE_SERVICE) as UiModeManager; return um != null && um.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION; } catch (e: Exception) { return false; }
}

private fun hideSystemUI() {
try { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

 fun onResume(callSuper: () -> Unit) { callSuper(); hideSystemUI(); }

 fun onWindowFocusChanged(hasFocus: Boolean, callSuper: () -> Unit) { callSuper(); if (hasFocus) hideSystemUI(); }

 fun onKeyDown(keyCode: Int, event: KeyEvent, fallback: () -> Boolean): Boolean {
// الرجوع لا يخرج من التطبيق: تصغير فقط
if (keyCode == KeyEvent.KEYCODE_BACK) { if (event.repeatCount == 0) showUnifiedExitDialog(); return true; }
return fallback();
}

 fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?, callSuper: () -> Unit) {
callSuper();
updates191.result191(requestCode)
}
}

