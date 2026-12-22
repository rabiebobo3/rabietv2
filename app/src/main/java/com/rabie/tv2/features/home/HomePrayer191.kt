package com.rabie.tv2.features.home

import com.rabie.tv2.R

import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.sources.*

/**
 * Prayer screen, adhan/weather and the location permission result.
 * Layout is intentionally the original approved design (mosque background, next-prayer card,
 * six cards, gold verse bar, location/city/close buttons). Nothing here is redesigned.
 */
internal class HomePrayer191(private val screen: HomePresentation191) {
    private var locWanted = false
    private val handlerPrayer = android.os.Handler(android.os.Looper.getMainLooper())

    private fun parseHM(s: String): Int = try { val p = s.split(":").toTypedArray(); Integer.parseInt(p[0].trim()) * 60 + Integer.parseInt(p[1].trim()) } catch (e: Exception) { 0 }

    fun setup() {
        try {
            val bp: View? = screen.findViewById(R.id.btn_home_prayer); if (bp != null) bp.setOnClickListener { showDialog() }
            val bw: View? = screen.findViewById(R.id.btn_home_weather); if (bw != null) bw.setOnClickListener { showWeatherDialog() }
            val bm: View? = screen.findViewById(R.id.btn_home_matches); if (bm != null) bm.setOnClickListener { screen.matches.showDialog() }
            val br: View? = screen.findViewById(R.id.btn_home_rows_pick); if (br != null) br.setOnClickListener { screen.rows.showPicker() }
            updatePill(); refreshWeather()
            val pc: View? = screen.findViewById(R.id.btn_home_prayer); if (pc != null) pc.postDelayed({ tick() }, 30000)
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun tick() {
        try { screen.prayerAccess.checkAndTrigger(screen); updatePill() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        if (!(screen.isFinishing || screen.isDestroyed)) screen.handler.postDelayed({ tick() }, 60000)
    }

    fun updatePill() {
        try {
            val t: TextView? = screen.findViewById(R.id.txt_prayer_next) ?: return
            val cal = java.util.Calendar.getInstance()
            val times = screen.prayerAccess.compute(screen.prayerAccess.getLat(screen), screen.prayerAccess.getLon(screen), cal)
            val now = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
            for (i in intArrayOf(0, 2, 3, 4, 5)) {
                val m: Int = if (times[i].isNaN()) -1 else Math.round(screen.prayerAccess.raa(times[i]) * 60).toInt() % (24 * 60)
                if (m >= now) { t!!.text = " " + screen.prayerAccess.names[i] + " " + screen.prayerAccess.fmt(times[i]); return }
            }
            t!!.text = " " + screen.prayerAccess.names[0] + " " + screen.prayerAccess.fmt(times[0])
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun showWeatherDialog() {
        try {
            val t = if (screen.prayerAccess.weatherTemperature.isEmpty()) "جاري الجلب..." else screen.prayerAccess.weatherTemperature + "°C — " + screen.prayerAccess.weatherDescription
            PremiumDialogBuilder152(screen).setTitle("⛅ الطقس — " + screen.prayerAccess.getCity(screen)).setMessage(t + "\n\nحسب موقعك الحالي")
                .setPositiveButton("🔄 تحديث") { _, _ -> refreshWeather(); Toast.makeText(screen, "🔄 جاري التحديث...", Toast.LENGTH_SHORT).show() }
                .setNegativeButton("إغلاق", null).show()
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun refreshWeather() {
        try {
            screen.prayerAccess.fetchWeather(screen, Runnable {
                screen.runOnUiThread {
                    if (screen.isFinishing || screen.isDestroyed) return@runOnUiThread
                    try {
                        val t: TextView? = screen.findViewById(R.id.txt_weather)
                        if (t != null && screen.prayerAccess.weatherTemperature.isNotEmpty()) t.text = " " + screen.prayerAccess.weatherTemperature + "°"
                    } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
                }
            })
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun onPermissionResult(requestCode: Int, grantResults: IntArray) {
        if (requestCode == 9201 && grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            if (locWanted) { locWanted = false; Toast.makeText(screen, "📍 جاري تحديد موقعك...", Toast.LENGTH_SHORT).show(); locate() }
        }
    }

    private fun locate() { screen.prayerAccess.smartLocate(screen) { ok, name ->
        try {
            if (ok) { updatePill(); refreshWeather(); Toast.makeText(screen, "✅ موقعك: " + name, Toast.LENGTH_LONG).show() }
            else Toast.makeText(screen, "⚠️ تعذر التحديد", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    } }

    /** Original approved prayer layout, verbatim apart from screen/context capabilities. */
    fun showDialog() {
try {
var dm = screen.resources.getDisplayMetrics()
var k: Float = Math.min(1.22f, Math.max(0.74f, screen.resources.getConfiguration().screenWidthDp / 640f))
var portrait: Boolean = (dm.widthPixels < dm.heightPixels)
var root = android.widget.FrameLayout(screen)
var bgiv = ImageView(screen); bgiv.setImageResource(R.drawable.bg_pack_1); bgiv.setScaleType(ImageView.ScaleType.CENTER_CROP); bgiv.setLayoutParams(android.widget.FrameLayout.LayoutParams(-1, -1)); root.addView(bgiv)
try {
var mf = java.io.File(screen.filesDir, "mosque_bg.jpg")
if (mf.exists()) { try { bgiv.setImageDrawable(android.graphics.drawable.BitmapDrawable(screen.resources, android.graphics.BitmapFactory.decodeFile(mf.getAbsolutePath()))) } catch (e9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e9) } }
else { Thread(object : Runnable { public override fun run() { try {
var c9 = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/mosque_bg.json").openConnection() as java.net.HttpURLConnection
c9.setRequestMethod("GET"); c9.setConnectTimeout(8000); c9.setReadTimeout(10000)
if (c9.getResponseCode() == 200) { var b9: String = c9.getInputStream().bufferedReader().use { it.readText() }; try { c9.disconnect() } catch (e8: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e8) }
b9 = b9.trim(); if (b9.startsWith("\"")) b9 = b9.substring(1); if (b9.endsWith("\"")) b9 = b9.substring(0, b9.length - 1)
var raw9 = java.util.zip.GZIPInputStream(java.io.ByteArrayInputStream(android.util.Base64.decode(b9, android.util.Base64.NO_WRAP)))
var out9 = java.io.File(screen.filesDir, "mosque_bg.jpg"); var f9 = java.io.FileOutputStream(out9); var buf9 = ByteArray(16384); var n9: Int = raw9.read(buf9)
while (n9 > 0) { f9.write(buf9, 0, n9); n9 = raw9.read(buf9) }; f9.close(); raw9.close()
screen.runOnUiThread({ try { bgiv.setImageDrawable(android.graphics.drawable.BitmapDrawable(screen.resources, android.graphics.BitmapFactory.decodeFile(out9.getAbsolutePath()))) } catch (e8: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e8) } })
} else { try { c9.disconnect() } catch (e8: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e8) } }
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } } }).start() }
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var scrim = View(screen); scrim.setBackgroundColor(0x8F050A18.toInt()); scrim.setLayoutParams(android.widget.FrameLayout.LayoutParams(-1, -1)); root.addView(scrim)
var content = LinearLayout(screen); content.setOrientation(LinearLayout.VERTICAL); content.setGravity(android.view.Gravity.CENTER_HORIZONTAL); var cp = (((10) * k) * dm.density).toInt(); content.setPadding(cp, (((8) * k) * dm.density).toInt(), cp, cp)
var scrl = android.widget.ScrollView(screen); scrl.setFillViewport(true); scrl.setLayoutParams(android.widget.FrameLayout.LayoutParams(-1, -1)); scrl.addView(content); root.addView(scrl)
// الرأس
var brand = TextView(screen); brand.setText("🕌 Rabie pro"); brand.setTextColor(0xFFF5C542.toInt()); brand.setTextSize((12 * k)); brand.setTypeface(null, android.graphics.Typeface.BOLD); brand.setGravity(android.view.Gravity.CENTER); brand.setBackgroundResource(R.drawable.bg_pill_dark); brand.setPadding((((14) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt(), (((14) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt()); content.addView(brand)
var title = TextView(screen); title.setText("مواقيت الصلاة"); title.setTextColor(0xFFF5C542.toInt()); title.setTextSize((24 * k)); title.setTypeface(null, android.graphics.Typeface.BOLD); title.setGravity(android.view.Gravity.CENTER); title.setShadowLayer(4f, 0f, 2f, 0xAA000000.toInt()); var tlp0 = LinearLayout.LayoutParams(-2, -2); tlp0.topMargin = (((4) * k) * dm.density).toInt(); title.setLayoutParams(tlp0); content.addView(title)
var cityName0: String = screen.prayerAccess.getCity(screen); if (!screen.prayerAccess.hasArabic(cityName0)) cityName0 = "تلقائي"
var loc = TextView(screen); loc.setText("📍 " + cityName0 + " · الجزائر"); loc.setTextColor(0xFFF2F6FC.toInt()); loc.setTextSize((13 * k)); loc.setGravity(android.view.Gravity.CENTER); loc.setBackgroundResource(R.drawable.bg_pill_dark); loc.setPadding((((14) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt(), (((14) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt()); var lp0 = LinearLayout.LayoutParams(-2, -2); lp0.topMargin = (((5) * k) * dm.density).toInt(); loc.setLayoutParams(lp0); content.addView(loc)
// الوسط: ساعة يسار + بطاقة القادمة وسط + مساحة يمين (يظهر المسجد)
var mid = LinearLayout(screen); mid.setOrientation((if (portrait) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL)); mid.setGravity(android.view.Gravity.CENTER); var mlp = LinearLayout.LayoutParams(-1, -2); mlp.topMargin = (((8) * k) * dm.density).toInt(); mid.setLayoutParams(mlp); content.addView(mid)
var leftCol = LinearLayout(screen); leftCol.setOrientation(LinearLayout.VERTICAL); leftCol.setGravity(android.view.Gravity.CENTER); var lcp: LinearLayout.LayoutParams = (if (portrait) LinearLayout.LayoutParams(-1, -2) else { var x: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, -2); x.weight = 0.34f; x }); leftCol.setLayoutParams(lcp); mid.addView(leftCol)
var clock = TextView(screen); clock.setTextColor(0xFFFFFFFF.toInt()); clock.setTextSize((38 * k)); clock.setTypeface(null, android.graphics.Typeface.BOLD); clock.setGravity(android.view.Gravity.CENTER); clock.setShadowLayer(6f, 0f, 3f, 0xCC000000.toInt()); leftCol.addView(clock)
var hij = TextView(screen); hij.setTextColor(0xFFE8D89A.toInt()); hij.setTextSize((13 * k)); hij.setGravity(android.view.Gravity.CENTER); leftCol.addView(hij)
var greg = TextView(screen); greg.setTextColor(0xFFE6ECF7.toInt()); greg.setTextSize((12 * k)); greg.setGravity(android.view.Gravity.CENTER); greg.setBackgroundResource(R.drawable.bg_pill_dark); greg.setPadding((((10) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt(), (((10) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt()); var glp = LinearLayout.LayoutParams(-2, -2); glp.topMargin = (((4) * k) * dm.density).toInt(); greg.setLayoutParams(glp); leftCol.addView(greg)
var nextCard = LinearLayout(screen); nextCard.setOrientation(LinearLayout.VERTICAL); nextCard.setGravity(android.view.Gravity.CENTER); nextCard.setBackgroundResource(R.drawable.bg_navy_panel); var np2 = (((10) * k) * dm.density).toInt(); nextCard.setPadding(np2, np2, np2, np2); var ncp: LinearLayout.LayoutParams = (if (portrait) LinearLayout.LayoutParams(-1, -2) else { var x2: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, -2); x2.weight = 0.32f; x2 }); ncp.topMargin = ((if (portrait) 8 else 0) * dm.density).toInt(); nextCard.setLayoutParams(ncp); mid.addView(nextCard)
var nxLbl = TextView(screen); nxLbl.setText("الصلاة القادمة"); nxLbl.setTextColor(0xFFE8D89A.toInt()); nxLbl.setTextSize((12 * k)); nxLbl.setGravity(android.view.Gravity.CENTER); nextCard.addView(nxLbl)
var nxName = TextView(screen); nxName.setTextColor(0xFFF5C542.toInt()); nxName.setTextSize((27 * k)); nxName.setTypeface(null, android.graphics.Typeface.BOLD); nxName.setGravity(android.view.Gravity.CENTER); nextCard.addView(nxName)
var nxTimer = TextView(screen); nxTimer.setTextColor(0xFFFFFFFF.toInt()); nxTimer.setTextSize((19 * k)); nxTimer.setTypeface(null, android.graphics.Typeface.BOLD); nxTimer.setGravity(android.view.Gravity.CENTER); nxTimer.setBackgroundResource(R.drawable.bg_pill_dark); nxTimer.setPadding((((16) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt(), (((16) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt()); var tlp = LinearLayout.LayoutParams(-2, -2); tlp.topMargin = (((5) * k) * dm.density).toInt(); nxTimer.setLayoutParams(tlp); nextCard.addView(nxTimer)
var nxCap = TextView(screen); nxCap.setText("يتبقى للأذان"); nxCap.setTextColor(0xFF8E9BB0.toInt()); nxCap.setTextSize((11 * k)); nxCap.setGravity(android.view.Gravity.CENTER); nxCap.setPadding(0, (((3) * k) * dm.density).toInt(), 0, 0); nextCard.addView(nxCap)
if (!portrait) { var spacer = View(screen); var spp = LinearLayout.LayoutParams(0, 1); spp.weight = 0.34f; spacer.setLayoutParams(spp); mid.addView(spacer) }
// صف البطاقات الست
var row = LinearLayout(screen); row.setOrientation(LinearLayout.HORIZONTAL); var rlp = LinearLayout.LayoutParams(-1, -2); rlp.topMargin = (((10) * k) * dm.density).toInt(); row.setLayoutParams(rlp); content.addView(row)
var nameTvs: Array<TextView?> = arrayOfNulls<TextView>(6)
var timeTvs: Array<TextView?> = arrayOfNulls<TextView>(6)
var cells: Array<LinearLayout?> = arrayOfNulls<LinearLayout>(6)
for (ix in 0..5) {
var cell = LinearLayout(screen); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(android.view.Gravity.CENTER); cell.setBackgroundResource(R.drawable.bg_prayer_card); var q = (((3) * k) * dm.density).toInt(); cell.setPadding(q, (((7) * k) * dm.density).toInt(), q, (((7) * k) * dm.density).toInt()); var clp2 = LinearLayout.LayoutParams(0, -2); clp2.weight = 1f; if (ix < 5) clp2.rightMargin = (((4) * k) * dm.density).toInt(); cell.setLayoutParams(clp2)
var tn = TextView(screen); tn.setText(screen.prayerAccess.names[ix]); tn.setTextColor(0xFFE8D89A.toInt()); tn.setTextSize((12 * k)); tn.setGravity(android.view.Gravity.CENTER); cell.addView(tn)
var tt = TextView(screen); tt.setTextColor(0xFFFFFFFF.toInt()); tt.setTextSize((14 * k)); tt.setTypeface(null, android.graphics.Typeface.BOLD); tt.setGravity(android.view.Gravity.CENTER); cell.addView(tt)
nameTvs[ix] = tn; timeTvs[ix] = tt; cells[ix] = cell
row.addView(cell)
}
// شريط الآية الذهبي بعرض الشاشة
var verse = TextView(screen); verse.setText("﴿ إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ﴾"); verse.setTextColor(0xFF0A1626.toInt()); verse.setTextSize((13 * k)); verse.setTypeface(null, android.graphics.Typeface.BOLD); verse.setGravity(android.view.Gravity.CENTER); verse.setBackgroundResource(R.drawable.bg_gold_fill); verse.setPadding((((10) * k) * dm.density).toInt(), (((7) * k) * dm.density).toInt(), (((10) * k) * dm.density).toInt(), (((7) * k) * dm.density).toInt()); var vlp = LinearLayout.LayoutParams(-1, -2); vlp.topMargin = (((10) * k) * dm.density).toInt(); verse.setLayoutParams(vlp); content.addView(verse)
// أزرار صغيرة أسفل الشريط
var btns = LinearLayout(screen); btns.setOrientation(LinearLayout.HORIZONTAL); btns.setGravity(android.view.Gravity.CENTER); var blp = LinearLayout.LayoutParams(-2, -2); blp.topMargin = (((8) * k) * dm.density).toInt(); btns.setLayoutParams(blp); content.addView(btns)
var dlg0: AlertDialog? = null
var bloc = Button(screen); bloc.setText("📍 موقعي"); bloc.setTextColor(0xFFF2F6FC.toInt()); bloc.setTextSize((12 * k)); bloc.setBackgroundResource(R.drawable.bg_pill_dark); bloc.setPadding((((12) * k) * dm.density).toInt(), 0, (((12) * k) * dm.density).toInt(), 0); bloc.setOnClickListener({ v -> try {
if (android.os.Build.VERSION.SDK_INT >= 23 && androidx.core.content.ContextCompat.checkSelfPermission(screen, android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) { locWanted = true; screen.requestPermissions(arrayOf<String>(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION), 9201); return@setOnClickListener; }
Toast.makeText(screen, "📍 جاري تحديد موقعك...", Toast.LENGTH_SHORT).show()
screen.prayerAccess.smartLocate(screen, { ok3, nm3 -> try { if (ok3) { updatePill(); refreshWeather(); try { dlg0!!.dismiss() } catch (e4: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e4) } } else Toast.makeText(screen, "⚠️ تعذر التحديد", Toast.LENGTH_LONG).show() } catch (e4: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e4) } })
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }); btns.addView(bloc)
var bcity = Button(screen); bcity.setText("🏙️ مدينة"); bcity.setTextColor(0xFFF2F6FC.toInt()); bcity.setTextSize((12 * k)); bcity.setBackgroundResource(R.drawable.bg_pill_dark); bcity.setPadding((((12) * k) * dm.density).toInt(), 0, (((12) * k) * dm.density).toInt(), 0); var b1lp = LinearLayout.LayoutParams(-2, -2); b1lp.leftMargin = (((8) * k) * dm.density).toInt(); bcity.setLayoutParams(b1lp); bcity.setOnClickListener({ v -> try {
var names = arrayOfNulls<String>(screen.prayerAccess.cities.size)
for (i in 0 until screen.prayerAccess.cities.size) names[i] = screen.prayerAccess.cities[i][0]
PremiumDialogBuilder152(screen).setTitle("🏙️ اختر مدينتك").setItems(names, { d, w -> try { var row2 = screen.prayerAccess.cities[w]; screen.prayerAccess.setCity(screen, row2[0], row2[1], row2[2]); updatePill(); refreshWeather(); try { dlg0!!.dismiss() } catch (e4: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e4) } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }).show()
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }); btns.addView(bcity)
var bclose = Button(screen); bclose.setText("إغلاق"); bclose.setTextColor(0xFF0A1626.toInt()); bclose.setTextSize((12 * k)); bclose.setTypeface(null, android.graphics.Typeface.BOLD); bclose.setBackgroundResource(R.drawable.bg_gold_fill); bclose.setPadding((((14) * k) * dm.density).toInt(), 0, (((14) * k) * dm.density).toInt(), 0); var b2lp = LinearLayout.LayoutParams(-2, -2); b2lp.leftMargin = (((8) * k) * dm.density).toInt(); bclose.setLayoutParams(b2lp); btns.addView(bclose)
var dlg: AlertDialog = PremiumDialogBuilder152(screen).setView(root).create(); dlg0 = dlg
dlg.show()
try { dlg.window!!.setLayout(-1, -1); dlg.window!!.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(0x00000000)) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
try { if (android.os.Build.VERSION.SDK_INT >= 24) { var ic = android.icu.util.IslamicCalendar(); var df = android.icu.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale("ar")); df.setCalendar(ic); hij.setText("هـ " + df.format(java.util.Date())) } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
try { var dg = java.text.SimpleDateFormat("EEEE d MMMM yyyy", java.util.Locale("ar")); greg.setText(dg.format(java.util.Date())) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
var tick = object : Runnable {
public override fun run() {
try {
var now = java.util.Calendar.getInstance()
clock.setText(java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(now.getTime()))
var times: Array<Double> = screen.prayerAccess.compute(screen.prayerAccess.getLat(screen), screen.prayerAccess.getLon(screen), now)
var nowMin: Int = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
var nextIdx: Int = -1; var nextMin: Int = 0
var order2: IntArray = intArrayOf(0, 2, 3, 4, 5)
for (ix in order2) { var tMin: Int = parseHM(screen.prayerAccess.fmt(times[ix])); if (tMin > nowMin && nextIdx < 0) { nextIdx = ix; nextMin = tMin } }
var diffSec: Long = 0
if (nextIdx < 0) { var tmF = java.util.Calendar.getInstance(); tmF.add(java.util.Calendar.DATE, 1); var tF: Array<Double> = screen.prayerAccess.compute(screen.prayerAccess.getLat(screen), screen.prayerAccess.getLon(screen), tmF); nextIdx = 0; nextMin = parseHM(screen.prayerAccess.fmt(tF[0])); diffSec = ((24*60 - nowMin + nextMin) * 60L) - now.get(java.util.Calendar.SECOND) } else { diffSec = ((nextMin - nowMin) * 60L) - now.get(java.util.Calendar.SECOND) }
nxName.setText(screen.prayerAccess.names[nextIdx])
var hh: Long = diffSec / 3600; var mm: Long = (diffSec % 3600) / 60; var ss: Long = diffSec % 60
nxTimer.setText(String.format(java.util.Locale.US, "%02d:%02d:%02d", hh, mm, ss))
for (ix2 in 0..5) {
var cellX: LinearLayout? = cells[ix2]; var tnX: TextView? = nameTvs[ix2]; var ttX: TextView? = timeTvs[ix2]
if (cellX == null || tnX == null || ttX == null) continue
var on: Boolean = (ix2 == nextIdx)
cellX.setActivated(on)
tnX.setTextColor((if (on) 0xFF0A1226 else 0xFFE8D89A).toInt())
ttX.setTextColor((if (on) 0xFF0A1226 else 0xFFFFFFFF).toInt())
if (ttX != null) ttX.setText(screen.prayerAccess.fmt(times[ix2]))
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
handlerPrayer.postDelayed(this, 1000)
}
}
handlerPrayer.post(tick)
dlg.setOnDismissListener({ handlerPrayer.removeCallbacksAndMessages(null) })
bclose.setOnClickListener({ v -> try { dlg.dismiss() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
}
