package com.rabie.tv2.features.guide

import com.rabie.tv2.domain.guide.MatchPolicy153

import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import android.content.Context;
import android.media.MediaPlayer;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.guide.PrayerTimes191
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*
// ═══════ 🕌 مدير المواقيت: حساب فلكي محلي (بلا إنترنت) + أذان + موقع ═══════
object PrayerManager {
    val NAMES = arrayOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
    val CITIES = arrayOf(
        arrayOf("الجزائر العاصمة", "36.7538", "3.0588"), arrayOf("سطيف", "36.1911", "5.4137"),
        arrayOf("وهران", "35.6971", "0.6308"), arrayOf("قسنطينة", "36.365", "6.6147"),
        arrayOf("عنابة", "36.9", "7.7667"), arrayOf("باتنة", "35.5559", "6.1741"),
        arrayOf("ورقلة", "31.9527", "5.3335"), arrayOf("بجاية", "36.7509", "5.0567"),
        arrayOf("تلمسان", "34.8828", "1.315"), arrayOf("بسكرة", "34.8504", "5.7281"),
        arrayOf("غرداية", "32.4909", "3.6735"), arrayOf("مكة المكرمة", "21.4225", "39.8262"),
        arrayOf("المدينة المنورة", "24.4686", "39.6142")
    )

    private var mp: MediaPlayer? = null
    private val triggered: HashSet<String> = HashSet<String>()

    fun prefs(c: Context): android.content.SharedPreferences = c.getSharedPreferences("prayer_ui", Context.MODE_PRIVATE)

    fun getLat(c: Context): Double { try { return java.lang.Double.parseDouble(SettingsFeatureAccess191.readString(prefs(c), "lat", "36.1911")) } catch (e: Exception) { return 36.1911 } }
    fun getLon(c: Context): Double { try { return java.lang.Double.parseDouble(SettingsFeatureAccess191.readString(prefs(c), "lon", "5.4137")) } catch (e: Exception) { return 5.4137 } }
    fun getCity(c: Context): String = SettingsFeatureAccess191.readString(prefs(c), "city", "سطيف")

    fun setCity(c: Context, name: String, lat: String, lon: String) {
        SettingsFeatureAccess191.writeAll(prefs(c), linkedMapOf("city" to com.rabie.tv2.domain.settings.SettingValue191.Text(name), "lat" to com.rabie.tv2.domain.settings.SettingValue191.Text(lat), "lon" to com.rabie.tv2.domain.settings.SettingValue191.Text(lon)))
    }

    // حساب المواقيت (خوارزمية فلكية معيارية — فجر18° عشاء17°)
    fun compute(lat: Double, lon: Double, cal: Calendar): Array<Double> = com.rabie.tv2.domain.guide.PrayerTimes191.compute(lat, lon, cal)
    fun raa(x: Double): Double = com.rabie.tv2.domain.guide.PrayerTimes191.raa(x)
    fun fmt(t: Double): String = com.rabie.tv2.domain.guide.PrayerTimes191.fmt(t)
    private fun toMin(t: Double): Int = com.rabie.tv2.domain.guide.PrayerTimes191.toMin(t)

    // 📢 فحص الأذان — يُستدعى دورياً (كل دقيقة)
    fun checkAndTrigger(c: Context) {
        try {
            val cal = Calendar.getInstance()
            val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val dayKey = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
            val times = compute(getLat(c), getLon(c), cal)
            // المواقيت المؤذن بها: 0 الفجر، 2 الظهر، 3 العصر، 4 المغرب، 5 العشاء (الشروق 1 بلا أذان)
            val idxs = intArrayOf(0, 2, 3, 4, 5)
            for (i in idxs) {
                val tm = toMin(times[i]); if (tm < 0) continue
                val key = dayKey + "_" + i
                if (now >= tm && now < tm + 2 && !triggered.contains(key)) {
                    triggered.add(key)
                    playAdhan(c, NAMES[i])
                    return
                }
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun playAdhan(c: Context, name: String) {
        try {
            showAdhanToast(c, name)
            val f = java.io.File(c.getFilesDir(), "adhan.mp3")
            if (f.exists() && f.length() > 10000) {
                try { mp?.release() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
                mp = MediaPlayer()
                mp!!.setDataSource(f.getAbsolutePath())
                mp!!.prepare()
                mp!!.start()
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun showAdhanToast(c: Context, name: String) {
        try { android.widget.Toast.makeText(c, "🕌 حان الآن وقت صلاة " + name, android.widget.Toast.LENGTH_LONG).show() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun downloadAdhan(c: Context) {
        Thread(object : Runnable { public override fun run() {
            try {
                val f = java.io.File(c.getFilesDir(), "adhan.mp3")
                if (f.exists() && f.length() > 10000) return
                val conn = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/adhan.json").openConnection() as java.net.HttpURLConnection
                conn.setRequestMethod("GET"); conn.setConnectTimeout(10000); conn.setReadTimeout(30000)
                if (conn.getResponseCode() == 200) {
                    var b64 = conn.getInputStream().bufferedReader().use { it.readText() }
                    try { conn.disconnect() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
                    b64 = b64.trim(); if (b64.startsWith("\"")) b64 = b64.substring(1); if (b64.endsWith("\"")) b64 = b64.substring(0, b64.length - 1)
                    val data = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP)
                    if (data.size > 10000) {
                        val tmp = java.io.File(c.getFilesDir(), "adhan.tmp")
                        val fos = java.io.FileOutputStream(tmp); fos.write(data); fos.close()
                        val dst = java.io.File(c.getFilesDir(), "adhan.mp3"); if (dst.exists()) dst.delete()
                        tmp.renameTo(dst)
                    }
                } else { try { conn.disconnect() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) } }
            } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        } }).start()
    }

    // 📍 موقع تلقائي (آخر معروف GPS/شبكة)
    fun autoLocate(c: Context): Boolean {
        try {
            val lm = c.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
            var best: android.location.Location? = null
            val providers = arrayOf(android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER, android.location.LocationManager.PASSIVE_PROVIDER)
            for (p in providers) { try { val l = lm.getLastKnownLocation(p); if (l != null && (best == null || l.getTime() > best!!.getTime())) best = l } catch (e: SecurityException) {} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
            if (best != null) {
                var cName: String = "تلقائي"
                try {
                    var gc = android.location.Geocoder(c, java.util.Locale("ar"))
                    var lst = gc.getFromLocation(best!!.getLatitude(), best!!.getLongitude(), 1)
                    if (lst != null && lst.size > 0) {
                        var l0 = lst.get(0)
                        var nm: String = if (l0.getLocality() != null) l0.getLocality() else (if (l0.getSubAdminArea() != null) l0.getSubAdminArea() else (if (l0.getAdminArea() != null) l0.getAdminArea() else ""))
                        if (!nm!!.isEmpty()) cName = nm
                    }
                } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
                setCity(c, cName, String.format(Locale.US, "%.4f", best!!.getLatitude()), String.format(Locale.US, "%.4f", best!!.getLongitude()))
                return true
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        return false
    }

    // 📍 تحديد ذكي: إحداثيات GPS/الشبكة + اسم المدينة بالعربي دائماً (Geocoder عربي → IP عربي → أقرب مدينة)
    fun smartLocate(c: Context, onDone: (Boolean, String) -> Unit) {
        Thread(object : Runnable { public override fun run() {
            var ok: Boolean = false
            var la: Double = 0.0; var lo: Double = 0.0
            // 1) الإحداثيات من الجهاز
            try {
                val lm = c.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
                var best: android.location.Location? = null
                val providers = arrayOf(android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER, android.location.LocationManager.PASSIVE_PROVIDER)
                for (pr in providers) { try { val l = lm.getLastKnownLocation(pr); if (l != null && (best == null || l.getTime() > best!!.getTime())) best = l } catch (e: SecurityException) {} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
                if (best != null) { la = best!!.getLatitude(); lo = best!!.getLongitude(); ok = true }
            } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            var nm: String = ""
            // 2) الاسم: Geocoder بالعربي (يقبل فقط إن كان حروف عربية)
            if (ok) {
                try {
                    var gc = android.location.Geocoder(c, java.util.Locale("ar"))
                    var lst = gc.getFromLocation(la, lo, 1)
                    if (lst != null && lst.size > 0) {
                        var l0 = lst.get(0)
                        var cand: String = if (l0.getLocality() != null) l0.getLocality() else (if (l0.getSubAdminArea() != null) l0.getSubAdminArea() else (if (l0.getAdminArea() != null) l0.getAdminArea() else ""))
                        if (hasArabic(cand)) nm = cand
                    }
                } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
            }
            // 3) الاسم عبر IP (يرجع عربي)
            if (nm.isEmpty()) {
                try {
                    var conn = java.net.URL("http://ip-api.com/json/?fields=status,city,lat,lon&lang=ar").openConnection() as java.net.HttpURLConnection
                    conn.setRequestMethod("GET"); conn.setConnectTimeout(7000); conn.setReadTimeout(7000)
                    if (conn.getResponseCode() == 200) {
                        var o = org.json.JSONObject(conn.getInputStream().bufferedReader().use { it.readText() })
                        try { conn.disconnect() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
                        if (o.optString("status", "").equals("success")) {
                            var cn: String = o.optString("city", "")
                            if (hasArabic(cn)) nm = cn
                            if (!ok) { try { la = o.getDouble("lat"); lo = o.getDouble("lon"); ok = true } catch (e3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e3) } }
                        }
                    } else { try { conn.disconnect() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) } }
                } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            }
            // 4) أقرب مدينة من القائمة (إن كان الاسم لا يزال لاتينياً/فارغاً والمسافة قريبة)
            if (nm.isEmpty() && ok) {
                try { nm = nearestCityName(la, lo) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            }
            if (nm.isEmpty()) nm = "تلقائي"
            if (ok) setCity(c, nm, String.format(java.util.Locale.US, "%.4f", la), String.format(java.util.Locale.US, "%.4f", lo))
            var fOk: Boolean = ok; var fNm: String = nm
            android.os.Handler(android.os.Looper.getMainLooper()).post({ onDone(fOk, fNm) })
        } }).start()
    }
    fun hasArabic(s: String): Boolean {
        try { if (s == null || s.isEmpty()) return false; for (ch in s.toCharArray()) if (Character.UnicodeBlock.of(ch) == Character.UnicodeBlock.ARABIC) return true } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        return false
    }
    fun nearestCityName(lat: Double, lon: Double): String {
        try {
            var bestN: String = ""; var bestD: Double = 1e9
            for (row in CITIES) {
                try {
                    var cla: Double = java.lang.Double.parseDouble(row[1]); var clo: Double = java.lang.Double.parseDouble(row[2])
                    var dx: Double = (cla - lat); var dy: Double = (clo - lon) * Math.cos(Math.toRadians(lat))
                    var d: Double = Math.sqrt(dx * dx + dy * dy) * 111.0
                    if (d < bestD) { bestD = d; bestN = row[0] }
                } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
            }
            if (bestD < 30.0) return bestN
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        return ""
    }

    // ⛅ الطقس من Open-Meteo (مجاني بلا مفتاح)
    var wTemp: String = ""; var wDesc: String = ""
    fun fetchWeather(c: Context, onDone: Runnable) {
        Thread(object : Runnable { public override fun run() {
            try {
                val lat = getLat(c); val lon = getLon(c)
                val conn = java.net.URL("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon + "&current_weather=true").openConnection() as java.net.HttpURLConnection
                conn.setRequestMethod("GET"); conn.setConnectTimeout(8000); conn.setReadTimeout(8000)
                var t = ""; var code = -1
                if (conn.getResponseCode() == 200) {
                    val o = org.json.JSONObject(conn.getInputStream().bufferedReader().use { it.readText() })
                    try { conn.disconnect() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
                    val cw = o.getJSONObject("current_weather")
                    t = String.format(Locale.US, "%.0f", cw.getDouble("temperature"))
                    code = cw.getInt("weathercode")
                    var d = "صافٍ ☀️"
                    if (code in 1..2) d = "صافٍ جزئياً 🌤️" else if (code == 3) d = "غائم ☁️" else if (code in 45..48) d = "ضباب 🌫️" else if (code in 51..67 || code in 80..82) d = "مطر 🌧️" else if (code in 71..77 || code in 85..86) d = "ثلج ❄️" else if (code in 95..99) d = "عواصف ⛈️"
                    wDesc = d
                } else { try { conn.disconnect() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) } }
                wTemp = t
                try { onDone.run() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            } catch (e: Exception) { wTemp = ""; try { onDone.run() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) } }
        } }).start()
    }

    // ⚽ مباريات اليوم — TheSportsDB
    fun fetchMatches(onDone: (String) -> Unit) {
        Thread(object : Runnable { public override fun run() {
            // 1) 365scores — تغطية كاملة: أبطال أوروبا والكبار (مئات المباريات يومياً)
            try {
                val matchDay153 = java.net.URLEncoder.encode(MatchPolicy153.requestDay(System.currentTimeMillis()), "UTF-8")
                var c1 = java.net.URL("https://webws.365scores.com/web/games/?appTypeId=5&langId=27&timezoneName=Africa%2FAlgiers&userCountryId=21&sports=1&competitions=7,11,17,35,572&startDate=" + matchDay153 + "&endDate=" + matchDay153).openConnection() as java.net.HttpURLConnection
                c1.setRequestMethod("GET"); c1.setConnectTimeout(8000); c1.setReadTimeout(10000)
                var b1: String = ""
                if (c1.getResponseCode() == 200) { b1 = c1.getInputStream().bufferedReader().use { it.readText() } }
                try { c1.disconnect() } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
                if (b1.contains("\"games\"")) { onDone(b1); return }
            } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            // The fallback uses UTC calendar days: Algeria's day spans two UTC dates.
            try {
                val now153 = System.currentTimeMillis()
                val dates153 = arrayOf(MatchPolicy153.previousDay(now153), MatchPolicy153.day(now153))
                val merged153 = org.json.JSONArray()
                val seen153 = java.util.HashSet<String>()
                var success153 = 0
                for (day153 in dates153) {
                    var loaded153 = false
                    for (key153 in arrayOf("123", "3")) {
                        var conn153: java.net.HttpURLConnection? = null
                        try {
                            conn153 = java.net.URL("https://www.thesportsdb.com/api/v1/json/" + key153 + "/eventsday.php?d=" + day153 + "&s=Soccer").openConnection() as java.net.HttpURLConnection
                            conn153.connectTimeout = 4000; conn153.readTimeout = 6000
                            if (conn153.responseCode == 200) {
                                val obj153 = org.json.JSONObject(conn153.inputStream.bufferedReader().use { it.readText() })
                                if (obj153.has("events")) {
                                    val events153 = obj153.optJSONArray("events") ?: org.json.JSONArray()
                                    for (i153 in 0 until events153.length()) {
                                        val event153 = events153.getJSONObject(i153)
                                        val identity153 = event153.optString("idEvent", event153.toString())
                                        if (seen153.add(identity153)) merged153.put(event153)
                                    }
                                    loaded153 = true
                                }
                            }
                        } catch (_: Exception) {} finally { try { conn153?.disconnect() } catch (_: Exception) {} }
                        if (loaded153) break
                    }
                    if (loaded153) success153++
                }
                if (success153 == 0) onDone("ERR") else onDone(org.json.JSONObject().put("events", merged153).put("partial153", success153 < dates153.size).toString())
            } catch (e: Exception) { onDone("ERR") }
        } }).start()
    }}
