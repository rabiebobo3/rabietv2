package com.rabie.tv2.features.home

import androidx.appcompat.app.AlertDialog
import com.rabie.tv2.R

import android.content.Intent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.home.HomeRowsPolicy191
import com.rabie.tv2.presentation.home.*
import com.rabie.tv2.presentation.home.HomeRowRenderer191

/** Home content rows and their picker; preferences and files come from the screen wallet. */
internal class HomeRows191(private val screen: HomePresentation191) {
fun showPicker() {
try {
var f = screen.preferences.summaryFile()
if (!f.exists()) { Toast.makeText(screen, "⚠️ لا توجد بيانات بعد — افتح أي قسم ثم ارجع", Toast.LENGTH_LONG).show(); return; }
var root = org.json.JSONObject(f.readText())
var box = LinearLayout(screen); box.setOrientation(LinearLayout.VERTICAL); var pp = (8 * screen.resources.getDisplayMetrics().density).toInt(); box.setPadding(pp, pp, pp, 0)
var pickedNow = java.util.HashSet<String>(screen.preferences.savedPicks())
var boxes = java.util.ArrayList<android.widget.CheckBox>()
var hint = TextView(screen); hint.setText("علّم الأقسام التي تريد ظهورها في الرئيسية — كل قسم يعرض محتواه في صف خاص"); hint.setTextColor(0xFF8E9BB0.toInt()); hint.setTextSize(12f); box.addView(hint)
var rowsDef: Array<Array<String>> = arrayOf(arrayOf("live", "📺 أقسام القنوات"), arrayOf("movie", "🎬 أقسام الأفلام"), arrayOf("series", "🎞️ أقسام المسلسلات"))
for (rd in rowsDef) {
var arr = root.optJSONArray(rd[0]) ?: continue
if (arr.length() == 0) continue
var cats: java.util.ArrayList<String> = java.util.ArrayList<String>()
var counts: java.util.HashMap<String, Int> = java.util.HashMap<String, Int>()
for (i in 0 until arr.length()) {
var g = arr.getJSONObject(i).optString("g", ""); if (g.isEmpty()) g = "عام"
if (!counts.containsKey(g)) { cats.add(g); counts.put(g, Integer.valueOf(1)) } else counts.put(g, Integer.valueOf((counts.get(g) ?: 0) + 1))
}
if (cats.isEmpty()) continue
var sec = TextView(screen); sec.setText(rd[1]); sec.setTextColor(0xFFF5C542.toInt()); sec.setTextSize(15f); sec.setTypeface(null, android.graphics.Typeface.BOLD); sec.setPadding(0, pp, 0, 2); box.addView(sec)
for (c in cats) {
var nm: String = c
var cb = android.widget.CheckBox(screen); var key: String = rd[0] + "|" + nm
cb.setText(nm + "  (" + (counts.get(nm) ?: 0) + ")"); cb.setTextColor(0xFFF2F6FC.toInt()); cb.setTextSize(13f); cb.setTag(key)
cb.setChecked(pickedNow.contains(key))
boxes.add(cb)
box.addView(cb)
}
}
if (boxes.isEmpty()) { Toast.makeText(screen, "⚠️ لا توجد أقسام بعد", Toast.LENGTH_SHORT).show(); return }
var scr2 = android.widget.ScrollView(screen); scr2.addView(box)
PremiumDialogBuilder152(screen).setTitle("🎬 أقسام الرئيسية")
.setView(scr2)
.setPositiveButton("💾 حفظ", { d2, w2 -> try {
var sel2 = java.util.HashSet<String>()
for (cb in boxes) if (cb.isChecked()) { var t = cb.getTag(); if (t != null) sel2.add(t.toString()) }
screen.preferences.savePicks(sel2)
loadHomeRows()
Toast.makeText(screen, "✅ تم الحفظ — الرئيسية تعرض أقسامك", Toast.LENGTH_SHORT).show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
.setNeutralButton("🗑️ تلقائي", { d2, w2 -> try { screen.preferences.clearPicks(); loadHomeRows(); Toast.makeText(screen, "✅ رجع الترتيب التلقائي", Toast.LENGTH_SHORT).show() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
.setNegativeButton("إلغاء", null).show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

private fun tagOf(cb: android.widget.CheckBox): String { try { var t = cb.getTag(); if (t != null) return t.toString() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return cb.getText().toString() }

// ═══════ 🎬 صفوف المحتوى (نمط نتفليكس) ═══════
fun loadHomeRows() {
try {
var f: java.io.File = screen.preferences.summaryFile()
if (!f.exists()) return;
var txt: String = f.readText()
var root: org.json.JSONObject = org.json.JSONObject(txt)
var box: LinearLayout? = screen.findViewById(R.id.home_rows_box) ?: return
box!!.removeAllViews()
var dm = screen.resources.getDisplayMetrics()
var cardW: Int = (150 * dm.density).toInt()
var imgH: Int = (84 * dm.density).toInt()
val picks = com.rabie.tv2.domain.home.HomeRowsPolicy191.picks(screen.preferences.savedPicks(), "")
val catalogue = listOf("live", "movie", "series").associateWith { mode ->
   val array = root.optJSONArray(mode) ?: org.json.JSONArray()
   (0 until array.length()).map { array.getJSONObject(it) }
}
val rows = com.rabie.tv2.domain.home.HomeRowsPolicy191.select(catalogue, picks) { it.optString("g", "عام") }
for (row in rows) {
   val items = org.json.JSONArray()
   row.items.forEach { items.put(it) }
   com.rabie.tv2.presentation.home.HomeRowRenderer191(screen) { mode, name ->
       try {
           val intent = Intent(screen, MainActivity::class.java)
           intent.putExtra("home_mode", mode); intent.putExtra("auto_search", name)
           intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
           screen.startActivity(intent)
       } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
   }.render(box!!, row.title, items, row.mode, cardW, imgH, dm)
}
val anyRow = rows.isNotEmpty()
var sc: View? = screen.findViewById(R.id.home_rows_scroll)
if (sc != null && anyRow) sc!!.setVisibility(View.VISIBLE);
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
}
