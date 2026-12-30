package com.rabie.tv2.core.common.memory

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import com.rabie.tv2.core.common.diagnostics.Diag
/**
 * 🧹 نظام الذاكرة الحديدي: تنظيف صامت وعميق في الخلفية كل 10 دقائق لأداء انسيابي بلا تشنّجات (مثالي لأجهزة TV ضعيفة الرام).
 */
class MemoryManager {

public fun start(app: Context) {
if (RUNNING) return;
RUNNING = true;
H.postDelayed(object : Runnable {
 public override fun run() {
try { clean(app); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
H.postDelayed(this, PERIOD);
}
}, PERIOD);
}

/** تنظيف عميق: ملفات الكاش الأقدم من 5 دقائق (مع الحفاظ على ملف التحديث) + استدعاء جامع الذاكرة */
public fun clean(app: Context) {
Thread(object : Runnable {
 public override fun run() {
try {
var c: File = app.getCacheDir()
var now: Long = System.currentTimeMillis()
var fs: Array<File> = c.listFiles()
if (fs != null) {
for (f in fs) {
try {
if (f.getName().equals(      "rabie_update.apk"      )) continue;
if (now - f.lastModified() > MAX_AGE) {
if (f.isDirectory()) deleteTree(f);
else f.delete();
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
}
try {
var ex: File? = app.getExternalCacheDir()
if (ex != null && ex.exists()) {
var efs: Array<File> = ex.listFiles()
if (efs != null) for (f in efs) {
try { if (f.isDirectory()) deleteTree(f); else f.delete(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
try { System.gc(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
},       "rabie_memclean"      ).start();
}

private fun deleteTree(d: File) {
var fs: Array<File> = d.listFiles()
if (fs != null) for (f in fs) {
if (f.isDirectory()) deleteTree(f);
else f.delete();
}
d.delete();
}
companion object {
// MemoryManager delegates
fun start(app: Context) { MemoryManager().start(app) }
fun clean(app: Context) { MemoryManager().clean(app) }
fun deleteTree(d: File) { MemoryManager().deleteTree(d) }
}
}

// ==== statics ====
var H: Handler = Handler(Looper.getMainLooper())
var RUNNING: Boolean = false
var PERIOD: Long = 10 * 60 * 1000L
var MAX_AGE: Long = 5 * 60 * 1000L
