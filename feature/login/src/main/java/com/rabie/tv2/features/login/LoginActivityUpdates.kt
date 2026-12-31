package com.rabie.tv2.features.login

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.settings.updates.UpdateArchive
import com.rabie.tv2.core.settings.updates.UpdateInput
import com.rabie.tv2.core.settings.updates.UpdatePackageVerifier
import com.rabie.tv2.domain.updates.UpdatePolicy191

private typealias UpdateNext191 = LoginContinuation191

private fun updateFirebaseString191(snapshot: com.google.firebase.database.DataSnapshot): String =
    try { snapshot.getValue()?.toString()?.trim().orEmpty() }
    catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error); "" }
// Update feature extracted without changing the original flow.
internal fun LoginUpdateBinding191.checkForUpdate(next: UpdateNext191) {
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
if (code == 200) { body = com.rabie.tv2.core.settings.updates.UpdateInput.readUtf8(conn.getInputStream()); }
try { conn.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
if (code == 200 && body != null && body.length > 2 && !body.equals("null")) {
var o: org.json.JSONObject = org.json.JSONObject(body)
var vcStr: String = o.optString("versionCode", "0").trim()
var latest: Int = (if (vcStr.isEmpty()) 0 else Integer.parseInt(vcStr))
var size: Long = 0; try { size = o.optString("size", "0").trim().toLong(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var parts: Int = 0; try { parts = Integer.parseInt(o.optString("parts", "0").trim()); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var msg: String = o.optString("msg", "")
if (latest > vc) {
handled = true
runOnUiThread({ try { showUpdateDialog(latest, size, parts, msg, next) } catch (e: Exception) { next.run() } })
}
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
if (!handled) runOnUiThread({ try { sdkUpdateCheck(vc, next) } catch (e: Exception) { next.run() } })
} }).start();
} catch (e: Exception) { try { next.run(); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) } }
}

internal fun LoginUpdateBinding191.showUpdateDialog(latest: Int, size: Long, parts: Int, msg: String, next: UpdateNext191) {
var inApp: Boolean = UpdatePolicy191.isInAppPartsValid(parts)
var body: String = UpdatePolicy191.formatUpdateDialogMessage(
    latest,
    size,
    parts,
    msg,
    "سيتم التحميل والتثبيت بعد موافقتك. إذا سُئلت عن السماح اختر «السماح».",
    "سيتم فتح رابط التحميل بعد موافقتك."
)
themedDialogBuilder()
.setTitle(      "📥 تحديث جديد متوفر"      )
.setMessage(body)
.setPositiveButton(      "📥 تحديث الآن"      , DialogInterface.OnClickListener { d, w ->  if (inApp) downloadAndInstall(next); else { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(com.rabie.tv2.core.settings.updates.UpdateInput.requireHttps(state.urlExternal)))); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; next.run(); } })
.setNegativeButton(      "لاحقاً"      , DialogInterface.OnClickListener { d, w ->  next.run(); })
.setCancelable(false)
.show();
}

internal fun LoginUpdateBinding191.sdkUpdateCheck(vc: Int, next: UpdateNext191) {
try {
// سند احتياطي عبر SDK إن فشلت القراءة المباشرة
db!!.child(      "updates"      ).child(      "rabie_tv2"      ).get().addOnSuccessListener({ s ->
try {
if (s != null && s.exists()) {
var node = s.child(      "meta"      )
var vcStr: String = updateFirebaseString191(node.child(      "versionCode"      ))
var latest: Int = (if (vcStr.isEmpty()) 0 else Integer.parseInt(vcStr))
var size: Long = 0; try { size = (updateFirebaseString191(node.child(      "size"      ))).toLong(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var parts: Int = 0; try { parts = Integer.parseInt(updateFirebaseString191(node.child(      "parts"      ))); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var url: String = updateFirebaseString191(s.child(      "url"      ))
var msg: String = updateFirebaseString191(s.child(      "msg"      ))
if (latest > vc) { state.urlExternal = url; runOnUiThread({ try { showUpdateDialog(latest, size, parts, msg, next) } catch (e: Exception) { next.run() } }); return@addOnSuccessListener; }
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
next.run();
}).addOnFailureListener({ e ->  next.run() });
} catch (e: Exception) { next.run(); }
}

internal fun LoginUpdateBinding191.downloadAndInstall(next: UpdateNext191) {
var box = android.widget.LinearLayout(this)
box.setOrientation(android.widget.LinearLayout.VERTICAL);
var p: Int = (18 * getResources().getDisplayMetrics().density).toInt()
box.setPadding(p, p, p, p);
var pb = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
pb.setMax(100); pb.setProgress(0); try { pb.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFE8D89A.toInt())) } catch (eT: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eT) }
var st = android.widget.TextView(this)
st.setText(      "جاري تجهيز التحميل..."      );
st.setTextColor(0xFFF2F6FC.toInt()); st.setTextSize(14f); st.setPadding(0, p / 2, 0, 0);
box.addView(pb); box.addView(st);
var dlg: AlertDialog = themedDialogBuilder()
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
if (conn.getResponseCode() == 200) { try { parts = Integer.parseInt(org.json.JSONObject(com.rabie.tv2.core.settings.updates.UpdateInput.readUtf8(conn.getInputStream())).optString("parts", "-1").trim()); } catch (e: Exception) { parts = -1; } }
try { conn.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
if (!UpdatePolicy191.isInAppPartsValid(parts)) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@downloadAndInstall,       "⚠️ بيانات التحديث غير صالحة"      , Toast.LENGTH_LONG).show(); next.run(); }); return; }
var attempt: Int = 0
var i: Int = 0
while (i < parts) {
try {
var c2: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/part_"       + i +       ".json").openConnection() as java.net.HttpURLConnection)
c2.setRequestMethod("GET"); c2.setConnectTimeout(10000); c2.setReadTimeout(15000)
var b64: String = ""
if (c2.getResponseCode() == 200) b64 = com.rabie.tv2.core.settings.updates.UpdateInput.readUtf8(c2.getInputStream())
try { c2.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
val cleanB64 = UpdatePolicy191.cleanBase64Part(b64) ?: throw IllegalStateException("part empty")
var chunk: ByteArray = android.util.Base64.decode(cleanB64, android.util.Base64.NO_WRAP)
gzOut.write(chunk, 0, chunk.size);
var pct: Int = UpdatePolicy191.partProgressPercent(i, parts)
runOnUiThread({ try { pb.setProgress(pct); st.setText(      "التحميل: الجزء "       + (i + 1) +       " من "       + parts +       " ("       + pct +       "%)"      ); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
i++; attempt = 0
} catch (e: Exception) {
attempt++
if (attempt > 2) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@downloadAndInstall,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }); return; }
Thread.sleep(1200);
}
}
runOnUiThread({ try { st.setText(      "✅ اكتمل — جاري التثبيت..."      ); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; try { gzOut.close() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }; installApkFile(java.io.File(getCacheDir(), "rabie_update.gz"), next); });
} catch (e: Exception) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@downloadAndInstall,       "⚠️ فشل التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }); }
} }).start();
}

internal fun LoginUpdateBinding191.downloadPart(i: Int, total: Int, acc: java.io.ByteArrayOutputStream, dlg: AlertDialog, pb: android.widget.ProgressBar, st: android.widget.TextView, next: UpdateNext191) { downloadPart(i, total, acc, dlg, pb, st, next, 0); }

internal fun LoginUpdateBinding191.downloadPart(i: Int, total: Int, acc: java.io.ByteArrayOutputStream, dlg: AlertDialog, pb: android.widget.ProgressBar, st: android.widget.TextView, next: UpdateNext191, attempt: Int) {
try {
db!!.child(      "updates"      ).child(      "rabie_tv2"      ).child(      "part_"       + i).get()
.addOnSuccessListener({ s ->
try {
var b64: String = updateFirebaseString191(s)
if (b64.isEmpty()) throw IllegalStateException(      "part empty"      );
var chunk: ByteArray = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP)
acc.write(chunk, 0, chunk.size);
var pct: Int = UpdatePolicy191.partProgressPercent(i, total)
try { pb.setProgress(pct); st.setText(      "التحميل: الجزء "       + (i + 1) +       " من "       + total +       " ("       + pct +       "%)"      ); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
if (i + 1 < total) downloadPart(i + 1, total, acc, dlg, pb, st, next);
else {
try { st.setText(      "✅ اكتمل — جاري التثبيت..."      ); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
dlg.dismiss();
installApk(acc, next);
}
} catch (e: Exception) {
if (attempt < 2) { try { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ ->  downloadPart(i, total, acc, dlg, pb, st, next, attempt + 1) }, 1200); } catch (e: Exception) { try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; Toast.makeText(this,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }; return@addOnSuccessListener; }
try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
Toast.makeText(this,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show();
next.run();
}
})
.addOnFailureListener({ e ->
if (attempt < 2) { try { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ ->  downloadPart(i, total, acc, dlg, pb, st, next, attempt + 1) }, 1200); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return@addOnFailureListener; }
try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
Toast.makeText(this,       "⚠️ تعذر التحميل — تحقق من الإنترنت"      , Toast.LENGTH_LONG).show();
next.run();
});
} catch (e: Exception) { try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; next.run(); }
}

internal fun LoginUpdateBinding191.installApkFile(gzFile: java.io.File, next: UpdateNext191) {
try {
var out = java.io.File(getCacheDir(), "rabie_update.apk")
if (out.exists()) out.delete();
com.rabie.tv2.core.settings.updates.UpdateArchive.unpack(java.io.FileInputStream(gzFile), out); try { gzFile.delete() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
if (!UpdatePolicy191.isApkFileComplete(out.length())) { Toast.makeText(this, "⚠️ ملف التحديث غير مكتمل — حاول مجدداً", Toast.LENGTH_LONG).show(); next.run(); return }
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (!UpdatePolicy191.isApkNewerThanInstalled(apkVc, curVc)) { Toast.makeText(this, "✅ أنت مثبّت على أحدث إصدار (" + curVc + ")", Toast.LENGTH_LONG).show(); next.run(); return }
if (apkVc != -1 && apkVc > curVc) Toast.makeText(this, "⬆️ جاري تثبيت الإصدار " + apkVc, Toast.LENGTH_SHORT).show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
installFromFile(out, next)
} catch (e: Exception) { Toast.makeText(this, "⚠️ فشل تجهيز التثبيت: " + e.message, Toast.LENGTH_LONG).show(); next.run() }
}

internal fun LoginUpdateBinding191.installApk(acc: java.io.ByteArrayOutputStream, next: UpdateNext191) {
try {
var out = java.io.File(getCacheDir(),       "rabie_update.apk"      )
if (out.exists()) out.delete();
com.rabie.tv2.core.settings.updates.UpdateArchive.unpack(java.io.ByteArrayInputStream(acc.toByteArray()), out);
if (!UpdatePolicy191.isApkFileComplete(out.length())) { Toast.makeText(this,       "⚠️ ملف التحديث غير مكتمل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); return; }
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (!UpdatePolicy191.isApkNewerThanInstalled(apkVc, curVc)) {
Toast.makeText(this,       "✅ أنت مثبّت على أحدث إصدار ("       + curVc +       ") — ملف التحديث المرفوع أقدم أو مطابق، لن يُعرض عليك مجدداً"      , Toast.LENGTH_LONG).show();
next.run(); return;
}
if (apkVc != -1 && apkVc > curVc) Toast.makeText(this,       "⬆️ جاري تثبيت الإصدار "       + apkVc +       " (المثبّت حالياً "       + curVc +       ")"      , Toast.LENGTH_LONG).show();
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
installFromFile(out, next);
} catch (e: Exception) { Toast.makeText(this,       "⚠️ فشل تجهيز التثبيت: "       + e.message, Toast.LENGTH_LONG).show(); next.run(); }
}

internal fun LoginUpdateBinding191.installFromFile(out: java.io.File?, next: UpdateNext191?) {
try {
com.rabie.tv2.core.settings.updates.UpdatePackageVerifier.verify(this, out)

// أندرويد 8+: نطلب إذن التثبيت أولاً إن كان ناقصاً ثم نكمل تلقائياً عند العودة
if (android.os.Build.VERSION.SDK_INT >= 26) {
var granted: Boolean = false
try { granted = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
if (!granted) {
state.pendingInstallFile = out; state.pendingNext = next;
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
state.pendingInstallFile = null;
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
state.pendingInstallFile = out; state.pendingNext = next;
showInstallReadyDialog(out, next);
}
}
} catch (e: Exception) { Toast.makeText(this,       "⚠️ فشل تجهيز التثبيت: "       + e.message, Toast.LENGTH_LONG).show(); if (next != null) next.run(); }
}

internal fun LoginUpdateBinding191.showInstallReadyDialog(out: java.io.File?, next: UpdateNext191?) {
try {
themedDialogBuilder()
.setTitle(      "📦 التحديث جاهز للتثبيت"      )
.setMessage(      "تم تحميل التحديث بنجاح. اضغط «تثبيت الآن» لإكمال التحديث."      )
.setPositiveButton(      "📥 تثبيت الآن"      , DialogInterface.OnClickListener { d, w ->  try { d.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; installFromFile(out, next); })
.setNeutralButton(      "🔐 منح الإذن"      , DialogInterface.OnClickListener { d, w ->  try {
var sp: Intent = Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse(      "package:"       + getPackageName()))
sp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
startActivityForResult(sp, 7001);
} catch (e: Exception) { if (next != null) next.run(); } })
.setNegativeButton(      "لاحقاً"      , DialogInterface.OnClickListener { d, w ->  state.pendingInstallFile = null; state.pendingNext = null; if (next != null) next.run(); })
.setCancelable(false)
.show();
} catch (e: Exception) { if (next != null) next.run(); }
}


/** Install-flow result handling; the login screen only forwards the code. */
fun LoginUpdateBinding191.result191(requestCode: Int) {
    if (requestCode == 7001) {
        try {
            if (state.pendingInstallFile != null) {
                var granted = false
                try { if (android.os.Build.VERSION.SDK_INT >= 26) granted = getPackageManager().canRequestPackageInstalls() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
                val f = state.pendingInstallFile; val nx = state.pendingNext
                if (granted) installFromFile(f, nx)
                else { android.widget.Toast.makeText(this, "⛔ لم يُمنح إذن التثبيت — اضغط «تثبيت الآن» ثم فعّل السماح", android.widget.Toast.LENGTH_LONG).show(); showInstallReadyDialog(f, nx) }
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    } else if (requestCode == 7002) {
        val nx = state.pendingNext
        state.pendingNext = null; state.pendingInstallFile = null
        nx?.run()
    }
}
