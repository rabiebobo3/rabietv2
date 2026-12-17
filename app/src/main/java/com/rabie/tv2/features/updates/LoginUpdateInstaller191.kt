package com.rabie.tv2.features.updates

import android.content.DialogInterface
import android.content.Intent
import android.widget.Toast
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.core.ui.PremiumDialogBuilder152
import com.rabie.tv2.core.updates.UpdateArchive
import com.rabie.tv2.core.updates.UpdatePackageVerifier
import com.rabie.tv2.domain.updates.UpdatePolicy191
import com.rabie.tv2.features.updates.LoginContinuation191 as Next

/**
 * Login update APK unpacking, version-gate validation, install permission handling,
 * install-ready dialog, and activity result forwarding extracted from LoginActivityUpdates.kt.
 */
internal fun LoginUpdateBinding191.installApkFile(gzFile: java.io.File, next: Next) {
try {
var out = java.io.File(getCacheDir(), "rabie_update.apk")
if (out.exists()) out.delete();
com.rabie.tv2.core.updates.UpdateArchive.unpack(java.io.FileInputStream(gzFile), out); try { gzFile.delete() } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
if (!UpdatePolicy191.isApkFileComplete(out.length())) { Toast.makeText(this, "⚠️ ملف التحديث غير مكتمل — حاول مجدداً", Toast.LENGTH_LONG).show(); next.run(); return }
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (!UpdatePolicy191.isApkNewerThanInstalled(apkVc, curVc)) { Toast.makeText(this, "✅ أنت مثبّت على أحدث إصدار (" + curVc + ")", Toast.LENGTH_LONG).show(); next.run(); return }
if (apkVc != -1 && apkVc > curVc) Toast.makeText(this, "⬆️ جاري تثبيت الإصدار " + apkVc, Toast.LENGTH_SHORT).show()
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
installFromFile(out, next)
} catch (e: Exception) { Toast.makeText(this, "⚠️ فشل تجهيز التثبيت: " + e.message, Toast.LENGTH_LONG).show(); next.run() }
}

internal fun LoginUpdateBinding191.installApk(acc: java.io.ByteArrayOutputStream, next: Next) {
try {
var out = java.io.File(getCacheDir(),       "rabie_update.apk"      )
if (out.exists()) out.delete();
com.rabie.tv2.core.updates.UpdateArchive.unpack(java.io.ByteArrayInputStream(acc.toByteArray()), out);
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
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
installFromFile(out, next);
} catch (e: Exception) { Toast.makeText(this,       "⚠️ فشل تجهيز التثبيت: "       + e.message, Toast.LENGTH_LONG).show(); next.run(); }
}

internal fun LoginUpdateBinding191.installFromFile(out: java.io.File?, next: Next?) {
try {
com.rabie.tv2.core.updates.UpdatePackageVerifier.verify(this, out)

// أندرويد 8+: نطلب إذن التثبيت أولاً إن كان ناقصاً ثم نكمل تلقائياً عند العودة
if (android.os.Build.VERSION.SDK_INT >= 26) {
var granted: Boolean = false
try { granted = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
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

internal fun LoginUpdateBinding191.showInstallReadyDialog(out: java.io.File?, next: Next?) {
try {
PremiumDialogBuilder152(this)
.setTitle(      "📦 التحديث جاهز للتثبيت"      )
.setMessage(      "تم تحميل التحديث بنجاح. اضغط «تثبيت الآن» لإكمال التحديث."      )
.setPositiveButton(      "📥 تثبيت الآن"      , DialogInterface.OnClickListener { d, w ->  try { d.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; installFromFile(out, next); })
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
internal fun LoginUpdateBinding191.result191(requestCode: Int) {
    if (requestCode == 7001) {
        try {
            if (state.pendingInstallFile != null) {
                var granted = false
                try { if (android.os.Build.VERSION.SDK_INT >= 26) granted = getPackageManager().canRequestPackageInstalls() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
                val f = state.pendingInstallFile; val nx = state.pendingNext
                if (granted) installFromFile(f, nx)
                else { android.widget.Toast.makeText(this, "⛔ لم يُمنح إذن التثبيت — اضغط «تثبيت الآن» ثم فعّل السماح", android.widget.Toast.LENGTH_LONG).show(); showInstallReadyDialog(f, nx) }
            }
        } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
    } else if (requestCode == 7002) {
        val nx = state.pendingNext
        state.pendingNext = null; state.pendingInstallFile = null
        nx?.run()
    }
}
