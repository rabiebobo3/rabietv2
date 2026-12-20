package com.rabie.tv2.features.login

import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.DataSnapshot
import java.util.Locale
import java.util.UUID

import com.rabie.tv2.features.updates.LoginContinuation191 as Next
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.account.AccountAdmission191
import com.rabie.tv2.domain.sources.*
/** Screen-independent login/session state. Views are never stored here. */
internal class LoginAuthState191 {
    internal lateinit var prefs: SharedPreferences
    internal var db: DatabaseReference? = null
    internal var busy = false
    internal var done = false
    internal var loginPass = ""
    internal val handler = Handler(Looper.getMainLooper())
    internal var watchdog: Runnable? = null
}

/** The only channel from the authentication flow back to the login screen. */
internal interface LoginAuthUi191 {
    fun credentials(): Pair<String, String>
    fun busyChanged(busy: Boolean)
    fun error(message: String)
    fun authenticated(message: String)
    fun sessionRejected(message: String, restoreUser: String?)
    fun navigateHome()
    fun requestNotificationPermission()
}

/** Firebase admission, session token, server binding and watchdog policy. */
internal class LoginAuthController191(private val state: LoginAuthState191, private val ui: LoginAuthUi191) {
internal fun doLogin() {
if (state.busy) return;
var user: String = ui.credentials().first
var pass: String = ui.credentials().second
if (user.isEmpty() || pass.isEmpty()) { ui.error(      "⚠️ أدخل اسم المستخدم وكلمة المرور"      ); return; }
if (state.db == null) { ui.error(      "⚠️ تعذر تهيئة Firebase"      ); return; }
state.loginPass = pass;
state.busy = true; state.done = false;
ui.busyChanged(state.busy);
ui.error(      ""      );
startWatchdog(false);
try {
state.db!!.child(      "users"      ).child(user).get()
.addOnSuccessListener({ snap ->
if (state.done) return@addOnSuccessListener; state.done = true; stopWatchdog();
try {
if (snap == null || !snap.exists()) { fail(      "❌ اسم المستخدم غير موجود"      ); return@addOnSuccessListener; }
var dbPass: String = firebaseString191(snap.child(      "password"      ))
var blockedS: String = firebaseString191(snap.child(      "blocked"      )).toLowerCase(Locale.US)
var expiry: String = firebaseString191(snap.child(      "expiry"      ))
var serverId: String = firebaseString191(snap.child(      "server_id"      ))
val rejection = com.rabie.tv2.domain.account.AccountAdmission191.login(dbPass, pass, blockedS, expiry)
if (rejection != null) {
    fail(when (rejection) {
        com.rabie.tv2.domain.account.AccountAdmission191.Rejection.MISSING_PASSWORD -> "❌ كلمة المرور غير معرفة في قاعدة البيانات"
        com.rabie.tv2.domain.account.AccountAdmission191.Rejection.WRONG_PASSWORD -> "❌ كلمة المرور غير صحيحة"
        com.rabie.tv2.domain.account.AccountAdmission191.Rejection.BLOCKED -> "⛔ هذا الحساب محظور، تواصل مع الإدارة"
        else -> "⏰ انتهى الاشتراك بتاريخ " + expiry + " — تواصل مع الإدارة"
    })
    return@addOnSuccessListener
}
// منع مشاركة الحساب: إنشاء رمز جلسة جديد يبطل الجلسات الأخرى
var token: String = UUID.randomUUID().toString()
try { state.db!!.child(      "sessions"      ).child(user).setValue(token); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
fetchServerAndProceed(user, serverId, token);
} catch (e: Exception) { fail(      "⚠️ خطأ: "       + e.javaClass.simpleName); }
})
.addOnFailureListener({ e ->  if (state.done) return@addOnFailureListener; state.done = true; stopWatchdog(); fail(      "⚠️ تعذر الاتصال: "       + friendly(e.message!!)); });
} catch (e: Exception) { state.done = true; stopWatchdog(); fail(      "⚠️ "       + e.message); }
}

internal fun revalidateSession() {
// فحص الحساب في كل فتح للتطبيق: حظر/انتهاء/حذف/كلمة مرور/استخدام على جهاز آخر
var u: String? = state.prefs.getString(      "username"      ,       ""      ) ?:     ""  
if (u!!.isEmpty() || state.db == null) { ui.navigateHome(); return; }
state.busy = true; state.done = false;
ui.busyChanged(state.busy);
startWatchdog(true);
try {
state.db!!.child(      "users"      ).child(u).get()
.addOnSuccessListener({ snap ->
if (state.done) return@addOnSuccessListener; state.done = true; stopWatchdog();
try {
if (snap == null || !snap.exists()) { endSession(      "⛔ الحساب لم يعد موجوداً في قاعدة البيانات"      ); return@addOnSuccessListener; }
var b: String = firebaseString191(snap.child(      "blocked"      )).toLowerCase(Locale.US)
var ex: String = firebaseString191(snap.child(      "expiry"      ))
var p: String = firebaseString191(snap.child(      "password"      ))
val saved = state.prefs.getString("password", "") ?: ""
val rejection = com.rabie.tv2.domain.account.AccountAdmission191.session(p, saved, b, ex)
if (rejection != null) {
    endSession(when (rejection) {
        com.rabie.tv2.domain.account.AccountAdmission191.Rejection.BLOCKED -> "⛔ تم حظر هذا الحساب، تواصل مع الإدارة"
        com.rabie.tv2.domain.account.AccountAdmission191.Rejection.EXPIRED -> "⏰ انتهى الاشتراك بتاريخ " + ex + " — تواصل مع الإدارة"
        else -> "🔁 تم تغيير كلمة المرور، سجّل الدخول من جديد"
    })
    return@addOnSuccessListener
}
var sid: String = firebaseString191(snap.child(      "server_id"      ))
refreshBindingAndCheckToken(u, sid);
} catch (e: Exception) { ui.navigateHome(); }
})
.addOnFailureListener({ e ->  if (state.done) return@addOnFailureListener; state.done = true; stopWatchdog(); ui.navigateHome(); });
} catch (e: Exception) { state.done = true; stopWatchdog(); ui.navigateHome(); }
}

private fun checkSessionToken(u: String) {
// مقارنة رمز الجلسة: إذا دخل بنفس الحساب من جهاز آخر يُفصل هذا الجهاز
try {
state.db!!.child(      "sessions"      ).child(u).get()
.addOnSuccessListener({ s ->
var remote: String = firebaseString191(s)
var local: String? = state.prefs.getString(      "session_token"      ,       ""      ) ?:     ""  
if (!remote.isEmpty() && !local!!.isEmpty() && !remote.equals(local)) { endSession(      "👥 هذا الحساب مفتوح على جهاز آخر"      ); return@addOnSuccessListener; }
if (remote.isEmpty() && !local!!.isEmpty()) { try { state.db!!.child(      "sessions"      ).child(u).setValue(local); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
// Home already checks updates asynchronously; do not gate entry on a second check.
ui.navigateHome();
})
.addOnFailureListener({ e ->  ui.navigateHome() });
} catch (e: Exception) { ui.navigateHome(); }
}

private fun fetchServerAndProceed(user: String, serverId: String, token: String) {
if (serverId == null || serverId.isEmpty()) { fetchSettingsAndFinish(user, token); return; }
resolveAndFetch(serverId, { ->  fetchSettingsAndFinish(user, token) });
}



private fun resolveAndFetch(sid: String, next: Next) {
try {
state.db!!.child(      "servers"      ).child(sid).get().addOnSuccessListener({ s ->
var exists: Boolean = s != null && s.exists()
var alt: String = (if (sid.matches(Regex("\\d+"))) (      "server"       + sid) else     ""    )
if (!exists && !alt.isEmpty()) {
try {
state.db!!.child(      "servers"      ).child(alt).get().addOnSuccessListener({ s2 ->  handleServerSnap(s2, alt, next) }).addOnFailureListener({ e ->  next.run() });
} catch (e: Exception) { next.run(); }
} else handleServerSnap(s, sid, next);
}).addOnFailureListener({ e ->  next.run() });
} catch (e: Exception) { next.run(); }
}

private fun handleServerSnap(s: DataSnapshot, id: String, next: Next) {
try {
if (s != null && s.exists()) {
savePendingServer(s, id);
var newHash: String = java.util.Objects.toString(state.prefs.getString(      "pending_server"      ,       ""      ) .hashCode())
var oldHash: String? = state.prefs.getString(      "fb_server_hash"      ,       ""      ) ?:     ""  
var oldSid: String? = state.prefs.getString(      "fb_server_id"      ,       ""      ) ?:     ""  
state.prefs.edit().putString(      "fb_server_id"      , id).putString(      "fb_server_hash"      , newHash).apply();
if (newHash.equals(oldHash) && oldSid!!.equals(id)) state.prefs.edit().remove(      "pending_server"      ).apply();
} else {
state.prefs.edit().putString(      "fb_server_id"      ,       ""      ).remove(      "pending_server"      ).apply();
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
next.run();
}

private fun refreshBindingAndCheckToken(u: String, sid: String) {
if (sid == null || sid.isEmpty()) {
state.prefs.edit().putString(      "fb_server_id"      ,       ""      ).apply();
try {
state.db!!.child(      "settings"      ).child(      "m3u_url"      ).get().addOnSuccessListener({ s ->
try {
var m3u: String = firebaseString191(s)
if (!m3u.isEmpty()) {
var o = org.json.JSONObject()
o.put(      "type"      ,       "m3u"      ); o.put(      "url"      , m3u); o.put(      "name"      ,       "قائمة RabiePro"      );
state.prefs.edit().putString(      "pending_server"      , o.toString()).apply();
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
checkSessionToken(u);
}).addOnFailureListener({ e ->  checkSessionToken(u) });
} catch (e: Exception) { checkSessionToken(u); }
return;
}
resolveAndFetch(sid, { ->  checkSessionToken(u) });
}

private fun savePendingServer(s: DataSnapshot, serverId: String) {
var type: String = firebaseString191(s.child(      "type"      ))
var o = org.json.JSONObject()
o.put(      "name"      ,(if (!firebaseString191(s.child(      "name"      )).isEmpty()) firebaseString191(s.child(      "name"      )) else     "سيرفر RabiePro"    ));
if (type.equals(      "xtream"      , ignoreCase = true)) {
o.put(      "type"      ,       "xtream"      );
o.put(      "url"      , firebaseString191(s.child(      "url"      )));
o.put(      "username"      , firebaseString191(s.child(      "username"      )));
o.put(      "password"      , firebaseString191(s.child(      "password"      )));
} else if (type.equals(      "mac"      , ignoreCase = true)) {
o.put(      "type"      ,       "mac"      );
o.put(      "url"      , firebaseString191(s.child(      "portal"      )));
o.put(      "mac"      , firebaseString191(s.child(      "mac"      )));
} else {
o.put(      "type"      ,       "m3u"      );
o.put(      "url"      , firebaseString191(s.child(      "url"      )));
}
state.prefs.edit().putString(      "pending_server"      , o.toString()).apply();
}

private fun fetchSettingsAndFinish(user: String, token: String) {
try {
state.db!!.child(      "settings"      ).get().addOnSuccessListener({ s ->
try {
if (s != null && s.exists()) {
var msg: String = firebaseString191(s.child(      "msg"      ))
var m3u: String = firebaseString191(s.child(      "m3u_url"      ))
if (!msg.isEmpty()) state.prefs.edit().putString(      "welcome_msg"      , msg).apply();
if (state.prefs.getString(      "pending_server"      ,       ""      )!!.isEmpty() && state.prefs.getString(      "fb_server_id"      ,       ""      )!!.isEmpty() && !m3u.isEmpty()) {
var o = org.json.JSONObject()
o.put(      "type"      ,       "m3u"      ); o.put(      "url"      , m3u); o.put(      "name"      ,       "قائمة RabiePro"      );
state.prefs.edit().putString(      "pending_server"      , o.toString()).apply();
}
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
finishLogin(user, token);
}).addOnFailureListener({ e ->  finishLogin(user, token) });
} catch (e: Exception) { finishLogin(user, token); }
}

private fun finishLogin(user: String, token: String) {
state.busy = false; state.done = true; stopWatchdog();
state.prefs.edit().putBoolean(      "logged_in"      , true).putString(      "username"      , user).putString(      "password"      , state.loginPass).putString(      "session_token"      ,(if (token == null)     ""     else token)).apply();
ui.authenticated("✅ أهلاً " + user + " — تم الدخول بنجاح");
// Home already checks updates asynchronously; do not gate entry on a second check.
ui.navigateHome();
}

private fun startWatchdog(failOpen: Boolean) {
stopWatchdog();
state.watchdog = Runnable { ->
if (state.done || state.busy == false) return@Runnable;
state.done = true;
if (failOpen) { state.busy = false; ui.busyChanged(state.busy); ui.navigateHome(); }
else fail(      "⏳ الشبكة ضعيفة — تحقق من الإنترنت وحاول مجدداً"      );
};
state.watchdog?.let { state.handler.postDelayed(it, 25000) };
}

private fun stopWatchdog() { try { state.watchdog?.let(state.handler::removeCallbacks); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }

private fun endSession(msg: String) {
var u: String? = state.prefs.getString(      "username"      ,       ""      ) ?:     ""  
state.prefs.edit().clear().apply();
state.busy = false;
ui.busyChanged(state.busy);
ui.sessionRejected(msg, u);
}


private fun friendly(m: String): String {
if (m == null) return       "تحقق من الإنترنت"      ;
if (m.contains(      "PERMISSION"      )) return       "صلاحيات قاعدة البيانات مرفوضة"      ;
if (m.contains(      "timeout"      ) || m.contains(      "UNAVAILABLE"      ) || m.contains(      "network"      )) return       "تحقق من الإنترنت"      ;
return(if (m.length > 80) m.substring(0, 80) else m);
}

private fun fail(msg: String) { state.busy = false; ui.busyChanged(state.busy); ui.error(msg); }

}
