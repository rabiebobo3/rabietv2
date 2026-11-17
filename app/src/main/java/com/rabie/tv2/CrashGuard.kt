package com.rabie.tv2

import android.content.DialogInterface

import android.content.Context;
import android.content.Intent;

/**
 * 🛡️ حارس الحماية (نسخة التشخيص 2):
 * أي عطل → حفظ الأثر في ملف + فتح شاشة التقرير في "عملية منفصلة" (تعيش حتى بعد موت التطبيق)
 * + إنهاء العملية الرئيسية بنظافة. الشاشة تبقى ظاهرة حتى يصوّرها المستخدم.
 */
class CrashGuard {

public fun install(app: Context) {
if (INSTALLED) return;
INSTALLED = true;
Thread.setDefaultUncaughtExceptionHandler(object : Thread.UncaughtExceptionHandler {
 public override fun uncaughtException(t: Thread, e: Throwable) {
var trace: String = ""
try { trace = android.util.Log.getStackTraceString(e); } catch (e2: Exception) {}
if (trace.isEmpty()) trace = e.toString()
// 1) حفظ في ملف (يقرؤه أي عملية)
try {
var fw = java.io.FileWriter(java.io.File(app.getFilesDir(),       "crash_last.txt"      ), false)
fw.write(trace);
fw.close();
} catch (e2: Exception) {}
// 2) شاشة التقرير في عملية ":crash" المنفصلة — لا تتأثر بموت العملية الرئيسية
try {
var i: Intent = Intent(app, CrashReportActivity::class.java)
i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
i.putExtra(      "trace"      , trace);
app.startActivity(i);
} catch (e2: Exception) {}
// 3) إنهاء العملية الرئيسية بعد مهلة قصيرة (على خيط خلفي) ليعطي فرصة لإطلاق عملية التقرير
try {
Thread(object : Runnable {
 public override fun run() {
// v126: رفع أثر العطل تلقائياً إلى Firebase — نقرأه من هناك ونعالج السبب الحقيقي
try {
var vc126: String = ""
try { vc126 = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).versionName } catch (eV: Exception) {}
var tr126: String = trace; if (tr126.length > 60000) tr126 = tr126.substring(0, 60000)
var u126: java.net.URL = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/crash_reports/" + vc126 + "/" + System.currentTimeMillis() + ".json")
var c126: java.net.HttpURLConnection = (u126.openConnection() as java.net.HttpURLConnection)
c126.setRequestMethod("PUT"); c126.setDoOutput(true); c126.setConnectTimeout(5000); c126.setReadTimeout(5000)
c126.getOutputStream().write(("{" + org.json.JSONObject.quote(tr126) + "}").toByteArray())
c126.getResponseCode(); try { c126.disconnect() } catch (eD126: Exception) {}
} catch (eU126: Exception) {}
try { Thread.sleep(150); } catch (e2: Exception) {}
try { android.os.Process.killProcess(android.os.Process.myPid()); } catch (e2: Exception) {}
try { System.exit(10); } catch (e2: Exception) {}
}
}).start();
} catch (e2: Exception) {}
}
});
}
companion object {
// CrashGuard delegates
fun install(app: Context) { CrashGuard().install(app) }
}
}


// ==== statics ====
var INSTALLED: Boolean = false
