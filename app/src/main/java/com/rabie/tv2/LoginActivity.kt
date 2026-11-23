package com.rabie.tv2
import android.content.DialogInterface

import android.app.UiModeManager;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

class LoginActivity : AppCompatActivity() {
private var exitDialog154: AlertDialog? = null

private  lateinit var edtUser: EditText
private  lateinit var edtPass: EditText
private  lateinit var btnEye: Button
private  lateinit var btnLogin: Button
private  lateinit var progress: ProgressBar
private  lateinit var txtError: TextView
private  lateinit var prefs: SharedPreferences
private  var db: DatabaseReference? = null
private  var busy: Boolean = false
private  var done: Boolean = false
private  var pendingInstallFile: java.io.File? = null
private  var pendingNext: Any? = null
private  var loginPass: String =     ""    
private  var handler: Handler = Handler(Looper.getMainLooper())
private  lateinit var watchdog: Runnable

 protected override fun onCreate(savedInstanceState: Bundle?) {
setTheme(R.style.RabieGoldTheme);
super.onCreate(savedInstanceState);
CrashGuard.install(getApplicationContext());
setContentView(R.layout.activity_login);
onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
    override fun handleOnBackPressed() { showUnifiedExitDialog() }
})

OfflineDownloads148.installEntry(this);
hideSystemUI();
prefs = getSharedPreferences(      "fb_session"      , MODE_PRIVATE);
try { db = FirebaseDatabase.getInstance().getReference(); } catch (e: Exception) { db = null; }
edtUser = findViewById(R.id.edt_login_user);
edtPass = findViewById(R.id.edt_login_pass);
btnEye = findViewById(R.id.btn_eye);
btnLogin = findViewById(R.id.btn_login);
progress = findViewById(R.id.login_progress);
txtError = findViewById(R.id.txt_login_error);
// على الهاتف: لا تركيز تلقائي (لوحة الكتابة تظهر فقط عند لمس الخانة) — على التلفاز: تركيز على زر الدخول للريموت
if (isTV()) { if (this@LoginActivity::btnLogin.isInitialized) btnLogin.requestFocus(); }

if (this@LoginActivity::btnEye.isInitialized) btnEye.setOnClickListener({ v ->
try {
if (edtPass.getInputType() == (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)) { edtPass.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD); btnEye.setText(      "🙈"      ); }
else { edtPass.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD); btnEye.setText(      "👁"      ); }
edtPass.setSelection(edtPass.getText().length);
} catch (e: Exception) {}
});
if (this@LoginActivity::btnLogin.isInitialized) btnLogin.setOnClickListener({ v ->  doLogin() });
if (this@LoginActivity::edtPass.isInitialized) edtPass.setOnEditorActionListener({ v, actionId, event ->  doLogin(); return@setOnEditorActionListener true; });
setupFocusGlow();
initNotifications();
if (prefs.getBoolean(      "logged_in"      , false) ?: false) revalidateSession();
}

private fun doLogin() {
if (busy) return;
var user: String = (if (this@LoginActivity::edtUser.isInitialized) edtUser.getText().toString().trim() else     ""    )
var pass: String = (if (this@LoginActivity::edtPass.isInitialized) edtPass.getText().toString() else     ""    )
if (user.isEmpty() || pass.isEmpty()) { showError(      "⚠️ أدخل اسم المستخدم وكلمة المرور"      ); return; }
if (db == null) { showError(      "⚠️ تعذر تهيئة Firebase"      ); return; }
loginPass = pass;
busy = true; done = false;
refreshUi();
showError(      ""      );
startWatchdog(false);
try {
db!!.child(      "users"      ).child(user).get()
.addOnSuccessListener({ snap ->
if (done) return@addOnSuccessListener; done = true; stopWatchdog();
try {
if (snap == null || !snap.exists()) { fail(      "❌ اسم المستخدم غير موجود"      ); return@addOnSuccessListener; }
var dbPass: String = sval(snap.child(      "password"      ))
var blockedS: String = sval(snap.child(      "blocked"      )).toLowerCase(Locale.US)
var expiry: String = sval(snap.child(      "expiry"      ))
var serverId: String = sval(snap.child(      "server_id"      ))
if (dbPass.isEmpty()) { fail(      "❌ كلمة المرور غير معرفة في قاعدة البيانات"      ); return@addOnSuccessListener; }
if (!dbPass.equals(pass)) { fail(      "❌ كلمة المرور غير صحيحة"      ); return@addOnSuccessListener; }
if (blockedS.equals(      "true"      ) || blockedS.equals(      "1"      )) { fail(      "⛔ هذا الحساب محظور، تواصل مع الإدارة"      ); return@addOnSuccessListener; }
if (!expiryOk(expiry)) { fail(      "⏰ انتهى الاشتراك بتاريخ "       + expiry +       " — تواصل مع الإدارة"      ); return@addOnSuccessListener; }
// منع مشاركة الحساب: إنشاء رمز جلسة جديد يبطل الجلسات الأخرى
var token: String = UUID.randomUUID().toString()
try { db!!.child(      "sessions"      ).child(user).setValue(token); } catch (e: Exception) {}
fetchServerAndProceed(user, serverId, token);
} catch (e: Exception) { fail(      "⚠️ خطأ: "       + e.javaClass.simpleName); }
})
.addOnFailureListener({ e ->  if (done) return@addOnFailureListener; done = true; stopWatchdog(); fail(      "⚠️ تعذر الاتصال: "       + friendly(e.message!!)); });
} catch (e: Exception) { done = true; stopWatchdog(); fail(      "⚠️ "       + e.message); }
}

private fun revalidateSession() {
// فحص الحساب في كل فتح للتطبيق: حظر/انتهاء/حذف/كلمة مرور/استخدام على جهاز آخر
var u: String? = prefs.getString(      "username"      ,       ""      ) ?:     ""  
if (u!!.isEmpty() || db == null) { goHome(); return; }
busy = true; done = false;
refreshUi();
startWatchdog(true);
try {
db!!.child(      "users"      ).child(u).get()
.addOnSuccessListener({ snap ->
if (done) return@addOnSuccessListener; done = true; stopWatchdog();
try {
if (snap == null || !snap.exists()) { endSession(      "⛔ الحساب لم يعد موجوداً في قاعدة البيانات"      ); return@addOnSuccessListener; }
var b: String = sval(snap.child(      "blocked"      )).toLowerCase(Locale.US)
var ex: String = sval(snap.child(      "expiry"      ))
var p: String = sval(snap.child(      "password"      ))
if (b.equals(      "true"      ) || b.equals(      "1"      )) { endSession(      "⛔ تم حظر هذا الحساب، تواصل مع الإدارة"      ); return@addOnSuccessListener; }
if (!expiryOk(ex)) { endSession(      "⏰ انتهى الاشتراك بتاريخ "       + ex +       " — تواصل مع الإدارة"      ); return@addOnSuccessListener; }
var saved: String? = prefs.getString(      "password"      ,       ""      ) ?:     ""  
if (!saved!!.isEmpty() && !p.isEmpty() && !saved!!.equals(p)) { endSession(      "🔁 تم تغيير كلمة المرور، سجّل الدخول من جديد"      ); return@addOnSuccessListener; }
var sid: String = sval(snap.child(      "server_id"      ))
refreshBindingAndCheckToken(u, sid);
} catch (e: Exception) { goHome(); }
})
.addOnFailureListener({ e ->  if (done) return@addOnFailureListener; done = true; stopWatchdog(); goHome(); });
} catch (e: Exception) { done = true; stopWatchdog(); goHome(); }
}

private fun checkSessionToken(u: String) {
// مقارنة رمز الجلسة: إذا دخل بنفس الحساب من جهاز آخر يُفصل هذا الجهاز
try {
db!!.child(      "sessions"      ).child(u).get()
.addOnSuccessListener({ s ->
var remote: String = sval(s)
var local: String? = prefs.getString(      "session_token"      ,       ""      ) ?:     ""  
if (!remote.isEmpty() && !local!!.isEmpty() && !remote.equals(local)) { endSession(      "👥 هذا الحساب مفتوح على جهاز آخر"      ); return@addOnSuccessListener; }
if (remote.isEmpty() && !local!!.isEmpty()) { try { db!!.child(      "sessions"      ).child(u).setValue(local); } catch (e: Exception) {} }
checkForUpdate { goHome() };
})
.addOnFailureListener({ e ->  goHome() });
} catch (e: Exception) { goHome(); }
}

private fun fetchServerAndProceed(user: String, serverId: String, token: String) {
if (serverId == null || serverId.isEmpty()) { fetchSettingsAndFinish(user, token); return; }
resolveAndFetch(serverId, { ->  fetchSettingsAndFinish(user, token) });
}

private fun interface Next { fun run(); }

private fun resolveAndFetch(sid: String, next: Next) {
try {
db!!.child(      "servers"      ).child(sid).get().addOnSuccessListener({ s ->
var exists: Boolean = s != null && s.exists()
var alt: String = (if (sid.matches(Regex("\\d+"))) (      "server"       + sid) else     ""    )
if (!exists && !alt.isEmpty()) {
try {
db!!.child(      "servers"      ).child(alt).get().addOnSuccessListener({ s2 ->  handleServerSnap(s2, alt, next) }).addOnFailureListener({ e ->  next.run() });
} catch (e: Exception) { next.run(); }
} else handleServerSnap(s, sid, next);
}).addOnFailureListener({ e ->  next.run() });
} catch (e: Exception) { next.run(); }
}

private fun handleServerSnap(s: DataSnapshot, id: String, next: Next) {
try {
if (s != null && s.exists()) {
savePendingServer(s, id);
var newHash: String = java.util.Objects.toString(prefs.getString(      "pending_server"      ,       ""      ) .hashCode())
var oldHash: String? = prefs.getString(      "fb_server_hash"      ,       ""      ) ?:     ""  
var oldSid: String? = prefs.getString(      "fb_server_id"      ,       ""      ) ?:     ""  
prefs.edit().putString(      "fb_server_id"      , id).putString(      "fb_server_hash"      , newHash).apply();
if (newHash.equals(oldHash) && oldSid!!.equals(id)) prefs.edit().remove(      "pending_server"      ).apply();
} else {
prefs.edit().putString(      "fb_server_id"      ,       ""      ).remove(      "pending_server"      ).apply();
}
} catch (e: Exception) {}
next.run();
}

private fun refreshBindingAndCheckToken(u: String, sid: String) {
if (sid == null || sid.isEmpty()) {
prefs.edit().putString(      "fb_server_id"      ,       ""      ).apply();
try {
db!!.child(      "settings"      ).child(      "m3u_url"      ).get().addOnSuccessListener({ s ->
try {
var m3u: String = sval(s)
if (!m3u.isEmpty()) {
var o = org.json.JSONObject()
o.put(      "type"      ,       "m3u"      ); o.put(      "url"      , m3u); o.put(      "name"      ,       "قائمة RabiePro"      );
prefs.edit().putString(      "pending_server"      , o.toString()).apply();
}
} catch (e: Exception) {}
checkSessionToken(u);
}).addOnFailureListener({ e ->  checkSessionToken(u) });
} catch (e: Exception) { checkSessionToken(u); }
return;
}
resolveAndFetch(sid, { ->  checkSessionToken(u) });
}

private fun savePendingServer(s: DataSnapshot, serverId: String) {
var type: String = sval(s.child(      "type"      ))
var o = org.json.JSONObject()
o.put(      "name"      ,(if (!sval(s.child(      "name"      )).isEmpty()) sval(s.child(      "name"      )) else     "سيرفر RabiePro"    ));
if (type.equals(      "xtream"      , ignoreCase = true)) {
o.put(      "type"      ,       "xtream"      );
o.put(      "url"      , sval(s.child(      "url"      )));
o.put(      "username"      , sval(s.child(      "username"      )));
o.put(      "password"      , sval(s.child(      "password"      )));
} else if (type.equals(      "mac"      , ignoreCase = true)) {
o.put(      "type"      ,       "mac"      );
o.put(      "url"      , sval(s.child(      "portal"      )));
o.put(      "mac"      , sval(s.child(      "mac"      )));
} else {
o.put(      "type"      ,       "m3u"      );
o.put(      "url"      , sval(s.child(      "url"      )));
}
prefs.edit().putString(      "pending_server"      , o.toString()).apply();
}

private fun fetchSettingsAndFinish(user: String, token: String) {
try {
db!!.child(      "settings"      ).get().addOnSuccessListener({ s ->
try {
if (s != null && s.exists()) {
var msg: String = sval(s.child(      "msg"      ))
var m3u: String = sval(s.child(      "m3u_url"      ))
if (!msg.isEmpty()) prefs.edit().putString(      "welcome_msg"      , msg).apply();
if (prefs.getString(      "pending_server"      ,       ""      )!!.isEmpty() && prefs.getString(      "fb_server_id"      ,       ""      )!!.isEmpty() && !m3u.isEmpty()) {
var o = org.json.JSONObject()
o.put(      "type"      ,       "m3u"      ); o.put(      "url"      , m3u); o.put(      "name"      ,       "قائمة RabiePro"      );
prefs.edit().putString(      "pending_server"      , o.toString()).apply();
}
}
} catch (e: Exception) {}
finishLogin(user, token);
}).addOnFailureListener({ e ->  finishLogin(user, token) });
} catch (e: Exception) { finishLogin(user, token); }
}

private fun finishLogin(user: String, token: String) {
busy = false; done = true; stopWatchdog();
prefs.edit().putBoolean(      "logged_in"      , true).putString(      "username"      , user).putString(      "password"      , loginPass).putString(      "session_token"      ,(if (token == null)     ""     else token)).apply();
Toast.makeText(this,       "✅ أهلاً "       + user +       " — تم الدخول بنجاح"      , Toast.LENGTH_SHORT).show();
checkForUpdate { goHome() };
}

private fun initNotifications() {
try { FirebaseMessaging.getInstance().subscribeToTopic(      "all"      ); } catch (e: Exception) {}
try {
if (android.os.Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
ActivityCompat.requestPermissions(this, arrayOf<String>(android.Manifest.permission.POST_NOTIFICATIONS), 101);
}
} catch (e: Exception) {}
}

private fun checkForUpdate(next: Next) {
try {
var vc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
// القراءة المباشرة عبر HTTPS — لا كاش ولا طبقات وسيطة
Thread(object : Runnable { public override fun run() {
var handled: Boolean = false
try {
var conn: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/meta.json").openConnection() as java.net.HttpURLConnection)
conn.setRequestMethod("GET"); conn.setConnectTimeout(6000); conn.setReadTimeout(6000)
var code: Int = conn.getResponseCode()
var body: String = ""
if (code == 200) { body = conn.getInputStream().bufferedReader().use { it.readText() }; }
try { conn.disconnect(); } catch (e2: Exception) {}
if (code == 200 && body != null && body.length > 2 && !body.equals("null")) {
var o: org.json.JSONObject = org.json.JSONObject(body)
var vcStr: String = o.optString("versionCode", "0").trim()
var latest: Int = (if (vcStr.isEmpty()) 0 else Integer.parseInt(vcStr))
var size: Long = 0; try { size = o.optString("size", "0").trim().toLong(); } catch (e: Exception) {}
var parts: Int = 0; try { parts = Integer.parseInt(o.optString("parts", "0").trim()); } catch (e: Exception) {}
var msg: String = o.optString("msg", "")
if (latest > vc) {
handled = true
runOnUiThread({ try { showUpdateDialog(latest, size, parts, msg, next) } catch (e: Exception) { next.run() } })
}
}
} catch (e: Exception) {}
if (!handled) runOnUiThread({ try { sdkUpdateCheck(vc, next) } catch (e: Exception) { next.run() } })
} }).start();
} catch (e: Exception) { try { next.run(); } catch (e2: Exception) {} }
}

private fun showUpdateDialog(latest: Int, size: Long, parts: Int, msg: String, next: Next) {
var inApp: Boolean = (parts >= 1 && parts <= 200)
var body: String =   "إصدار جديد ("       + latest +       ") متاح الآن"       + ((if (size > 0)     " — الحجم: "       + Math.max(1, size / (1024 * 1024)) +       "MB"     else     ""    )) +       ".\n"       + ((if (!msg.isEmpty()) msg +       "\n"     else     ""    )) + (if (inApp)     "سيتم التحميل والتثبيت بعد موافقتك. إذا سُئلت عن السماح اختر «السماح»."     else     "سيتم فتح رابط التحميل بعد موافقتك.")
PremiumDialogBuilder152(this)
.setTitle(      "📥 تحديث جديد متوفر"      )
.setMessage(body)
.setPositiveButton(      "📥 تحديث الآن"      , DialogInterface.OnClickListener { d, w ->  if (inApp) downloadAndInstall(next); else { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(urlExternal))); } catch (e: Exception) {}; next.run(); } })
.setNegativeButton(      "لاحقاً"      , DialogInterface.OnClickListener { d, w ->  next.run(); })
.setCancelable(false)
.show();
}

private var urlExternal: String = ""

private fun sdkUpdateCheck(vc: Int, next: Next) {
try {
// سند احتياطي عبر SDK إن فشلت القراءة المباشرة
db!!.child(      "updates"      ).child(      "rabie_tv2"      ).get().addOnSuccessListener({ s ->
try {
if (s != null && s.exists()) {
var node = s.child(      "meta"      )
var vcStr: String = sval(node.child(      "versionCode"      ))
var latest: Int = (if (vcStr.isEmpty()) 0 else Integer.parseInt(vcStr))
var size: Long = 0; try { size = (sval(node.child(      "size"      ))).toLong(); } catch (e: Exception) {}
var parts: Int = 0; try { parts = Integer.parseInt(sval(node.child(      "parts"      ))); } catch (e: Exception) {}
var url: String = sval(s.child(      "url"      ))
var msg: String = sval(s.child(      "msg"      ))
if (latest > vc) { urlExternal = url; runOnUiThread({ try { showUpdateDialog(latest, size, parts, msg, next) } catch (e: Exception) { next.run() } }); return@addOnSuccessListener; }
}
} catch (e: Exception) {}
next.run();
}).addOnFailureListener({ e ->  next.run() });
} catch (e: Exception) { next.run(); }
}

private fun downloadAndInstall(next: Next) {
var box = android.widget.LinearLayout(this)
box.setOrientation(android.widget.LinearLayout.VERTICAL);
var p: Int = (18 * getResources().getDisplayMetrics().density).toInt()
box.setPadding(p, p, p, p);
var pb = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
pb.setMax(100); pb.setProgress(0); try { pb.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFE8D89A.toInt())) } catch (eT: Exception) {}
var st = android.widget.TextView(this)
st.setText(      "جاري تجهيز التحميل..."      );
st.setTextColor(0xFFF2F6FC.toInt()); st.setTextSize(14f); st.setPadding(0, p / 2, 0, 0);
box.addView(pb); box.addView(st);
var dlg: AlertDialog = PremiumDialogBuilder152(this)
.setTitle(      "📥 جاري تحميل التحديث"      )
.setView(box)
.setCancelable(false)
.create();
var gzOut: java.io.FileOutputStream = java.io.FileOutputStream(java.io.File(getCacheDir(), "rabie_update.gz"))
dlg.show();
// قراءة REST مباشرة — كل جزء من السيرفر حريفاً بلا كاش
Thread(object : Runnable { public override fun run() {
try {
var parts: Int = -1
var conn: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/meta.json").openConnection() as java.net.HttpURLConnection)
conn.setRequestMethod("GET"); conn.setConnectTimeout(8000); conn.setReadTimeout(8000)
if (conn.getResponseCode() == 200) { try { parts = Integer.parseInt(org.json.JSONObject(conn.getInputStream().bufferedReader().use { it.readText() }).optString("parts", "-1").trim()); } catch (e: Exception) { parts = -1; } }
try { conn.disconnect(); } catch (e2: Exception) {}
if (parts < 1 || parts > 200) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) {}; Toast.makeText(this@LoginActivity,       "⚠️ بيانات التحديث غير صالحة"      , Toast.LENGTH_LONG).show(); next.run(); }); return; }
var attempt: Int = 0
var i: Int = 0
while (i < parts) {
try {
var c2: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/part_"       + i +       ".json").openConnection() as java.net.HttpURLConnection)
c2.setRequestMethod("GET"); c2.setConnectTimeout(10000); c2.setReadTimeout(15000)
var b64: String = ""
if (c2.getResponseCode() == 200) b64 = c2.getInputStream().bufferedReader().use { it.readText() }
try { c2.disconnect(); } catch (e2: Exception) {}
b64 = b64.trim(); if (b64.startsWith("\"")) b64 = b64.substring(1); if (b64.endsWith("\"")) b64 = b64.substring(0, b64.length - 1)
if (b64.isEmpty() || b64.equals("null")) throw IllegalStateException("part empty")
var chunk: ByteArray = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP)
gzOut.write(chunk, 0, chunk.size);
var pct: Int = Math.min(99, (i + 1) * 100L / parts).toInt()
runOnUiThread({ try { pb.setProgress(pct); st.setText(      "التحميل: الجزء "       + (i + 1) +       " من "       + parts +       " ("       + pct +       "%)"      ); } catch (e: Exception) {} })
i++; attempt = 0
} catch (e: Exception) {
attempt++
if (attempt > 2) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) {}; Toast.makeText(this@LoginActivity,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }); return; }
Thread.sleep(1200);
}
}
runOnUiThread({ try { st.setText(      "✅ اكتمل — جاري التثبيت..."      ); } catch (e: Exception) {}; try { dlg.dismiss(); } catch (e: Exception) {}; try { gzOut.close() } catch (e2: Exception) {}; installApkFile(java.io.File(getCacheDir(), "rabie_update.gz"), next); });
} catch (e: Exception) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) {}; Toast.makeText(this@LoginActivity,       "⚠️ فشل التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }); }
} }).start();
}

private fun downloadPart(i: Int, total: Int, acc: java.io.ByteArrayOutputStream, dlg: AlertDialog, pb: android.widget.ProgressBar, st: android.widget.TextView, next: Next) { downloadPart(i, total, acc, dlg, pb, st, next, 0); }

private fun downloadPart(i: Int, total: Int, acc: java.io.ByteArrayOutputStream, dlg: AlertDialog, pb: android.widget.ProgressBar, st: android.widget.TextView, next: Next, attempt: Int) {
try {
db!!.child(      "updates"      ).child(      "rabie_tv2"      ).child(      "part_"       + i).get()
.addOnSuccessListener({ s ->
try {
var b64: String = sval(s)
if (b64.isEmpty()) throw IllegalStateException(      "part empty"      );
var chunk: ByteArray = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP)
acc.write(chunk, 0, chunk.size);
var pct: Int = Math.min(99, (i + 1) * 100L / total).toInt()
try { pb.setProgress(pct); st.setText(      "التحميل: الجزء "       + (i + 1) +       " من "       + total +       " ("       + pct +       "%)"      ); } catch (e: Exception) {}
if (i + 1 < total) downloadPart(i + 1, total, acc, dlg, pb, st, next);
else {
try { st.setText(      "✅ اكتمل — جاري التثبيت..."      ); } catch (e: Exception) {}
dlg.dismiss();
installApk(acc, next);
}
} catch (e: Exception) {
if (attempt < 2) { try { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ ->  downloadPart(i, total, acc, dlg, pb, st, next, attempt + 1) }, 1200); } catch (e: Exception) { try { dlg.dismiss(); } catch (e: Exception) {}; Toast.makeText(this,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }; return@addOnSuccessListener; }
try { dlg.dismiss(); } catch (e: Exception) {}
Toast.makeText(this,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show();
next.run();
}
})
.addOnFailureListener({ e ->
if (attempt < 2) { try { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ ->  downloadPart(i, total, acc, dlg, pb, st, next, attempt + 1) }, 1200); } catch (e: Exception) {}; return@addOnFailureListener; }
try { dlg.dismiss(); } catch (e: Exception) {}
Toast.makeText(this,       "⚠️ تعذر التحميل — تحقق من الإنترنت"      , Toast.LENGTH_LONG).show();
next.run();
});
} catch (e: Exception) { try { dlg.dismiss(); } catch (e: Exception) {}; next.run(); }
}

private fun installApkFile(gzFile: java.io.File, next: Next) {
try {
var out = java.io.File(getCacheDir(), "rabie_update.apk")
if (out.exists()) out.delete();
var gz = java.util.zip.GZIPInputStream(java.io.FileInputStream(gzFile))
var fos = java.io.FileOutputStream(out)
var buf: ByteArray = ByteArray(65536); var n: Int = 0
while (true) { n = gz.read(buf); if (n <= 0) break; fos.write(buf, 0, n) }
fos.close(); gz.close(); try { gzFile.delete() } catch (e2: Exception) {}
if (out.length() < 1000000) { Toast.makeText(this, "⚠️ ملف التحديث غير مكتمل — حاول مجدداً", Toast.LENGTH_LONG).show(); next.run(); return }
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (apkVc != -1 && apkVc <= curVc) { Toast.makeText(this, "✅ أنت مثبّت على أحدث إصدار (" + curVc + ")", Toast.LENGTH_LONG).show(); next.run(); return }
if (apkVc != -1 && apkVc > curVc) Toast.makeText(this, "⬆️ جاري تثبيت الإصدار " + apkVc, Toast.LENGTH_SHORT).show()
} catch (e: Exception) {}
installFromFile(out, next)
} catch (e: Exception) { Toast.makeText(this, "⚠️ فشل تجهيز التثبيت: " + e.message, Toast.LENGTH_LONG).show(); next.run() }
}

private fun installApk(acc: java.io.ByteArrayOutputStream, next: Next) {
try {
var out = java.io.File(getCacheDir(),       "rabie_update.apk"      )
if (out.exists()) out.delete();
var gz = java.util.zip.GZIPInputStream(java.io.ByteArrayInputStream(acc.toByteArray()))
var fos = java.io.FileOutputStream(out)
var buf: ByteArray = ByteArray(65536); var n: Int = 0;
while (true) { n = gz.read(buf); if (n <= 0) break; fos.write(buf, 0, n) };
fos.close(); gz.close();
if (out.length() < 1000000) { Toast.makeText(this,       "⚠️ ملف التحديث غير مكتمل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); return; }
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (apkVc != -1 && apkVc <= curVc) {
Toast.makeText(this,       "✅ أنت مثبّت على أحدث إصدار ("       + curVc +       ") — ملف التحديث المرفوع أقدم أو مطابق، لن يُعرض عليك مجدداً"      , Toast.LENGTH_LONG).show();
next.run(); return;
}
if (apkVc != -1 && apkVc > curVc) Toast.makeText(this,       "⬆️ جاري تثبيت الإصدار "       + apkVc +       " (المثبّت حالياً "       + curVc +       ")"      , Toast.LENGTH_LONG).show();
} catch (e: Exception) {}
installFromFile(out, next);
} catch (e: Exception) { Toast.makeText(this,       "⚠️ فشل تجهيز التثبيت: "       + e.message, Toast.LENGTH_LONG).show(); next.run(); }
}

private fun installFromFile(out: java.io.File?, next: Next?) {
try {
// أندرويد 8+: نطلب إذن التثبيت أولاً إن كان ناقصاً ثم نكمل تلقائياً عند العودة
if (android.os.Build.VERSION.SDK_INT >= 26) {
var granted: Boolean = false
try { granted = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) {}
if (!granted) {
pendingInstallFile = out; pendingNext = next;
var sp: Intent = Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse(      "package:"       + getPackageName()))
sp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
try { startActivityForResult(sp, 7001); } catch (e: Exception) {
try { var g: Intent = Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS); g.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivityForResult(g, 7001); } catch (e: Exception) { showInstallReadyDialog(out, next); }
}
Toast.makeText(this,       "🔐 فعّل «السماح من هذا المصدر» لتطبيق Rabie Pro ثم ارجع — ستفتح شاشة التثبيت تلقائياً"      , Toast.LENGTH_LONG).show();
return;
}
}
var uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() +       ".fileprovider"      , out!!)
var i: Intent = Intent(Intent.ACTION_VIEW)
i.setDataAndType(uri,       "application/vnd.android.package-archive"      );
i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK);
pendingInstallFile = null;
// 🔑 الإصلاح الجذري: ننتظر عودة المستخدم من شاشة التثبيت — لا ننتقل للرئيسية فتغطي المثبت
try { startActivityForResult(i, 7002); return; }
catch (e: Exception) {
try {
var i2: Intent = Intent(Intent.ACTION_INSTALL_PACKAGE)
i2.setDataAndType(uri,       "application/vnd.android.package-archive"      );
i2.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK);
startActivityForResult(i2, 7002);
return;
} catch (e: Exception) {
pendingInstallFile = out; pendingNext = next;
showInstallReadyDialog(out, next);
}
}
} catch (e: Exception) { Toast.makeText(this,       "⚠️ فشل تجهيز التثبيت: "       + e.message, Toast.LENGTH_LONG).show(); if (next != null) next.run(); }
}

private fun showInstallReadyDialog(out: java.io.File?, next: Next?) {
try {
PremiumDialogBuilder152(this)
.setTitle(      "📦 التحديث جاهز للتثبيت"      )
.setMessage(      "تم تحميل التحديث بنجاح. اضغط «تثبيت الآن» لإكمال التحديث."      )
.setPositiveButton(      "📥 تثبيت الآن"      , DialogInterface.OnClickListener { d, w ->  try { d.dismiss(); } catch (e: Exception) {}; installFromFile(out, next); })
.setNeutralButton(      "🔐 منح الإذن"      , DialogInterface.OnClickListener { d, w ->  try {
var sp: Intent = Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse(      "package:"       + getPackageName()))
sp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
startActivityForResult(sp, 7001);
} catch (e: Exception) { if (next != null) next.run(); } })
.setNegativeButton(      "لاحقاً"      , DialogInterface.OnClickListener { d, w ->  pendingInstallFile = null; pendingNext = null; if (next != null) next.run(); })
.setCancelable(false)
.show();
} catch (e: Exception) { if (next != null) next.run(); }
}


protected override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
super.onActivityResult(requestCode, resultCode, data);
if (requestCode == 7001) {
// عودة من شاشة منح الإذن: أكمل التثبيت فوراً إن مُنح، أو أظهر حوار الإعادة
try {
if (pendingInstallFile != null) {
var granted: Boolean = false
try { if (android.os.Build.VERSION.SDK_INT >= 26) granted = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) {}
var f: java.io.File? = pendingInstallFile; var nx: Any? = pendingNext
if (granted) {
installFromFile(f,(if (nx is Next) nx as Next else null));
} else {
Toast.makeText(this,       "⛔ لم يُمنح إذن التثبيت — اضغط «تثبيت الآن» ثم فعّل السماح"      , Toast.LENGTH_LONG).show();
showInstallReadyDialog(f,(if (nx is Next) nx as Next else null));
}
}
} catch (e: Exception) {}
} else if (requestCode == 7002) {
// عودة من شاشة المثبّت (تثبيت أو إلغاء): نكمل التطبيق طبيعياً
var nx: Any? = pendingNext
pendingNext = null;
pendingInstallFile = null;
if (nx is Next) (nx as Next).run();
}
}

private fun startWatchdog(failOpen: Boolean) {
stopWatchdog();
watchdog = Runnable { ->
if (done || busy == false) return@Runnable;
done = true;
if (failOpen) { busy = false; refreshUi(); goHome(); }
else fail(      "⏳ الشبكة ضعيفة — تحقق من الإنترنت وحاول مجدداً"      );
};
handler.postDelayed(watchdog, 25000);
}

private fun stopWatchdog() { try { if (this@LoginActivity::watchdog.isInitialized) handler.removeCallbacks(watchdog); } catch (e: Exception) {} }

private fun goHome() {
busy = false;
try {
startActivity(Intent(this, HomeActivity::class.java));
overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
finish();
} catch (e: Exception) { Toast.makeText(this,       "❌ خطأ: "       + e.message, Toast.LENGTH_SHORT).show(); }
}

private fun endSession(msg: String) {
var u: String? = prefs.getString(      "username"      ,       ""      ) ?:     ""  
prefs.edit().clear().apply();
busy = false;
refreshUi();
if (this@LoginActivity::edtUser.isInitialized && !u!!.isEmpty()) edtUser.setText(u);
if (this@LoginActivity::edtPass.isInitialized) edtPass.setText(      ""      );
showError(msg);
}

private fun expiryOk(expiry: String): Boolean {
// يدعم: 2026-12-31 و 15-09-2026 و 15/09/2026 و 15.09.2026
try {
if (expiry == null || expiry.trim().isEmpty()) return true;
var s: String = expiry.trim().replace(      "."      ,       "-"      ).replace(      "/"      ,       "-"      ).replace(      " "      ,       ""      )
var p: Array<String> = s.split("-").toTypedArray()
if (p.size != 3) return true;
var a: Int = Integer.parseInt(p[0]); var b: Int = Integer.parseInt(p[1]); var c: Int = Integer.parseInt(p[2])
var year: Int = 0
var month: Int = 0
var day: Int = 0
if (p[0].length == 4 || a > 31) { year = a; month = b; day = c; }
else { day = a; month = b; year = c; }
if (month < 1 || month > 12 || day < 1 || day > 31 || year < 2000 || year > 2100) return true;
var exp = java.util.Calendar.getInstance()
exp.clear();
exp.set(year, month - 1, day, 23, 59, 59);
return System.currentTimeMillis() <= exp.getTimeInMillis();
} catch (e: Exception) { return true; }
}

private fun sval(c: DataSnapshot): String { try { var v: Any? = c.getValue(); return(if (v == null)     ""     else java.util.Objects.toString(v).trim()); } catch (e: Exception) { return       ""      ; } }

private fun friendly(m: String): String {
if (m == null) return       "تحقق من الإنترنت"      ;
if (m.contains(      "PERMISSION"      )) return       "صلاحيات قاعدة البيانات مرفوضة"      ;
if (m.contains(      "timeout"      ) || m.contains(      "UNAVAILABLE"      ) || m.contains(      "network"      )) return       "تحقق من الإنترنت"      ;
return(if (m.length > 80) m.substring(0, 80) else m);
}

private fun fail(msg: String) { busy = false; refreshUi(); showError(msg); }

private fun showError(msg: String) {
if (!this@LoginActivity::txtError.isInitialized) return;
try {
if (msg == null || msg.isEmpty()) { txtError.setVisibility(View.GONE); return; }
txtError.setText(msg);
txtError.setVisibility(View.VISIBLE);
} catch (e: Exception) {}
}

private fun refreshUi() {
var b: Boolean = busy
if (this@LoginActivity::progress.isInitialized) progress.setVisibility((if (b) View.VISIBLE else View.GONE));
if (this@LoginActivity::btnLogin.isInitialized) btnLogin.setEnabled(!b);
if (this@LoginActivity::edtUser.isInitialized) edtUser.setEnabled(!b);
if (this@LoginActivity::edtPass.isInitialized) edtPass.setEnabled(!b);
}

private fun setupFocusGlow() {
// إبراز واضح للعنصر المحدد بالريموت
try {
var l: View.OnFocusChangeListener = View.OnFocusChangeListener { v, has ->  try { v.setScaleX((if (has) 1.05f else 1f)); v.setScaleY((if (has) 1.05f else 1f)); v.setAlpha((if (has) 1f else 0.88f)); } catch (e: Exception) {} }
if (this@LoginActivity::btnLogin.isInitialized) btnLogin.setOnFocusChangeListener(l);
if (this@LoginActivity::btnEye.isInitialized) btnEye.setOnFocusChangeListener(l);
} catch (e: Exception) {}
}

private fun showUnifiedExitDialog() {
exitDialog154 = ExitConfirm154.show(this, exitDialog154)
}

private fun isTV(): Boolean {
try { var um: UiModeManager = getSystemService(UI_MODE_SERVICE) as UiModeManager; return um != null && um.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION; } catch (e: Exception) { return false; }
}

private fun hideSystemUI() {
try { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN); } catch (e: Exception) {}
}

 protected override fun onResume() { super.onResume(); hideSystemUI(); }

 public override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideSystemUI(); }

 public override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
// الرجوع لا يخرج من التطبيق: تصغير فقط
if (keyCode == KeyEvent.KEYCODE_BACK) { if (event.repeatCount == 0) showUnifiedExitDialog(); return true; }
return super.onKeyDown(keyCode, event);
}
}
