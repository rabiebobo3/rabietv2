package com.rabie.tv2.features.home



import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.settings.updates.UpdateArchive
import com.rabie.tv2.core.settings.updates.UpdateInput
import com.rabie.tv2.core.settings.updates.UpdatePackageVerifier
import com.rabie.tv2.domain.updates.UpdatePolicy191
// Update feature extracted without changing the original flow.
fun HomeUpdateBinding191.checkAppUpdate() {
try {
if (state.updateCheckedThisOpen) return
state.updateCheckedThisOpen = true
var vc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
Thread(object : Runnable { public override fun run() {
try {
var conn: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/meta.json").openConnection() as java.net.HttpURLConnection)
conn.setRequestMethod("GET"); conn.setConnectTimeout(6000); conn.setReadTimeout(6000)
var code: Int = conn.getResponseCode()
var body: String = ""
if (code == 200) { body = com.rabie.tv2.core.settings.updates.UpdateInput.readUtf8(conn.getInputStream()); }
try { conn.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
if (code == 200 && body.length > 2 && !body.equals("null")) {
var o: org.json.JSONObject = org.json.JSONObject(body)
var latest: Int = Integer.parseInt(o.optString("versionCode", "0").trim())
var size: Long = 0; try { size = o.optString("size", "0").trim().toLong(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var parts: Int = 0; try { parts = Integer.parseInt(o.optString("parts", "0").trim()); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var msg: String = o.optString("msg", "")
if (latest > vc) runOnUiThread({ try { showHomeUpdateDialog(latest, size, parts, msg) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
} }).start();
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun HomeUpdateBinding191.showHomeUpdateDialog(latest: Int, size: Long, parts: Int, msg: String) {
try {
var inApp: Boolean = UpdatePolicy191.isInAppPartsValid(parts)
var body: String = UpdatePolicy191.formatUpdateDialogMessage(
    latest,
    size,
    parts,
    msg,
    "سيتم التحميل والتثبيت بعد موافقتك. إذا سُئلت عن السماح اختر «السماح».",
    "سيتم فتح رابط التحميل."
)
AlertDialog.Builder(this)
.setTitle("📥 تحديث جديد متوفر")
.setMessage(body)
.setPositiveButton("📥 تحديث الآن", { d, w -> if (inApp) homeDownloadInstall(parts); else Toast.makeText(this, "ℹ️ لا يوجد رابط خارجي — التحديث داخلي", Toast.LENGTH_LONG).show() })
.setNegativeButton("لاحقاً", { d, w -> })
.setCancelable(false)
.show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun HomeUpdateBinding191.homeDownloadInstall(parts0: Int) {
try {
var box = LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); var p: Int = (18 * getResources().getDisplayMetrics().density).toInt(); box.setPadding(p, p, p, p)
var pb = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(100); pb.setProgress(0)
var st = TextView(this); st.setText("جاري تجهيز التحميل..."); st.setTextColor(0xFFF2F6FC.toInt()); st.setTextSize(14f); st.setPadding(0, p / 2, 0, 0)
box.addView(pb); box.addView(st)
var dlg: AlertDialog = AlertDialog.Builder(this).setTitle("📥 جاري تحميل التحديث").setView(box).setCancelable(false).create()
dlg.show()
var gzOut: java.io.FileOutputStream = java.io.FileOutputStream(java.io.File(getCacheDir(), "rabie_update.gz"))
Thread(object : Runnable { public override fun run() {
try {
var parts: Int = parts0
if (!UpdatePolicy191.isInAppPartsValid(parts)) { runOnUiThread({ try { dlg.dismiss() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@homeDownloadInstall, "⚠️ بيانات التحديث غير صالحة", Toast.LENGTH_LONG).show() }); return }
var attempt: Int = 0; var i: Int = 0
while (i < parts) {
try {
var c2: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/part_" + i + ".json").openConnection() as java.net.HttpURLConnection)
c2.setRequestMethod("GET"); c2.setConnectTimeout(10000); c2.setReadTimeout(15000)
var b64: String = ""
if (c2.getResponseCode() == 200) b64 = com.rabie.tv2.core.settings.updates.UpdateInput.readUtf8(c2.getInputStream())
try { c2.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
val cleanB64 = UpdatePolicy191.cleanBase64Part(b64) ?: throw IllegalStateException("part empty")
var chunk: ByteArray = android.util.Base64.decode(cleanB64, android.util.Base64.NO_WRAP)
gzOut.write(chunk, 0, chunk.size)
var pct: Int = UpdatePolicy191.partProgressPercent(i, parts)
runOnUiThread({ try { pb.setProgress(pct); st.setText("التحميل: الجزء " + (i + 1) + " من " + parts + " (" + pct + "%)") } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
i++; attempt = 0
} catch (e: Exception) {
attempt++
if (attempt > 2) { runOnUiThread({ try { dlg.dismiss() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@homeDownloadInstall, "⚠️ فشل جزء من التحميل — حاول مجدداً", Toast.LENGTH_LONG).show() }); return }
Thread.sleep(1200)
}
}
runOnUiThread({ try { st.setText("✅ اكتمل — جاري التثبيت...") } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; try { dlg.dismiss() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
try { gzOut.close() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }; homeInstallApkFile(java.io.File(getCacheDir(), "rabie_update.gz"))
} catch (e: Exception) { runOnUiThread({ try { dlg.dismiss() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; Toast.makeText(this@homeDownloadInstall, "⚠️ فشل التحميل — تحقق من الإنترنت", Toast.LENGTH_LONG).show() }) }
} }).start();
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

/** Rechecks package-install permission and resumes the pending Home update when permission is available. */
fun HomeUpdateBinding191.resumePendingUpdate() {
    var canInstall = true
    try { if (android.os.Build.VERSION.SDK_INT >= 26) canInstall = getPackageManager().canRequestPackageInstalls() }
    catch (error: Exception) { Diag.swallowed(error) }
    val apk = state.homePendingApk?.takeIf { it.exists() }
    if (!canInstall || apk == null) {
        Toast.makeText(this, "🔐 لم يُمنح الإذن — فعّل «السماح من هذا المصدر» ثم أعد المحاولة", Toast.LENGTH_LONG).show()
        return
    }
    state.homePendingApk = null
    homeInstallFromFile(apk)
}

internal fun HomeUpdateBinding191.homeInstallApkFile(gzFile: java.io.File) {
try {
var out = java.io.File(getCacheDir(), "rabie_update.apk")
if (out.exists()) out.delete();
com.rabie.tv2.core.settings.updates.UpdateArchive.unpack(java.io.FileInputStream(gzFile), out); try { gzFile.delete() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
if (!UpdatePolicy191.isApkFileComplete(out.length())) { runOnUiThread({ Toast.makeText(this, "⚠️ ملف التحديث غير مكتمل — حاول مجدداً", Toast.LENGTH_LONG).show() }); return }
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (!UpdatePolicy191.isApkNewerThanInstalled(apkVc, curVc)) { runOnUiThread({ Toast.makeText(this, "✅ أنت مثبّت على أحدث إصدار (" + curVc + ")", Toast.LENGTH_LONG).show() }); return }
if (apkVc != -1 && apkVc > curVc) runOnUiThread({ Toast.makeText(this, "⬆️ جاري تثبيت الإصدار " + apkVc, Toast.LENGTH_SHORT).show() })
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
homeInstallFromFile(out)
} catch (e: Exception) { runOnUiThread({ Toast.makeText(this, "⚠️ فشل تجهيز التثبيت: " + e.message, Toast.LENGTH_LONG).show() }) }
}

internal fun HomeUpdateBinding191.homeInstallApk(acc: java.io.ByteArrayOutputStream) {
try {
var out = java.io.File(getCacheDir(), "rabie_update.apk")
if (out.exists()) out.delete();
com.rabie.tv2.core.settings.updates.UpdateArchive.unpack(java.io.ByteArrayInputStream(acc.toByteArray()), out)
if (!UpdatePolicy191.isApkFileComplete(out.length())) { runOnUiThread({ Toast.makeText(this, "⚠️ ملف التحديث غير مكتمل — حاول مجدداً", Toast.LENGTH_LONG).show() }); return }
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (!UpdatePolicy191.isApkNewerThanInstalled(apkVc, curVc)) { runOnUiThread({ Toast.makeText(this, "✅ أنت مثبّت على أحدث إصدار (" + curVc + ")", Toast.LENGTH_LONG).show() }); return }
if (apkVc != -1 && apkVc > curVc) runOnUiThread({ Toast.makeText(this, "⬆️ جاري تثبيت الإصدار " + apkVc, Toast.LENGTH_SHORT).show() })
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
homeInstallFromFile(out)
} catch (e: Exception) { runOnUiThread({ Toast.makeText(this, "⚠️ فشل تجهيز التثبيت: " + e.message, Toast.LENGTH_LONG).show() }) }
}

fun HomeUpdateBinding191.homeInstallFromFile(out: java.io.File) {
try {
com.rabie.tv2.core.settings.updates.UpdatePackageVerifier.verify(this, out)

if (android.os.Build.VERSION.SDK_INT >= 26) {
var granted: Boolean = false
try { granted = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
if (!granted) { state.homePendingApk = out
var sp: android.content.Intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + getPackageName()))
sp.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
try { startActivityForResult(sp, HOME_UPDATE_INSTALL_PERMISSION_REQUEST191); } catch (e: Exception) { Toast.makeText(this, "🔐 فعّل «السماح من هذا المصدر» ثم أعد التحديث", Toast.LENGTH_LONG).show() }
return
}
}
var uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", out)
var i2: android.content.Intent = android.content.Intent(android.content.Intent.ACTION_INSTALL_PACKAGE)
i2.setDataAndType(uri, "application/vnd.android.package-archive")
i2.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
startActivity(i2)
} catch (e: Exception) { Toast.makeText(this, "⚠️ فشل التثبيت: " + e.message, Toast.LENGTH_LONG).show() }
}
