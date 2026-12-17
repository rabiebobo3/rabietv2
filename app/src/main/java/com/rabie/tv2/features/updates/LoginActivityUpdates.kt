package com.rabie.tv2.features.updates

import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.core.ui.PremiumDialogBuilder152
import com.rabie.tv2.core.updates.UpdateInput
import com.rabie.tv2.domain.updates.UpdatePolicy191
import com.rabie.tv2.features.updates.LoginContinuation191 as Next

/**
 * Login update discovery, dialog presentation, and chunk download workflow.
 * APK unpacking, permission flow, and installation live in LoginUpdateInstaller191.kt.
 */
internal fun LoginUpdateBinding191.checkForUpdate(next: Next) {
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
if (code == 200) { body = com.rabie.tv2.core.updates.UpdateInput.readUtf8(conn.getInputStream()); }
try { conn.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
if (code == 200 && body != null && body.length > 2 && !body.equals("null")) {
var o: org.json.JSONObject = org.json.JSONObject(body)
var vcStr: String = o.optString("versionCode", "0").trim()
var latest: Int = (if (vcStr.isEmpty()) 0 else Integer.parseInt(vcStr))
var size: Long = 0; try { size = o.optString("size", "0").trim().toLong(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
var parts: Int = 0; try { parts = Integer.parseInt(o.optString("parts", "0").trim()); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
var msg: String = o.optString("msg", "")
if (latest > vc) {
handled = true
runOnUiThread({ try { showUpdateDialog(latest, size, parts, msg, next) } catch (e: Exception) { next.run() } })
}
}
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
if (!handled) runOnUiThread({ try { sdkUpdateCheck(vc, next) } catch (e: Exception) { next.run() } })
} }).start();
} catch (e: Exception) { try { next.run(); } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) } }
}

internal fun LoginUpdateBinding191.showUpdateDialog(latest: Int, size: Long, parts: Int, msg: String, next: Next) {
var inApp: Boolean = UpdatePolicy191.isInAppPartsValid(parts)
var body: String = UpdatePolicy191.formatUpdateDialogMessage(
    latest,
    size,
    parts,
    msg,
    "سيتم التحميل والتثبيت بعد موافقتك. إذا سُئلت عن السماح اختر «السماح».",
    "سيتم فتح رابط التحميل بعد موافقتك."
)
PremiumDialogBuilder152(this)
.setTitle(      "📥 تحديث جديد متوفر"      )
.setMessage(body)
.setPositiveButton(      "📥 تحديث الآن"      , DialogInterface.OnClickListener { d, w ->  if (inApp) downloadAndInstall(next); else { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(com.rabie.tv2.core.updates.UpdateInput.requireHttps(state.urlExternal)))); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; next.run(); } })
.setNegativeButton(      "لاحقاً"      , DialogInterface.OnClickListener { d, w ->  next.run(); })
.setCancelable(false)
.show();
}

internal fun LoginUpdateBinding191.sdkUpdateCheck(vc: Int, next: Next) {
try {
// سند احتياطي عبر SDK إن فشلت القراءة المباشرة
db!!.child(      "updates"      ).child(      "rabie_tv2"      ).get().addOnSuccessListener({ s ->
try {
if (s != null && s.exists()) {
var node = s.child(      "meta"      )
var vcStr: String = firebaseString191(node.child(      "versionCode"      ))
var latest: Int = (if (vcStr.isEmpty()) 0 else Integer.parseInt(vcStr))
var size: Long = 0; try { size = (firebaseString191(node.child(      "size"      ))).toLong(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
var parts: Int = 0; try { parts = Integer.parseInt(firebaseString191(node.child(      "parts"      ))); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
var url: String = firebaseString191(s.child(      "url"      ))
var msg: String = firebaseString191(s.child(      "msg"      ))
if (latest > vc) { state.urlExternal = url; runOnUiThread({ try { showUpdateDialog(latest, size, parts, msg, next) } catch (e: Exception) { next.run() } }); return@addOnSuccessListener; }
}
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
next.run();
}).addOnFailureListener({ e ->  next.run() });
} catch (e: Exception) { next.run(); }
}

internal fun LoginUpdateBinding191.downloadAndInstall(next: Next) {
var box = android.widget.LinearLayout(this)
box.setOrientation(android.widget.LinearLayout.VERTICAL);
var p: Int = (18 * getResources().getDisplayMetrics().density).toInt()
box.setPadding(p, p, p, p);
var pb = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
pb.setMax(100); pb.setProgress(0); try { pb.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFE8D89A.toInt())) } catch (eT: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eT) }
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
if (conn.getResponseCode() == 200) { try { parts = Integer.parseInt(org.json.JSONObject(com.rabie.tv2.core.updates.UpdateInput.readUtf8(conn.getInputStream())).optString("parts", "-1").trim()); } catch (e: Exception) { parts = -1; } }
try { conn.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
if (!UpdatePolicy191.isInAppPartsValid(parts)) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@downloadAndInstall,       "⚠️ بيانات التحديث غير صالحة"      , Toast.LENGTH_LONG).show(); next.run(); }); return; }
var attempt: Int = 0
var i: Int = 0
while (i < parts) {
try {
var c2: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/part_"       + i +       ".json").openConnection() as java.net.HttpURLConnection)
c2.setRequestMethod("GET"); c2.setConnectTimeout(10000); c2.setReadTimeout(15000)
var b64: String = ""
if (c2.getResponseCode() == 200) b64 = com.rabie.tv2.core.updates.UpdateInput.readUtf8(c2.getInputStream())
try { c2.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
val cleanB64 = UpdatePolicy191.cleanBase64Part(b64) ?: throw IllegalStateException("part empty")
var chunk: ByteArray = android.util.Base64.decode(cleanB64, android.util.Base64.NO_WRAP)
gzOut.write(chunk, 0, chunk.size);
var pct: Int = UpdatePolicy191.partProgressPercent(i, parts)
runOnUiThread({ try { pb.setProgress(pct); st.setText(      "التحميل: الجزء "       + (i + 1) +       " من "       + parts +       " ("       + pct +       "%)"      ); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } })
i++; attempt = 0
} catch (e: Exception) {
attempt++
if (attempt > 2) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@downloadAndInstall,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }); return; }
Thread.sleep(1200);
}
}
runOnUiThread({ try { st.setText(      "✅ اكتمل — جاري التثبيت..."      ); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; try { gzOut.close() } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }; installApkFile(java.io.File(getCacheDir(), "rabie_update.gz"), next); });
} catch (e: Exception) { runOnUiThread({ try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@downloadAndInstall,       "⚠️ فشل التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }); }
} }).start();
}

internal fun LoginUpdateBinding191.downloadPart(i: Int, total: Int, acc: java.io.ByteArrayOutputStream, dlg: AlertDialog, pb: android.widget.ProgressBar, st: android.widget.TextView, next: Next) { downloadPart(i, total, acc, dlg, pb, st, next, 0); }

internal fun LoginUpdateBinding191.downloadPart(i: Int, total: Int, acc: java.io.ByteArrayOutputStream, dlg: AlertDialog, pb: android.widget.ProgressBar, st: android.widget.TextView, next: Next, attempt: Int) {
try {
db!!.child(      "updates"      ).child(      "rabie_tv2"      ).child(      "part_"       + i).get()
.addOnSuccessListener({ s ->
try {
var b64: String = firebaseString191(s)
if (b64.isEmpty()) throw IllegalStateException(      "part empty"      );
var chunk: ByteArray = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP)
acc.write(chunk, 0, chunk.size);
var pct: Int = UpdatePolicy191.partProgressPercent(i, total)
try { pb.setProgress(pct); st.setText(      "التحميل: الجزء "       + (i + 1) +       " من "       + total +       " ("       + pct +       "%)"      ); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
if (i + 1 < total) downloadPart(i + 1, total, acc, dlg, pb, st, next);
else {
try { st.setText(      "✅ اكتمل — جاري التثبيت..."      ); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
dlg.dismiss();
installApk(acc, next);
}
} catch (e: Exception) {
if (attempt < 2) { try { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ ->  downloadPart(i, total, acc, dlg, pb, st, next, attempt + 1) }, 1200); } catch (e: Exception) { try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; Toast.makeText(this,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show(); next.run(); }; return@addOnSuccessListener; }
try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
Toast.makeText(this,       "⚠️ فشل جزء من التحميل — حاول مجدداً"      , Toast.LENGTH_LONG).show();
next.run();
}
})
.addOnFailureListener({ e ->
if (attempt < 2) { try { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ ->  downloadPart(i, total, acc, dlg, pb, st, next, attempt + 1) }, 1200); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; return@addOnFailureListener; }
try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
Toast.makeText(this,       "⚠️ تعذر التحميل — تحقق من الإنترنت"      , Toast.LENGTH_LONG).show();
next.run();
});
} catch (e: Exception) { try { dlg.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; next.run(); }
}
