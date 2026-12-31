package com.rabie.tv2.features.home


import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.rabie.tv2.domain.home.HomeRowsPolicy191

/** Home content rows and their picker; preferences and files come from the context wallet. */
class HomeRows191(private val host: HomeRowsHost191) {
private val context get() = host.rowsContext

fun requestPickerAfter(delayMillis: Long) {
    host.postRowsPicker(delayMillis, Runnable {
        try { showPicker() } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    })
}

fun showPicker() {
try {
var f = host.homePreferences.summaryFile()
if (!f.exists()) { Toast.makeText(context, "⚠️ لا توجد بيانات بعد — افتح أي قسم ثم ارجع", Toast.LENGTH_LONG).show(); return; }
var root = org.json.JSONObject(f.readText())
var box = LinearLayout(context); box.setOrientation(LinearLayout.VERTICAL); var pp = (8 * context.resources.getDisplayMetrics().density).toInt(); box.setPadding(pp, pp, pp, 0)
var pickedNow = java.util.HashSet<String>(host.homePreferences.savedPicks())
var boxes = java.util.ArrayList<android.widget.CheckBox>()
var hint = TextView(context); hint.setText("علّم الأقسام التي تريد ظهورها في الرئيسية — كل قسم يعرض محتواه في صف خاص"); hint.setTextColor(0xFF8E9BB0.toInt()); hint.setTextSize(12f); box.addView(hint)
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
var sec = TextView(context); sec.setText(rd[1]); sec.setTextColor(0xFFF5C542.toInt()); sec.setTextSize(15f); sec.setTypeface(null, android.graphics.Typeface.BOLD); sec.setPadding(0, pp, 0, 2); box.addView(sec)
for (c in cats) {
var nm: String = c
var cb = android.widget.CheckBox(context); var key: String = rd[0] + "|" + nm
cb.setText(nm + "  (" + (counts.get(nm) ?: 0) + ")"); cb.setTextColor(0xFFF2F6FC.toInt()); cb.setTextSize(13f); cb.setTag(key)
cb.setChecked(pickedNow.contains(key))
boxes.add(cb)
box.addView(cb)
}
}
if (boxes.isEmpty()) { Toast.makeText(context, "⚠️ لا توجد أقسام بعد", Toast.LENGTH_SHORT).show(); return }
var scr2 = android.widget.ScrollView(context); scr2.addView(box)
host.createRowsDialogBuilder().setTitle("🎬 أقسام الرئيسية")
.setView(scr2)
.setPositiveButton("💾 حفظ", { d2, w2 -> try {
var sel2 = java.util.HashSet<String>()
for (cb in boxes) if (cb.isChecked()) { var t = cb.getTag(); if (t != null) sel2.add(t.toString()) }
host.homePreferences.savePicks(sel2)
loadHomeRows()
Toast.makeText(context, "✅ تم الحفظ — الرئيسية تعرض أقسامك", Toast.LENGTH_SHORT).show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
.setNeutralButton("🗑️ تلقائي", { d2, w2 -> try { host.homePreferences.clearPicks(); loadHomeRows(); Toast.makeText(context, "✅ رجع الترتيب التلقائي", Toast.LENGTH_SHORT).show() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
.setNegativeButton("إلغاء", null).show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

private fun tagOf(cb: android.widget.CheckBox): String { try { var t = cb.getTag(); if (t != null) return t.toString() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return cb.getText().toString() }

// ═══════ 🎬 صفوف المحتوى (نمط نتفليكس) ═══════
fun loadHomeRows() {
try {
var f: java.io.File = host.homePreferences.summaryFile()
if (!f.exists()) return;
var txt: String = f.readText()
var root: org.json.JSONObject = org.json.JSONObject(txt)
var box: LinearLayout? = host.rowsContainer() ?: return
box!!.removeAllViews()
var dm = context.resources.getDisplayMetrics()
var cardW: Int = (150 * dm.density).toInt()
var imgH: Int = (84 * dm.density).toInt()
val picks = HomeRowsPolicy191.picks(host.homePreferences.savedPicks(), "")
val catalogue = listOf("live", "movie", "series").associateWith { mode ->
   val array = root.optJSONArray(mode) ?: org.json.JSONArray()
   (0 until array.length()).map { array.getJSONObject(it) }
}
val rows = HomeRowsPolicy191.select(catalogue, picks) { it.optString("g", "عام") }
for (row in rows) {
   val items = org.json.JSONArray()
   row.items.forEach { items.put(it) }
   HomeRowRenderer191(context, host.rowCardBackgroundResource, host.rowDefaultLogoResource) { mode, name ->
       try {
           host.openHomeRequest(HomeMainRequest191(mode = mode, autoSearch = name))
       } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
   }.render(box!!, row.title, items, row.mode, cardW, imgH, dm)
}
val anyRow = rows.isNotEmpty()
var sc: View? = host.rowsScroll()
if (sc != null && anyRow) sc!!.setVisibility(View.VISIBLE);
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
}
