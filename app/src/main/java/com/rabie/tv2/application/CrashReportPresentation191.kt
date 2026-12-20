package com.rabie.tv2.application

import android.app.Activity.RESULT_OK

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import com.rabie.tv2.core.lifecycle.AndroidWindowContext191
import com.rabie.tv2.core.lifecycle.AndroidWindowHost191
import com.rabie.tv2.core.common.diagnostics.Diag

/**
 * 📋 شاشة التشخيص — تعمل في عملية ":crash" المنفصلة:
 * تعرض أثر العطل كاملاً وتبقى ظاهرة حتى يضغط المستخدم الإغلاق.
 */


/** Screen-local presentation. Other features receive only their dedicated state/contracts. */
internal class CrashReportPresentation191(host: AndroidWindowHost191) : AndroidWindowContext191(host) {


    fun onCreate(savedInstanceState: Bundle?, callSuper: () -> Unit) {
        callSuper()
        // قراءة الأثر: من الـ Intent أولاً ثم من الملف
        var t: String? = null
        try { t = intent.getStringExtra("trace"); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        if (t == null || t.isEmpty()) {
            try {
                var f = java.io.File(getFilesDir(), "crash_last.txt")
                if (f.exists()) t = f.readText()
            } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        }
        if (t == null || t.isEmpty()) t = "لا يوجد أثر محفوظ"
        var trace: String = t
        try {
            var sc: ScrollView = ScrollView(this)
            sc.setBackgroundColor(Color.rgb(8, 10, 18))
            var box: android.widget.LinearLayout = android.widget.LinearLayout(this)
            box.setOrientation(android.widget.LinearLayout.VERTICAL)
            box.setPadding(24, 24, 24, 24)
            var hint: TextView = TextView(this)
            hint.setText("⚠️ حدث عطل — صوّر هذه الشاشة كاملة وأرسلها للمطور\n(مرّر للأسفل لرؤية كل التفاصيل)")
            hint.setTextColor(Color.rgb(245, 197, 66))
            hint.setTextSize(14f)
            hint.setPadding(0, 0, 0, 20)
            box.addView(hint)
            var tv: TextView = TextView(this)
            tv.setText(trace)
            tv.setTextColor(Color.rgb(120, 255, 120))
            tv.setTextSize(9f)
            tv.setTypeface(Typeface.MONOSPACE)
            box.addView(tv)
            var b: Button = Button(this)
            b.setText("إغلاق التطبيق")
            b.setOnClickListener({ v ->
                finishAffinity()
                android.os.Process.killProcess(android.os.Process.myPid())
            })
            box.addView(b)
            sc.addView(box)
            setContentView(sc)
        } catch (e: Exception) {
            // احتياط أقصى: نص خام
            var tv: TextView = TextView(this)
            tv.setText("⚠️ عطل:\n" + trace + "\n\n" + e.toString())
            tv.setTextColor(Color.rgb(120, 255, 120))
            tv.setTextSize(9f)
            setContentView(tv)
        }
    }

}
