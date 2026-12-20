package com.rabie.tv2.features.home

import androidx.appcompat.app.AlertDialog

import android.widget.LinearLayout
import android.widget.TextView
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.guide.MatchPolicy153
import com.rabie.tv2.features.guide.PrayerManager
import com.rabie.tv2.features.guide.PremiumMatchRow152
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.presentation.adapters.*

/** Today's matches dialog and its strict parsing; the network itself stays in PrayerManager. */
internal class HomeMatches191(private val screen: HomePresentation191) {
    fun showDialog() {
try {
var dm = screen.resources.getDisplayMetrics()
var box = LinearLayout(screen); box.setOrientation(LinearLayout.VERTICAL); var pp = (14 * dm.density).toInt(); box.setPadding(pp, (pp / 2), pp, 0)
var tv = TextView(screen); tv.setText("⚽ جاري جلب مباريات اليوم..."); tv.setTextColor(0xFFE8D89A.toInt()); tv.setTextSize(14f); box.addView(tv)
var scr = android.widget.ScrollView(screen); scr.addView(box)
val matchesDialog = PremiumDialogBuilder152(screen).setTitle("⚽ مباريات اليوم — بتوقيت الجزائر").setView(scr).setPositiveButton("إغلاق", null).setNeutralButton("إعادة المحاولة", { _, _ -> showDialog() }).create()
matchesDialog.show()
PrayerManager.fetchMatches({ res -> screen.runOnUiThread({ try {
if (screen.isFinishing || screen.isDestroyed || !matchesDialog.isShowing) return@runOnUiThread
box.removeAllViews()
val matchNow153 = System.currentTimeMillis()
if (res == null || res.equals("ERR") || res.isBlank()) { var e0: TextView = TextView(screen); e0.setText("⚠️ تعذر جلب المباريات — تحقق من الإنترنت"); e0.setTextColor(0xFFEEEEEE.toInt()); e0.setTextSize(14f); box.addView(e0); return@runOnUiThread }
var o = org.json.JSONObject(res)
var groups: java.util.LinkedHashMap<String, java.util.ArrayList<String>> = java.util.LinkedHashMap<String, java.util.ArrayList<String>>()
var games: org.json.JSONArray? = o.optJSONArray("games")
if (games != null) {
var comps: java.util.HashMap<Int, String> = java.util.HashMap<Int, String>()
var carr: org.json.JSONArray? = o.optJSONArray("competitions")
if (carr != null) { for (ci in 0 until carr!!.length()) { var cc = carr!!.getJSONObject(ci); try { comps.put(Integer.valueOf(cc.getInt("id")), cc.optString("name", "")) } catch (e3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e3) } } }
for (gi in 0 until games!!.length()) {
var g = games!!.getJSONObject(gi)
var home = g.optJSONObject("homeCompetitor"); var away = g.optJSONObject("awayCompetitor")
if (home == null || away == null) continue
val selectedLeague153 = MatchPolicy153.league365(g.optInt("competitionId", -1))
if (selectedLeague153.isEmpty()) continue
var nm: String = MatchPolicy153.team(home.optString("name", "")) + "  vs  " + MatchPolicy153.team(away.optString("name", ""))
var st: String = g.optString("startTime", "")
if (!MatchPolicy153.isToday(st, matchNow153)) continue
var tm: String = MatchPolicy153.time(st)
var grp: Int = g.optInt("statusGroup", 0)
var stat: String = MatchPolicy153.status(grp, g.optString("statusText", ""))
var lgRaw: String = comps.get(Integer.valueOf(g.optInt("competitionId", -1))) ?: g.optString("competitionDisplayName", "")
if (lgRaw == null || lgRaw.isEmpty()) lgRaw = "مباريات أخرى"
var lgAr: String = selectedLeague153
if (!groups.containsKey(lgAr)) groups.put(lgAr, java.util.ArrayList<String>())
var liveFirst: String = (if (grp == 3) "0" else "1") + tm
groups.get(lgAr)!!.add(liveFirst + "|" + nm + "|" + tm + "|" + stat)
}
} else {
if (!o.has("events")) throw IllegalArgumentException("Unrecognized match response")
var evs: org.json.JSONArray = (o.optJSONArray("events") ?: org.json.JSONArray())
for (i in 0 until evs.length()) {
var ev = evs.getJSONObject(i)
var lgAr: String = MatchPolicy153.leagueSportsDb(ev.optInt("idLeague", -1))
if (lgAr.isEmpty()) continue
val home153 = ev.optString("strHomeTeam", "")
val away153 = ev.optString("strAwayTeam", "")
if (home153.isBlank() || away153.isBlank()) continue
var nm = MatchPolicy153.team(home153) + "  vs  " + MatchPolicy153.team(away153)
val stamp153 = MatchPolicy153.sportsDbTimestamp(ev.optString("strTimestamp", ""), ev.optString("dateEvent", ""), ev.optString("strTime", ""))
if (!MatchPolicy153.isToday(stamp153, matchNow153)) continue
var tm = MatchPolicy153.time(stamp153)
var stat: String = MatchPolicy153.status(0, ev.optString("strStatus", ""))
if (!groups.containsKey(lgAr)) groups.put(lgAr, java.util.ArrayList<String>())
groups.get(lgAr)!!.add("1" + tm + "|" + nm + "|" + tm + "|" + stat)
}
}
if (o.optBoolean("partial153", false)) { box.addView(TextView(screen).apply { text = "تعذّر جلب بعض البيانات — قد يكون الجدول غير مكتمل"; setTextColor(0xFFF5D480.toInt()); textSize = 12f }) }
if (groups.isEmpty()) { var e2t: TextView = TextView(screen); e2t.setText(if (o.optBoolean("partial153", false)) "تعذّر جلب الجدول كاملًا — أعد المحاولة" else "لا توجد مباريات اليوم ضمن البطولات الخمس المختارة"); e2t.setTextColor(0xFFEEEEEE.toInt()); box.addView(e2t); return@runOnUiThread }
var order: Array<String> = MatchPolicy153.LEAGUES
var keys: java.util.ArrayList<String> = java.util.ArrayList<String>(groups.keys)
java.util.Collections.sort(keys, { a1, b1 -> var ia: Int = order.indexOf(a1); var ib: Int = order.indexOf(b1); var va: Int = (if (ia < 0) 900 else ia); var vb: Int = (if (ib < 0) 900 else ib); var c3: Int = Integer.valueOf(va).compareTo(Integer.valueOf(vb)); (if (c3 != 0) c3 else a1.compareTo(b1)) })
var shown: Int = 0
for (lg in keys) {
var lst: java.util.ArrayList<String>? = groups.get(lg)
if (lst == null) continue
java.util.Collections.sort(lst)
var hdr: TextView = TextView(screen); hdr.setText("🏆 " + lg + "  (" + lst.size + ")"); hdr.setTextColor(0xFFF5C542.toInt()); hdr.setTextSize(15f); hdr.setTypeface(null, android.graphics.Typeface.BOLD); hdr.setPadding(0, (10 * dm.density).toInt(), 0, (4 * dm.density).toInt())
box.addView(hdr)
for (ln0 in lst) {
var pr: Array<String> = ln0.split("|").toTypedArray()
var nm: String = (if (pr.size > 1) pr[1] else ""); var tm: String = (if (pr.size > 2) pr[2] else ""); var stat: String = (if (pr.size > 3) pr[3] else "")
var ln: TextView = TextView(screen); var sb2: StringBuilder = StringBuilder("  • ").append(nm); if (!tm.isEmpty()) sb2.append("  ⏰ ").append(tm); if (!stat.isEmpty()) sb2.append("  — ").append(stat)
ln.setText(sb2.toString()); if (stat.startsWith("🔴")) ln.setTextColor(0xFFFFD97A.toInt()) else ln.setTextColor(0xFFF2F6FC.toInt())
ln.setTextSize(13f); ln.setPadding(0, 2, 0, 2)
box.addView(PremiumMatchRow152.create(screen, nm, tm, stat))
shown++
if (shown >= 100) break
}
if (shown >= 100) { var more: TextView = TextView(screen); more.setText("… والمزيد"); more.setTextColor(0xFF8E9BB0.toInt()); box.addView(more); break }
}
} catch (e: Exception) {
box.removeAllViews()
box.addView(TextView(screen).apply { text = "تعذّر قراءة بيانات المباريات — أعد المحاولة"; setTextColor(0xFFF8F4E9.toInt()); textSize = 14f })
} }) })
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

}
