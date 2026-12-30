package com.rabie.tv2.application

import android.content.Context;
import android.content.Intent;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.diagnostics.Diag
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
try { trace = android.util.Log.getStackTraceString(e); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
if (trace.isEmpty()) trace = e.toString()
try { trace = trace + "\n\n== الأخطاء المبتلَعة الأخيرة ==\n" + com.rabie.tv2.core.common.diagnostics.Diag.snapshot(); } catch (e2: Exception) { }
// 1) حفظ في ملف (يقرؤه أي عملية)
try {
var fw = java.io.FileWriter(java.io.File(app.getFilesDir(),       "crash_last.txt"      ), false)
fw.write(trace);
fw.close();
} catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
// 2) شاشة التقرير في عملية ":crash" المنفصلة — لا تتأثر بموت العملية الرئيسية
try {
var i: Intent = Intent(app, CrashReportActivity::class.java)
i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
i.putExtra(      "trace"      , trace);
app.startActivity(i);
} catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
// 3) إنهاء العملية الرئيسية بعد مهلة قصيرة (على خيط خلفي) ليعطي فرصة لإطلاق عملية التقرير
try {
Thread(object : Runnable {
 public override fun run() {
try { Thread.sleep(150); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
try { android.os.Process.killProcess(android.os.Process.myPid()); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
try { System.exit(10); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
}
}).start();
} catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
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
