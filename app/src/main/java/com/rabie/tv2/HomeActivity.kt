package com.rabie.tv2
import android.content.DialogInterface

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Button;
import android.net.Uri;
import com.bumptech.glide.Glide;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;

class HomeActivity : AppCompatActivity() {

private  var handler: Handler = Handler()

 protected override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState);
CrashGuard.install(getApplicationContext());
MemoryManager.start(getApplicationContext());
setContentView(R.layout.activity_home);
OfflineDownloads148.installEntry(this);
hideSystemUI();
var cards: IntArray = intArrayOf(R.id.btn_home_live, R.id.btn_home_movies, R.id.btn_home_series, R.id.btn_home_account, R.id.btn_home_change, R.id.btn_home_settings, R.id.btn_home_refresh, R.id.btn_home_exit)
for (id in cards) setupCard(id);
bind(R.id.btn_home_live, { ->  openMain(      "live"      , null) });
bind(R.id.btn_home_movies, { ->  openMain(      "movie"      , null) });
bind(R.id.btn_home_series, { ->  openMain(      "series"      , null) });
bind(R.id.btn_home_account, this::showAccountDialog);
bind(R.id.btn_home_change, { ->  openMain(null,       "cloud"      ) });
bind(R.id.btn_home_settings, { ->  openMain(null,       "settings"      ) });
bind(R.id.btn_home_refresh, { ->
val key="next_network_"+getSharedPreferences("servers",MODE_PRIVATE).getString("active_server","")
val pref=getSharedPreferences("home_refresh151",MODE_PRIVATE)
val network=pref.getBoolean(key,false)
pref.edit().putBoolean(key,!network).apply()
openMain(null,if(network)"refresh_network151" else "refresh_cache151")
});
bind(R.id.btn_home_exit, this::showUnifiedExitDialog);
var first: View = findViewById(R.id.btn_home_live)
if (first != null) first.requestFocus();
animateEntrance();
showWelcomeOnce();
setupLauncherUI();
checkAppUpdate();
try { if (getIntent() != null && getIntent().getBooleanExtra("open_rows_picker", false)) { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ -> try { showRowsPicker() } catch (eP: Exception) {} }, 700); } } catch (e: Exception) {}
}

protected override fun onNewIntent(intent: android.content.Intent?) {
super.onNewIntent(intent);
try { if (intent != null && intent.getBooleanExtra("open_rows_picker", false)) { android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ -> try { showRowsPicker() } catch (eP: Exception) {} }, 500); } } catch (e: Exception) {}
}

// ═══════ 🎨 نظام اللانشر: خلفيات + بانر متبدل + ساعة + توهج ═══════
private var heroIdx: Int = 0
private var heroImgs: IntArray = intArrayOf(R.drawable.bg_pack_1, R.drawable.bg_pack_1, R.drawable.bg_pack_1, R.drawable.bg_pack_1)
private fun bgPrefs(): SharedPreferences { return getSharedPreferences("home_ui", MODE_PRIVATE); }
private fun bgFile(i: Int): java.io.File { return java.io.File(getFilesDir(), "bg_" + i + ".jpg"); }
private fun setBgInto(iv: ImageView, i: Int) {
try {
var f: java.io.File = bgFile(i);
if (f.exists() && f.length() > 1000) Glide.with(this).load(f).centerCrop().into(iv); else iv.setImageResource(R.drawable.bg_pack_1);
} catch (e: Exception) { try { iv.setImageResource(R.drawable.bg_pack_1); } catch (e2: Exception) {} }
}
private fun applyHomeBg() {
try {
var iv: ImageView = findViewById<ImageView>(R.id.iv_home_bg) ?: return
var b: Int = bgPrefs().getInt("bg", 0)
if (b == -1) {
var f: java.io.File = java.io.File(getFilesDir(), "home_bg_custom.jpg");
if (f.exists()) { Glide.with(this).load(f).centerCrop().into(iv); return; };
b = 0;
}
setBgInto(iv, b);
} catch (e: Exception) {}
}
private fun downloadBgs() {
Thread(object : Runnable { public override fun run() {
for (i in 1..3) {
try {
var f: java.io.File = bgFile(i);
if (f.exists() && f.length() > 1000) continue;
var conn: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/bg_" + i + ".json").openConnection() as java.net.HttpURLConnection);
conn.setRequestMethod("GET"); conn.setConnectTimeout(8000); conn.setReadTimeout(10000);
if (conn.getResponseCode() == 200) {
var b64: String = conn.getInputStream().bufferedReader().use { it.readText() };
try { conn.disconnect(); } catch (e2: Exception) {}
b64 = b64.trim(); if (b64.startsWith("\"")) b64 = b64.substring(1); if (b64.endsWith("\"")) b64 = b64.substring(0, b64.length - 1);
var data: ByteArray = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP);
if (data.size > 1000) {
var tmp: java.io.File = java.io.File(getFilesDir(), "bg_" + i + ".tmp");
var fos = java.io.FileOutputStream(tmp); fos.write(data); fos.close();
var dst: java.io.File = bgFile(i); if (dst.exists()) dst.delete();
tmp.renameTo(dst);
runOnUiThread({ try { applyHomeBg(); } catch (e3: Exception) {} });
}
} else { try { conn.disconnect(); } catch (e2: Exception) {} }
} catch (e: Exception) {}
}
} }).start();
}
private fun setupLauncherUI() {
try {
applyHomeBg();
tickHome();
downloadBgs();
loadHomeRows();
setupExtras();
PrayerManager.downloadAdhan(this);
try { if (android.os.Build.VERSION.SDK_INT >= 23 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) PrayerManager.autoLocate(this) } catch (e: Exception) {}
var bgBtn: View? = findViewById(R.id.btn_home_bg); if (bgBtn != null) bgBtn!!.setOnClickListener({ v -> showBgPicker(); });
var ids: IntArray = intArrayOf(R.id.btn_home_live, R.id.btn_home_movies, R.id.btn_home_series, R.id.btn_home_account, R.id.btn_home_change)
for (id in ids) { var cv: View? = findViewById(id); if (cv != null) cv!!.setOnFocusChangeListener({ vv, has -> try { vv.animate().scaleX((if (has) 1.045f else 1f)).scaleY((if (has) 1.045f else 1f)).setDuration(140).start(); } catch (e: Exception) {} }); }
} catch (e: Exception) {}
}
private fun tickHome() {
try {
var clk: TextView? = findViewById(R.id.txt_home_clock)
if (clk != null) clk!!.setText(java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()));
heroIdx = (heroIdx + 1) % heroImgs.size;
var hv: ImageView? = findViewById(R.id.img_hero)
if (hv != null) hv!!.animate().alpha(0f).setDuration(650).withEndAction({ -> try { if (!(isFinishing || isDestroyed)) { setBgInto(hv!!, heroIdx); hv!!.setAlpha(0f); hv!!.animate().alpha(1f).setDuration(650).start(); } } catch (e: Exception) {} }).start();
} catch (e: Exception) {}
if (!(isFinishing || isDestroyed)) handler.postDelayed({ -> tickHome(); }, 7000);
}
private fun showBgPicker() {
try {
var dm = getResources().getDisplayMetrics()
var box = LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); var pp = (14 * dm.density).toInt(); box.setPadding(pp, pp, pp, 0);
var row = LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(android.view.Gravity.CENTER);
var names = arrayOf<String>("👑 ملكي", "✨ نجوم", "🌿 زمردي", "🍷 عنابي")
for (i in 0..3) {
var col = LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setGravity(android.view.Gravity.CENTER);
var lp = LinearLayout.LayoutParams(0, (52 * dm.density).toInt(), 1f); lp.setMargins(4, 8, 4, 4); col.setLayoutParams(lp);
var iv = ImageView(this); setBgInto(iv, i); iv.setScaleType(ImageView.ScaleType.CENTER_CROP); iv.setLayoutParams(LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (40 * dm.density).toInt()));
var fn: Int = i;
iv.setOnClickListener({ v -> bgPrefs().edit().putInt("bg", fn).apply(); applyHomeBg(); Toast.makeText(this, "✅ خلفية: " + names[fn], Toast.LENGTH_SHORT).show(); });
col.addView(iv);
var tv = TextView(this); tv.setText(names[i]); tv.setTextSize(11f); tv.setTextColor(0xFFE8D89A.toInt()); tv.setGravity(android.view.Gravity.CENTER);
col.addView(tv);
row.addView(col);
}
box.addView(row);
var bCustom = Button(this); bCustom.setText("🖼️ صورة من جهازي"); bCustom.setOnClickListener({ v -> try { var ii = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT); ii.setType("image/*"); startActivityForResult(android.content.Intent.createChooser(ii, "اختر خلفية"), 8801); } catch (e: Exception) {} });
box.addView(bCustom);
var bDef = Button(this); bDef.setText("🎨 الافتراضي (ملكي)"); bDef.setOnClickListener({ v -> bgPrefs().edit().putInt("bg", 0).apply(); applyHomeBg(); Toast.makeText(this, "✅ خلفية: 👑 ملكي", Toast.LENGTH_SHORT).show(); });
box.addView(bDef);
PremiumDialogBuilder152(this).setTitle("🎨 خلفية التطبيق").setView(box).setNegativeButton("إغلاق", null).show();
} catch (e: Exception) {}
}

public override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
super.onRequestPermissionsResult(requestCode, permissions, grantResults);
if (requestCode == 9201 && grantResults.size > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
if (locWanted) { locWanted = false; Toast.makeText(this, "📍 جاري تحديد موقعك...", Toast.LENGTH_SHORT).show(); PrayerManager.smartLocate(this, { ok3, nm3 -> try { if (ok3) { updatePrayerPill(); refreshWeather(); Toast.makeText(this, "✅ موقعك: " + nm3, Toast.LENGTH_LONG).show() } else Toast.makeText(this, "⚠️ تعذر التحديد", Toast.LENGTH_LONG).show() } catch (e4: Exception) {} }) }
}
}

protected override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
super.onActivityResult(requestCode, resultCode, data);
if (requestCode == 7101) {
try {
var okG: Boolean = true
try { okG = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) {}
var f7: java.io.File? = homePendingApk
if (okG && f7 != null && f7.exists()) { homePendingApk = null; homeInstallFromFile(f7) } else Toast.makeText(this, "🔐 لم يُمنح الإذن — فعّل «السماح من هذا المصدر» ثم أعد المحاولة", Toast.LENGTH_LONG).show()
} catch (e: Exception) {}
return
}
if (requestCode == 8801 && resultCode == RESULT_OK && data != null && data.getData() != null) {
try {
var ins = getContentResolver().openInputStream(data.getData()!!);
var out = java.io.File(getFilesDir(), "home_bg_custom.jpg");
var fos = java.io.FileOutputStream(out);
var buf = ByteArray(16384);
var n: Int = ins!!.read(buf);
while (n > 0) { fos.write(buf, 0, n); n = ins!!.read(buf); }
fos.close(); try { ins!!.close(); } catch (e2: Exception) {}
bgPrefs().edit().putInt("bg", -1).apply(); applyHomeBg();
Toast.makeText(this, "✅ تم تعيين خلفيتك الخاصة", Toast.LENGTH_SHORT).show();
} catch (e: Exception) { Toast.makeText(this, "⚠️ تعذر تحميل الصورة", Toast.LENGTH_SHORT).show(); }
}
}

// ═══════ 🕌⛅⚽ التكاملات: صلاة + طقس + مباريات + منتقي الصفوف ═══════
private fun setupExtras() {
try {
var bp: View? = findViewById(R.id.btn_home_prayer); if (bp != null) bp!!.setOnClickListener({ v -> showPrayerDialog() });
var bw: View? = findViewById(R.id.btn_home_weather); if (bw != null) bw!!.setOnClickListener({ v -> showWeatherDialog() });
var bm: View? = findViewById(R.id.btn_home_matches); if (bm != null) bm!!.setOnClickListener({ v -> showMatchesDialog() });
var br: View? = findViewById(R.id.btn_home_rows_pick); if (br != null) br!!.setOnClickListener({ v -> showRowsPicker() });
updatePrayerPill();
refreshWeather();
var pc: View? = findViewById(R.id.btn_home_prayer); if (pc != null) pc!!.postDelayed({ -> tickPrayer(); }, 30000);
} catch (e: Exception) {}
}
private fun tickPrayer() {
try {
PrayerManager.checkAndTrigger(this);
updatePrayerPill();
} catch (e: Exception) {}
if (!(isFinishing || isDestroyed)) handler.postDelayed({ -> tickPrayer(); }, 60000);
}
private fun updatePrayerPill() {
try {
var t: TextView? = findViewById(R.id.txt_prayer_next)
if (t == null) return
var cal = java.util.Calendar.getInstance()
var times = PrayerManager.compute(PrayerManager.getLat(this), PrayerManager.getLon(this), cal)
var now = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
var idxs = intArrayOf(0, 2, 3, 4, 5)
for (i in idxs) { var m: Int = (if (times[i].isNaN()) -1 else Math.round(PrayerManager.raa(times[i]) * 60).toInt() % (24 * 60)); if (m >= now) { t!!.setText(" " + PrayerManager.NAMES[i] + " " + PrayerManager.fmt(times[i])); return; } }
t!!.setText(" " + PrayerManager.NAMES[0] + " " + PrayerManager.fmt(times[0]));
} catch (e: Exception) {}
}
private var locWanted: Boolean = false

private var handlerPrayer: android.os.Handler = android.os.Handler(android.os.Looper.getMainLooper())
private fun parseHM(s: String): Int { try { var p: Array<String> = s.split(":").toTypedArray(); return Integer.parseInt(p[0].trim()) * 60 + Integer.parseInt(p[1].trim()) } catch (e: Exception) { return 0 } }

// ═══ 🕌 شاشة المواقيت الملكية — مطابقة للتصميم المعتمد (ساعة يسار + بطاقة وسط + صف بطاقات + شريط الآية) ═══
private fun showPrayerDialog() {
try {
var dm = getResources().getDisplayMetrics()
var k: Float = Math.min(1.22f, Math.max(0.74f, getResources().getConfiguration().screenWidthDp / 640f))
var portrait: Boolean = (dm.widthPixels < dm.heightPixels)
var root = android.widget.FrameLayout(this)
var bgiv = ImageView(this); bgiv.setImageResource(R.drawable.bg_pack_1); bgiv.setScaleType(ImageView.ScaleType.CENTER_CROP); bgiv.setLayoutParams(android.widget.FrameLayout.LayoutParams(-1, -1)); root.addView(bgiv)
try {
var mf = java.io.File(getFilesDir(), "mosque_bg.jpg")
if (mf.exists()) { try { bgiv.setImageDrawable(android.graphics.drawable.BitmapDrawable(getResources(), android.graphics.BitmapFactory.decodeFile(mf.getAbsolutePath()))) } catch (e9: Exception) {} }
else { Thread(object : Runnable { public override fun run() { try {
var c9 = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/mosque_bg.json").openConnection() as java.net.HttpURLConnection
c9.setRequestMethod("GET"); c9.setConnectTimeout(8000); c9.setReadTimeout(10000)
if (c9.getResponseCode() == 200) { var b9: String = c9.getInputStream().bufferedReader().use { it.readText() }; try { c9.disconnect() } catch (e8: Exception) {}
b9 = b9.trim(); if (b9.startsWith("\"")) b9 = b9.substring(1); if (b9.endsWith("\"")) b9 = b9.substring(0, b9.length - 1)
var raw9 = java.util.zip.GZIPInputStream(java.io.ByteArrayInputStream(android.util.Base64.decode(b9, android.util.Base64.NO_WRAP)))
var out9 = java.io.File(getFilesDir(), "mosque_bg.jpg"); var f9 = java.io.FileOutputStream(out9); var buf9 = ByteArray(16384); var n9: Int = raw9.read(buf9)
while (n9 > 0) { f9.write(buf9, 0, n9); n9 = raw9.read(buf9) }; f9.close(); raw9.close()
runOnUiThread({ try { bgiv.setImageDrawable(android.graphics.drawable.BitmapDrawable(getResources(), android.graphics.BitmapFactory.decodeFile(out9.getAbsolutePath()))) } catch (e8: Exception) {} })
} else { try { c9.disconnect() } catch (e8: Exception) {} }
} catch (e: Exception) {} } }).start() }
} catch (e: Exception) {}
var scrim = View(this); scrim.setBackgroundColor(0x8F050A18.toInt()); scrim.setLayoutParams(android.widget.FrameLayout.LayoutParams(-1, -1)); root.addView(scrim)
var content = LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setGravity(android.view.Gravity.CENTER_HORIZONTAL); var cp = (((10) * k) * dm.density).toInt(); content.setPadding(cp, (((8) * k) * dm.density).toInt(), cp, cp)
var scrl = android.widget.ScrollView(this); scrl.setFillViewport(true); scrl.setLayoutParams(android.widget.FrameLayout.LayoutParams(-1, -1)); scrl.addView(content); root.addView(scrl)
// الرأس
var brand = TextView(this); brand.setText("🕌 Rabie pro"); brand.setTextColor(0xFFF5C542.toInt()); brand.setTextSize((12 * k)); brand.setTypeface(null, android.graphics.Typeface.BOLD); brand.setGravity(android.view.Gravity.CENTER); brand.setBackgroundResource(R.drawable.bg_pill_dark); brand.setPadding((((14) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt(), (((14) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt()); content.addView(brand)
var title = TextView(this); title.setText("مواقيت الصلاة"); title.setTextColor(0xFFF5C542.toInt()); title.setTextSize((24 * k)); title.setTypeface(null, android.graphics.Typeface.BOLD); title.setGravity(android.view.Gravity.CENTER); title.setShadowLayer(4f, 0f, 2f, 0xAA000000.toInt()); var tlp0 = LinearLayout.LayoutParams(-2, -2); tlp0.topMargin = (((4) * k) * dm.density).toInt(); title.setLayoutParams(tlp0); content.addView(title)
var cityName0: String = PrayerManager.getCity(this); if (!PrayerManager.hasArabic(cityName0)) cityName0 = "تلقائي"
var loc = TextView(this); loc.setText("📍 " + cityName0 + " · الجزائر"); loc.setTextColor(0xFFF2F6FC.toInt()); loc.setTextSize((13 * k)); loc.setGravity(android.view.Gravity.CENTER); loc.setBackgroundResource(R.drawable.bg_pill_dark); loc.setPadding((((14) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt(), (((14) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt()); var lp0 = LinearLayout.LayoutParams(-2, -2); lp0.topMargin = (((5) * k) * dm.density).toInt(); loc.setLayoutParams(lp0); content.addView(loc)
// الوسط: ساعة يسار + بطاقة القادمة وسط + مساحة يمين (يظهر المسجد)
var mid = LinearLayout(this); mid.setOrientation((if (portrait) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL)); mid.setGravity(android.view.Gravity.CENTER); var mlp = LinearLayout.LayoutParams(-1, -2); mlp.topMargin = (((8) * k) * dm.density).toInt(); mid.setLayoutParams(mlp); content.addView(mid)
var leftCol = LinearLayout(this); leftCol.setOrientation(LinearLayout.VERTICAL); leftCol.setGravity(android.view.Gravity.CENTER); var lcp: LinearLayout.LayoutParams = (if (portrait) LinearLayout.LayoutParams(-1, -2) else { var x: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, -2); x.weight = 0.34f; x }); leftCol.setLayoutParams(lcp); mid.addView(leftCol)
var clock = TextView(this); clock.setTextColor(0xFFFFFFFF.toInt()); clock.setTextSize((38 * k)); clock.setTypeface(null, android.graphics.Typeface.BOLD); clock.setGravity(android.view.Gravity.CENTER); clock.setShadowLayer(6f, 0f, 3f, 0xCC000000.toInt()); leftCol.addView(clock)
var hij = TextView(this); hij.setTextColor(0xFFE8D89A.toInt()); hij.setTextSize((13 * k)); hij.setGravity(android.view.Gravity.CENTER); leftCol.addView(hij)
var greg = TextView(this); greg.setTextColor(0xFFE6ECF7.toInt()); greg.setTextSize((12 * k)); greg.setGravity(android.view.Gravity.CENTER); greg.setBackgroundResource(R.drawable.bg_pill_dark); greg.setPadding((((10) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt(), (((10) * k) * dm.density).toInt(), (((3) * k) * dm.density).toInt()); var glp = LinearLayout.LayoutParams(-2, -2); glp.topMargin = (((4) * k) * dm.density).toInt(); greg.setLayoutParams(glp); leftCol.addView(greg)
var nextCard = LinearLayout(this); nextCard.setOrientation(LinearLayout.VERTICAL); nextCard.setGravity(android.view.Gravity.CENTER); nextCard.setBackgroundResource(R.drawable.bg_navy_panel); var np2 = (((10) * k) * dm.density).toInt(); nextCard.setPadding(np2, np2, np2, np2); var ncp: LinearLayout.LayoutParams = (if (portrait) LinearLayout.LayoutParams(-1, -2) else { var x2: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, -2); x2.weight = 0.32f; x2 }); ncp.topMargin = ((if (portrait) 8 else 0) * dm.density).toInt(); nextCard.setLayoutParams(ncp); mid.addView(nextCard)
var nxLbl = TextView(this); nxLbl.setText("الصلاة القادمة"); nxLbl.setTextColor(0xFFE8D89A.toInt()); nxLbl.setTextSize((12 * k)); nxLbl.setGravity(android.view.Gravity.CENTER); nextCard.addView(nxLbl)
var nxName = TextView(this); nxName.setTextColor(0xFFF5C542.toInt()); nxName.setTextSize((27 * k)); nxName.setTypeface(null, android.graphics.Typeface.BOLD); nxName.setGravity(android.view.Gravity.CENTER); nextCard.addView(nxName)
var nxTimer = TextView(this); nxTimer.setTextColor(0xFFFFFFFF.toInt()); nxTimer.setTextSize((19 * k)); nxTimer.setTypeface(null, android.graphics.Typeface.BOLD); nxTimer.setGravity(android.view.Gravity.CENTER); nxTimer.setBackgroundResource(R.drawable.bg_pill_dark); nxTimer.setPadding((((16) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt(), (((16) * k) * dm.density).toInt(), (((4) * k) * dm.density).toInt()); var tlp = LinearLayout.LayoutParams(-2, -2); tlp.topMargin = (((5) * k) * dm.density).toInt(); nxTimer.setLayoutParams(tlp); nextCard.addView(nxTimer)
var nxCap = TextView(this); nxCap.setText("يتبقى للأذان"); nxCap.setTextColor(0xFF8E9BB0.toInt()); nxCap.setTextSize((11 * k)); nxCap.setGravity(android.view.Gravity.CENTER); nxCap.setPadding(0, (((3) * k) * dm.density).toInt(), 0, 0); nextCard.addView(nxCap)
if (!portrait) { var spacer = View(this); var spp = LinearLayout.LayoutParams(0, 1); spp.weight = 0.34f; spacer.setLayoutParams(spp); mid.addView(spacer) }
// صف البطاقات الست
var row = LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); var rlp = LinearLayout.LayoutParams(-1, -2); rlp.topMargin = (((10) * k) * dm.density).toInt(); row.setLayoutParams(rlp); content.addView(row)
var nameTvs: Array<TextView?> = arrayOfNulls<TextView>(6)
var timeTvs: Array<TextView?> = arrayOfNulls<TextView>(6)
var cells: Array<LinearLayout?> = arrayOfNulls<LinearLayout>(6)
for (ix in 0..5) {
var cell = LinearLayout(this); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(android.view.Gravity.CENTER); cell.setBackgroundResource(R.drawable.bg_prayer_card); var q = (((3) * k) * dm.density).toInt(); cell.setPadding(q, (((7) * k) * dm.density).toInt(), q, (((7) * k) * dm.density).toInt()); var clp2 = LinearLayout.LayoutParams(0, -2); clp2.weight = 1f; if (ix < 5) clp2.rightMargin = (((4) * k) * dm.density).toInt(); cell.setLayoutParams(clp2)
var tn = TextView(this); tn.setText(PrayerManager.NAMES[ix]); tn.setTextColor(0xFFE8D89A.toInt()); tn.setTextSize((12 * k)); tn.setGravity(android.view.Gravity.CENTER); cell.addView(tn)
var tt = TextView(this); tt.setTextColor(0xFFFFFFFF.toInt()); tt.setTextSize((14 * k)); tt.setTypeface(null, android.graphics.Typeface.BOLD); tt.setGravity(android.view.Gravity.CENTER); cell.addView(tt)
nameTvs[ix] = tn; timeTvs[ix] = tt; cells[ix] = cell
row.addView(cell)
}
// شريط الآية الذهبي بعرض الشاشة
var verse = TextView(this); verse.setText("﴿ إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ﴾"); verse.setTextColor(0xFF0A1626.toInt()); verse.setTextSize((13 * k)); verse.setTypeface(null, android.graphics.Typeface.BOLD); verse.setGravity(android.view.Gravity.CENTER); verse.setBackgroundResource(R.drawable.bg_gold_fill); verse.setPadding((((10) * k) * dm.density).toInt(), (((7) * k) * dm.density).toInt(), (((10) * k) * dm.density).toInt(), (((7) * k) * dm.density).toInt()); var vlp = LinearLayout.LayoutParams(-1, -2); vlp.topMargin = (((10) * k) * dm.density).toInt(); verse.setLayoutParams(vlp); content.addView(verse)
// أزرار صغيرة أسفل الشريط
var btns = LinearLayout(this); btns.setOrientation(LinearLayout.HORIZONTAL); btns.setGravity(android.view.Gravity.CENTER); var blp = LinearLayout.LayoutParams(-2, -2); blp.topMargin = (((8) * k) * dm.density).toInt(); btns.setLayoutParams(blp); content.addView(btns)
var dlg0: AlertDialog? = null
var bloc = Button(this); bloc.setText("📍 موقعي"); bloc.setTextColor(0xFFF2F6FC.toInt()); bloc.setTextSize((12 * k)); bloc.setBackgroundResource(R.drawable.bg_pill_dark); bloc.setPadding((((12) * k) * dm.density).toInt(), 0, (((12) * k) * dm.density).toInt(), 0); bloc.setOnClickListener({ v -> try {
if (android.os.Build.VERSION.SDK_INT >= 23 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) { locWanted = true; androidx.core.app.ActivityCompat.requestPermissions(this, arrayOf<String>(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION), 9201); return@setOnClickListener; }
Toast.makeText(this, "📍 جاري تحديد موقعك...", Toast.LENGTH_SHORT).show()
PrayerManager.smartLocate(this, { ok3, nm3 -> try { if (ok3) { updatePrayerPill(); refreshWeather(); try { dlg0!!.dismiss() } catch (e4: Exception) {} } else Toast.makeText(this, "⚠️ تعذر التحديد", Toast.LENGTH_LONG).show() } catch (e4: Exception) {} })
} catch (e: Exception) {} }); btns.addView(bloc)
var bcity = Button(this); bcity.setText("🏙️ مدينة"); bcity.setTextColor(0xFFF2F6FC.toInt()); bcity.setTextSize((12 * k)); bcity.setBackgroundResource(R.drawable.bg_pill_dark); bcity.setPadding((((12) * k) * dm.density).toInt(), 0, (((12) * k) * dm.density).toInt(), 0); var b1lp = LinearLayout.LayoutParams(-2, -2); b1lp.leftMargin = (((8) * k) * dm.density).toInt(); bcity.setLayoutParams(b1lp); bcity.setOnClickListener({ v -> try {
var names = arrayOfNulls<String>(PrayerManager.CITIES.size)
for (i in 0 until PrayerManager.CITIES.size) names[i] = PrayerManager.CITIES[i][0]
PremiumDialogBuilder152(this).setTitle("🏙️ اختر مدينتك").setItems(names, { d, w -> try { var row2 = PrayerManager.CITIES[w]; PrayerManager.setCity(this, row2[0], row2[1], row2[2]); updatePrayerPill(); refreshWeather(); try { dlg0!!.dismiss() } catch (e4: Exception) {} } catch (e: Exception) {} }).show()
} catch (e: Exception) {} }); btns.addView(bcity)
var bclose = Button(this); bclose.setText("إغلاق"); bclose.setTextColor(0xFF0A1626.toInt()); bclose.setTextSize((12 * k)); bclose.setTypeface(null, android.graphics.Typeface.BOLD); bclose.setBackgroundResource(R.drawable.bg_gold_fill); bclose.setPadding((((14) * k) * dm.density).toInt(), 0, (((14) * k) * dm.density).toInt(), 0); var b2lp = LinearLayout.LayoutParams(-2, -2); b2lp.leftMargin = (((8) * k) * dm.density).toInt(); bclose.setLayoutParams(b2lp); btns.addView(bclose)
var dlg: AlertDialog = PremiumDialogBuilder152(this).setView(root).create(); dlg0 = dlg
dlg.show()
try { dlg.window!!.setLayout(-1, -1); dlg.window!!.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(0x00000000)) } catch (e: Exception) {}
try { if (android.os.Build.VERSION.SDK_INT >= 24) { var ic = android.icu.util.IslamicCalendar(); var df = android.icu.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale("ar")); df.setCalendar(ic); hij.setText("هـ " + df.format(java.util.Date())) } } catch (e: Exception) {}
try { var dg = java.text.SimpleDateFormat("EEEE d MMMM yyyy", java.util.Locale("ar")); greg.setText(dg.format(java.util.Date())) } catch (e: Exception) {}
var tick = object : Runnable {
public override fun run() {
try {
var now = java.util.Calendar.getInstance()
clock.setText(java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(now.getTime()))
var times: Array<Double> = PrayerManager.compute(PrayerManager.getLat(this@HomeActivity), PrayerManager.getLon(this@HomeActivity), now)
var nowMin: Int = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
var nextIdx: Int = -1; var nextMin: Int = 0
var order2: IntArray = intArrayOf(0, 2, 3, 4, 5)
for (ix in order2) { var tMin: Int = parseHM(PrayerManager.fmt(times[ix])); if (tMin > nowMin && nextIdx < 0) { nextIdx = ix; nextMin = tMin } }
var diffSec: Long = 0
if (nextIdx < 0) { var tmF = java.util.Calendar.getInstance(); tmF.add(java.util.Calendar.DATE, 1); var tF: Array<Double> = PrayerManager.compute(PrayerManager.getLat(this@HomeActivity), PrayerManager.getLon(this@HomeActivity), tmF); nextIdx = 0; nextMin = parseHM(PrayerManager.fmt(tF[0])); diffSec = ((24*60 - nowMin + nextMin) * 60L) - now.get(java.util.Calendar.SECOND) } else { diffSec = ((nextMin - nowMin) * 60L) - now.get(java.util.Calendar.SECOND) }
nxName.setText(PrayerManager.NAMES[nextIdx])
var hh: Long = diffSec / 3600; var mm: Long = (diffSec % 3600) / 60; var ss: Long = diffSec % 60
nxTimer.setText(String.format(java.util.Locale.US, "%02d:%02d:%02d", hh, mm, ss))
for (ix2 in 0..5) {
var cellX: LinearLayout? = cells[ix2]; var tnX: TextView? = nameTvs[ix2]; var ttX: TextView? = timeTvs[ix2]
if (cellX == null || tnX == null || ttX == null) continue
var on: Boolean = (ix2 == nextIdx)
cellX.setActivated(on)
tnX.setTextColor((if (on) 0xFF0A1226 else 0xFFE8D89A).toInt())
ttX.setTextColor((if (on) 0xFF0A1226 else 0xFFFFFFFF).toInt())
if (ttX != null) ttX.setText(PrayerManager.fmt(times[ix2]))
}
} catch (e: Exception) {}
handlerPrayer.postDelayed(this, 1000)
}
}
handlerPrayer.post(tick)
dlg.setOnDismissListener({ handlerPrayer.removeCallbacksAndMessages(null) })
bclose.setOnClickListener({ v -> try { dlg.dismiss() } catch (e: Exception) {} })
} catch (e: Exception) {}
}
private fun refreshWeather() {

try {
PrayerManager.fetchWeather(this, Runnable { try { var t: TextView? = findViewById(R.id.txt_weather); if (t != null && !PrayerManager.wTemp.isEmpty()) t!!.setText(" " + PrayerManager.wTemp + "°"); } catch (e: Exception) {} })
} catch (e: Exception) {}
}
private fun showWeatherDialog() {
try {
var t: String = (if (PrayerManager.wTemp.isEmpty()) "جاري الجلب..." else PrayerManager.wTemp + "°C — " + PrayerManager.wDesc)
PremiumDialogBuilder152(this).setTitle("⛅ الطقس — " + PrayerManager.getCity(this)).setMessage(t + "\n\nحسب موقعك الحالي").setPositiveButton("🔄 تحديث", { d, w -> refreshWeather(); Toast.makeText(this, "🔄 جاري التحديث...", Toast.LENGTH_SHORT).show() }).setNegativeButton("إغلاق", null).show();
} catch (e: Exception) {}
}
// ═══ 📥 فحص التحديث عند كل فتح للرئيسية (دون المرور بشاشة الدخول) ═══
private var updateCheckedThisOpen: Boolean = false
private var homePendingApk: java.io.File? = null

private fun checkAppUpdate() {
try {
if (updateCheckedThisOpen) return
updateCheckedThisOpen = true
var vc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
Thread(object : Runnable { public override fun run() {
try {
var conn: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/meta.json").openConnection() as java.net.HttpURLConnection)
conn.setRequestMethod("GET"); conn.setConnectTimeout(6000); conn.setReadTimeout(6000)
var code: Int = conn.getResponseCode()
var body: String = ""
if (code == 200) { body = conn.getInputStream().bufferedReader().use { it.readText() }; }
try { conn.disconnect(); } catch (e2: Exception) {}
if (code == 200 && body.length > 2 && !body.equals("null")) {
var o: org.json.JSONObject = org.json.JSONObject(body)
var latest: Int = Integer.parseInt(o.optString("versionCode", "0").trim())
var size: Long = 0; try { size = o.optString("size", "0").trim().toLong(); } catch (e: Exception) {}
var parts: Int = 0; try { parts = Integer.parseInt(o.optString("parts", "0").trim()); } catch (e: Exception) {}
var msg: String = o.optString("msg", "")
if (latest > vc) runOnUiThread({ try { showHomeUpdateDialog(latest, size, parts, msg) } catch (e: Exception) {} })
}
} catch (e: Exception) {}
} }).start();
} catch (e: Exception) {}
}

private fun showHomeUpdateDialog(latest: Int, size: Long, parts: Int, msg: String) {
try {
var inApp: Boolean = (parts >= 1 && parts <= 200)
var body: String = "إصدار جديد (" + latest + ") متاح الآن" + ((if (size > 0) " — الحجم: " + Math.max(1, size / (1024 * 1024)) + "MB" else "")) + ".\n" + ((if (!msg.isEmpty()) msg + "\n" else "")) + (if (inApp) "سيتم التحميل والتثبيت بعد موافقتك. إذا سُئلت عن السماح اختر «السماح»." else "سيتم فتح رابط التحميل.")
PremiumDialogBuilder152(this)
.setTitle("📥 تحديث جديد متوفر")
.setMessage(body)
.setPositiveButton("📥 تحديث الآن", { d, w -> if (inApp) homeDownloadInstall(parts); else Toast.makeText(this, "ℹ️ لا يوجد رابط خارجي — التحديث داخلي", Toast.LENGTH_LONG).show() })
.setNegativeButton("لاحقاً", { d, w -> })
.setCancelable(false)
.show()
} catch (e: Exception) {}
}

private fun homeDownloadInstall(parts0: Int) {
try {
var box = LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); var p: Int = (18 * getResources().getDisplayMetrics().density).toInt(); box.setPadding(p, p, p, p)
var pb = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(100); pb.setProgress(0)
var st = TextView(this); st.setText("جاري تجهيز التحميل..."); st.setTextColor(0xFFF2F6FC.toInt()); st.setTextSize(14f); st.setPadding(0, p / 2, 0, 0)
box.addView(pb); box.addView(st)
var dlg: AlertDialog = PremiumDialogBuilder152(this).setTitle("📥 جاري تحميل التحديث").setView(box).setCancelable(false).create()
dlg.show()
var gzOut: java.io.FileOutputStream = java.io.FileOutputStream(java.io.File(getCacheDir(), "rabie_update.gz"))
Thread(object : Runnable { public override fun run() {
try {
var parts: Int = parts0
if (parts < 1 || parts > 200) { runOnUiThread({ try { dlg.dismiss() } catch (e: Exception) {}; Toast.makeText(this@HomeActivity, "⚠️ بيانات التحديث غير صالحة", Toast.LENGTH_LONG).show() }); return }
var attempt: Int = 0; var i: Int = 0
while (i < parts) {
try {
var c2: java.net.HttpURLConnection = (java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/part_" + i + ".json").openConnection() as java.net.HttpURLConnection)
c2.setRequestMethod("GET"); c2.setConnectTimeout(10000); c2.setReadTimeout(15000)
var b64: String = ""
if (c2.getResponseCode() == 200) b64 = c2.getInputStream().bufferedReader().use { it.readText() }
try { c2.disconnect(); } catch (e2: Exception) {}
b64 = b64.trim(); if (b64.startsWith("\"")) b64 = b64.substring(1); if (b64.endsWith("\"")) b64 = b64.substring(0, b64.length - 1)
if (b64.isEmpty() || b64.equals("null")) throw IllegalStateException("part empty")
var chunk: ByteArray = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP)
gzOut.write(chunk, 0, chunk.size)
var pct: Int = Math.min(99, ((i + 1) * 100L / parts).toInt())
runOnUiThread({ try { pb.setProgress(pct); st.setText("التحميل: الجزء " + (i + 1) + " من " + parts + " (" + pct + "%)") } catch (e: Exception) {} })
i++; attempt = 0
} catch (e: Exception) {
attempt++
if (attempt > 2) { runOnUiThread({ try { dlg.dismiss() } catch (e: Exception) {}; Toast.makeText(this@HomeActivity, "⚠️ فشل جزء من التحميل — حاول مجدداً", Toast.LENGTH_LONG).show() }); return }
Thread.sleep(1200)
}
}
runOnUiThread({ try { st.setText("✅ اكتمل — جاري التثبيت...") } catch (e: Exception) {}; try { dlg.dismiss() } catch (e: Exception) {} })
try { gzOut.close() } catch (e2: Exception) {}; homeInstallApkFile(java.io.File(getCacheDir(), "rabie_update.gz"))
} catch (e: Exception) { runOnUiThread({ try { dlg.dismiss() } catch (e: Exception) {}; Toast.makeText(this@HomeActivity, "⚠️ فشل التحميل — تحقق من الإنترنت", Toast.LENGTH_LONG).show() }) }
} }).start();
} catch (e: Exception) {}
}

private fun homeInstallApkFile(gzFile: java.io.File) {
try {
var out = java.io.File(getCacheDir(), "rabie_update.apk")
if (out.exists()) out.delete();
var gz = java.util.zip.GZIPInputStream(java.io.FileInputStream(gzFile))
var fos = java.io.FileOutputStream(out)
var buf: ByteArray = ByteArray(65536); var n: Int = 0
while (true) { n = gz.read(buf); if (n <= 0) break; fos.write(buf, 0, n) }
fos.close(); gz.close(); try { gzFile.delete() } catch (e2: Exception) {}
if (out.length() < 1000000) { runOnUiThread({ Toast.makeText(this, "⚠️ ملف التحديث غير مكتمل — حاول مجدداً", Toast.LENGTH_LONG).show() }); return }
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (apkVc != -1 && apkVc <= curVc) { runOnUiThread({ Toast.makeText(this, "✅ أنت مثبّت على أحدث إصدار (" + curVc + ")", Toast.LENGTH_LONG).show() }); return }
if (apkVc != -1 && apkVc > curVc) runOnUiThread({ Toast.makeText(this, "⬆️ جاري تثبيت الإصدار " + apkVc, Toast.LENGTH_SHORT).show() })
} catch (e: Exception) {}
homeInstallFromFile(out)
} catch (e: Exception) { runOnUiThread({ Toast.makeText(this, "⚠️ فشل تجهيز التثبيت: " + e.message, Toast.LENGTH_LONG).show() }) }
}

private fun homeInstallApk(acc: java.io.ByteArrayOutputStream) {
try {
var out = java.io.File(getCacheDir(), "rabie_update.apk")
if (out.exists()) out.delete();
var gz = java.util.zip.GZIPInputStream(java.io.ByteArrayInputStream(acc.toByteArray()))
var fos = java.io.FileOutputStream(out)
var buf: ByteArray = ByteArray(65536); var n: Int = 0
while (true) { n = gz.read(buf); if (n <= 0) break; fos.write(buf, 0, n) }
fos.close(); gz.close()
if (out.length() < 1000000) { runOnUiThread({ Toast.makeText(this, "⚠️ ملف التحديث غير مكتمل — حاول مجدداً", Toast.LENGTH_LONG).show() }); return }
var curVc: Int = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode
try {
var api = getPackageManager().getPackageArchiveInfo(out.getAbsolutePath(), 0)
var apkVc: Int = (if ((api == null || api.versionCode <= 0)) -1 else api.versionCode)
if (apkVc != -1 && apkVc <= curVc) { runOnUiThread({ Toast.makeText(this, "✅ أنت مثبّت على أحدث إصدار (" + curVc + ")", Toast.LENGTH_LONG).show() }); return }
if (apkVc != -1 && apkVc > curVc) runOnUiThread({ Toast.makeText(this, "⬆️ جاري تثبيت الإصدار " + apkVc, Toast.LENGTH_SHORT).show() })
} catch (e: Exception) {}
homeInstallFromFile(out)
} catch (e: Exception) { runOnUiThread({ Toast.makeText(this, "⚠️ فشل تجهيز التثبيت: " + e.message, Toast.LENGTH_LONG).show() }) }
}

private fun homeInstallFromFile(out: java.io.File) {
try {
if (android.os.Build.VERSION.SDK_INT >= 26) {
var granted: Boolean = false
try { granted = getPackageManager().canRequestPackageInstalls(); } catch (e: Exception) {}
if (!granted) { homePendingApk = out
var sp: android.content.Intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + getPackageName()))
sp.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
try { startActivityForResult(sp, 7101); } catch (e: Exception) { Toast.makeText(this, "🔐 فعّل «السماح من هذا المصدر» ثم أعد التحديث", Toast.LENGTH_LONG).show() }
return
}
}
var uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", out)
var i2: android.content.Intent = android.content.Intent(android.content.Intent.ACTION_INSTALL_PACKAGE)
i2.setDataAndType(uri, "application/vnd.android.package-archive")
i2.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
startActivity(i2)
} catch (e: Exception) { Toast.makeText(this, "⚠️ فشل التثبيت: " + e.message, Toast.LENGTH_LONG).show() }
}

private fun leagueAr(lg: String): String {
try {
var l: String = lg.toLowerCase()
var pairs: Array<Array<String>> = arrayOf(
arrayOf("english premier league","الدوري الإنجليزي الممتاز"), arrayOf("spanish la liga","الدوري الإسباني"), arrayOf("italian serie a","الدوري الإيطالي"),
arrayOf("german bundesliga","الدوري الألماني"), arrayOf("french ligue 1","الدوري الفرنسي"), arrayOf("uefa champions league","دوري أبطال أوروبا"),
arrayOf("uefa europa league","الدوري الأوروبي"), arrayOf("conference league","كأس المؤتمر الأوروبي"), arrayOf("saudi","الدوري السعودي للمحترفين"),
arrayOf("egyptian","الدوري المصري"), arrayOf("algerian","الرابطة الجزائرية للمحترفين"), arrayOf("botola","البطولة المغربية"), arrayOf("moroccan","البطولة المغربية"),
arrayOf("qatari","دوري نجوم قطر"), arrayOf("uae","دوري الخليج العربي"), arrayOf("tunisian","الدوري التونسي"), arrayOf("turkish","الدوري التركي"),
arrayOf("dutch eredivisie","الدوري الهولندي"), arrayOf("portuguese","الدوري البرتغالي"), arrayOf("spanish copa del rey","كأس ملك إسبانيا"),
arrayOf("english fa cup","كأس إنجلترا"), arrayOf("english league cup","كأس الرابطة الإنجليزية"), arrayOf("argentinian","الدوري الأرجنتيني"),
arrayOf("brazilian","الدوري البرازيلي"), arrayOf("scottish","الدوري الأسكتلندي"))
for (pp in pairs) if (l.contains(pp[0])) return pp[1]
if (l.contains("premier league")) return "الدوري الإنجليزي الممتاز"
if (l.contains("la liga")) return "الدوري الإسباني"
if (l.contains("serie a")) return "الدوري الإيطالي"
if (l.contains("bundesliga")) return "الدوري الألماني"
if (l.contains("ligue 1")) return "الدوري الفرنسي"
if (l.contains("champions league")) return "دوري أبطال أوروبا"
return lg
} catch (e: Exception) { return lg }
}
private fun statusAr(st: String): String {
try {
var x: String = st.toUpperCase()
if (x.equals("NS") || x.equals("NOT STARTED")) return "لم تبدأ"
if (x.equals("FT") || x.equals("MATCH FINISHED")) return "انتهت"
if (x.equals("1H")) return "الشوط الأول"
if (x.equals("HT")) return "بين الشوطين"
if (x.equals("2H")) return "الشوط الثاني"
if (x.equals("POST")) return "مؤجلة"
if (x.equals("CANC") || x.equals("CANCELLED")) return "ملغاة"
if (x.equals("AET")) return "بعد التمديد"
if (x.equals("PEN")) return "ركلات الترجيح"
return st
} catch (e: Exception) { return st }
}
private fun statusAr365(grp: Int, txt: String): String {
try {
if (grp == 3) { var x: String = txt.toLowerCase(); if (x.contains("1st")) return "🔴 الشوط الأول"; if (x.contains("2nd")) return "🔴 الشوط الثاني"; if (x.contains("half")) return "🔴 بين الشوطين"; return "🔴 مباشر الآن" }
if (grp == 2) return "لم تبدأ"
if (grp == 4) { var y: String = txt.toLowerCase(); if (y.contains("postpon")) return "مؤجلة"; if (y.contains("penalt")) return "بعد الترجيح"; if (y.contains("cancel")) return "ملغاة"; return "انتهت" }
return txt
} catch (e: Exception) { return txt }
}
private fun showMatchesDialog() {
try {
var dm = getResources().getDisplayMetrics()
var box = LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); var pp = (14 * dm.density).toInt(); box.setPadding(pp, (pp / 2), pp, 0)
var tv = TextView(this); tv.setText("⚽ جاري جلب مباريات اليوم..."); tv.setTextColor(0xFFE8D89A.toInt()); tv.setTextSize(14f); box.addView(tv)
var scr = android.widget.ScrollView(this); scr.addView(box)
val matchesDialog = PremiumDialogBuilder152(this).setTitle("⚽ مباريات اليوم — بتوقيت الجزائر").setView(scr).setPositiveButton("إغلاق", null).setNeutralButton("إعادة المحاولة", { _, _ -> showMatchesDialog() }).create()
matchesDialog.show()
PrayerManager.fetchMatches({ res -> runOnUiThread({ try {
if (isFinishing || isDestroyed || !matchesDialog.isShowing) return@runOnUiThread
box.removeAllViews()
val matchNow153 = System.currentTimeMillis()
if (res == null || res.equals("ERR") || res.isBlank()) { var e0: TextView = TextView(this); e0.setText("⚠️ تعذر جلب المباريات — تحقق من الإنترنت"); e0.setTextColor(0xFFEEEEEE.toInt()); e0.setTextSize(14f); box.addView(e0); return@runOnUiThread }
var o = org.json.JSONObject(res)
var groups: java.util.LinkedHashMap<String, java.util.ArrayList<String>> = java.util.LinkedHashMap<String, java.util.ArrayList<String>>()
var games: org.json.JSONArray? = o.optJSONArray("games")
if (games != null) {
var comps: java.util.HashMap<Int, String> = java.util.HashMap<Int, String>()
var carr: org.json.JSONArray? = o.optJSONArray("competitions")
if (carr != null) { for (ci in 0 until carr!!.length()) { var cc = carr!!.getJSONObject(ci); try { comps.put(Integer.valueOf(cc.getInt("id")), cc.optString("name", "")) } catch (e3: Exception) {} } }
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
if (o.optBoolean("partial153", false)) { box.addView(TextView(this).apply { text = "تعذّر جلب بعض البيانات — قد يكون الجدول غير مكتمل"; setTextColor(0xFFF5D480.toInt()); textSize = 12f }) }
if (groups.isEmpty()) { var e2t: TextView = TextView(this); e2t.setText(if (o.optBoolean("partial153", false)) "تعذّر جلب الجدول كاملًا — أعد المحاولة" else "لا توجد مباريات اليوم ضمن البطولات الخمس المختارة"); e2t.setTextColor(0xFFEEEEEE.toInt()); box.addView(e2t); return@runOnUiThread }
var order: Array<String> = MatchPolicy153.LEAGUES
var keys: java.util.ArrayList<String> = java.util.ArrayList<String>(groups.keys)
java.util.Collections.sort(keys, { a1, b1 -> var ia: Int = order.indexOf(a1); var ib: Int = order.indexOf(b1); var va: Int = (if (ia < 0) 900 else ia); var vb: Int = (if (ib < 0) 900 else ib); var c3: Int = Integer.valueOf(va).compareTo(Integer.valueOf(vb)); (if (c3 != 0) c3 else a1.compareTo(b1)) })
var shown: Int = 0
for (lg in keys) {
var lst: java.util.ArrayList<String>? = groups.get(lg)
if (lst == null) continue
java.util.Collections.sort(lst)
var hdr: TextView = TextView(this); hdr.setText("🏆 " + lg + "  (" + lst.size + ")"); hdr.setTextColor(0xFFF5C542.toInt()); hdr.setTextSize(15f); hdr.setTypeface(null, android.graphics.Typeface.BOLD); hdr.setPadding(0, (10 * dm.density).toInt(), 0, (4 * dm.density).toInt())
box.addView(hdr)
for (ln0 in lst) {
var pr: Array<String> = ln0.split("|").toTypedArray()
var nm: String = (if (pr.size > 1) pr[1] else ""); var tm: String = (if (pr.size > 2) pr[2] else ""); var stat: String = (if (pr.size > 3) pr[3] else "")
var ln: TextView = TextView(this); var sb2: StringBuilder = StringBuilder("  • ").append(nm); if (!tm.isEmpty()) sb2.append("  ⏰ ").append(tm); if (!stat.isEmpty()) sb2.append("  — ").append(stat)
ln.setText(sb2.toString()); if (stat.startsWith("🔴")) ln.setTextColor(0xFFFFD97A.toInt()) else ln.setTextColor(0xFFF2F6FC.toInt())
ln.setTextSize(13f); ln.setPadding(0, 2, 0, 2)
box.addView(PremiumMatchRow152.create(this, nm, tm, stat))
shown++
if (shown >= 100) break
}
if (shown >= 100) { var more: TextView = TextView(this); more.setText("… والمزيد"); more.setTextColor(0xFF8E9BB0.toInt()); box.addView(more); break }
}
} catch (e: Exception) {
box.removeAllViews()
box.addView(TextView(this).apply { text = "تعذّر قراءة بيانات المباريات — أعد المحاولة"; setTextColor(0xFFF8F4E9.toInt()); textSize = 14f })
} }) })
} catch (e: Exception) {}
}

private fun showRowsPicker() {
try {
var f = java.io.File(getFilesDir(), "home_summary.json")
if (!f.exists()) { Toast.makeText(this, "⚠️ لا توجد بيانات بعد — افتح أي قسم ثم ارجع", Toast.LENGTH_LONG).show(); return; }
var root = org.json.JSONObject(f.readText())
var box = LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); var pp = (8 * getResources().getDisplayMetrics().density).toInt(); box.setPadding(pp, pp, pp, 0)
var prefs2 = getSharedPreferences("home_ui", MODE_PRIVATE)
var pickedNow = java.util.HashSet<String>(prefs2.getStringSet("picks", java.util.HashSet<String>()) ?: java.util.HashSet<String>())
var boxes = java.util.ArrayList<android.widget.CheckBox>()
var hint = TextView(this); hint.setText("علّم الأقسام التي تريد ظهورها في الرئيسية — كل قسم يعرض محتواه في صف خاص"); hint.setTextColor(0xFF8E9BB0.toInt()); hint.setTextSize(12f); box.addView(hint)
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
var sec = TextView(this); sec.setText(rd[1]); sec.setTextColor(0xFFF5C542.toInt()); sec.setTextSize(15f); sec.setTypeface(null, android.graphics.Typeface.BOLD); sec.setPadding(0, pp, 0, 2); box.addView(sec)
for (c in cats) {
var nm: String = c
var cb = android.widget.CheckBox(this); var key: String = rd[0] + "|" + nm
cb.setText(nm + "  (" + (counts.get(nm) ?: 0) + ")"); cb.setTextColor(0xFFF2F6FC.toInt()); cb.setTextSize(13f); cb.setTag(key)
cb.setChecked(pickedNow.contains(key))
boxes.add(cb)
box.addView(cb)
}
}
if (boxes.isEmpty()) { Toast.makeText(this, "⚠️ لا توجد أقسام بعد", Toast.LENGTH_SHORT).show(); return }
var scr2 = android.widget.ScrollView(this); scr2.addView(box)
PremiumDialogBuilder152(this).setTitle("🎬 أقسام الرئيسية")
.setView(scr2)
.setPositiveButton("💾 حفظ", { d2, w2 -> try {
var sel2 = java.util.HashSet<String>()
for (cb in boxes) if (cb.isChecked()) { var t = cb.getTag(); if (t != null) sel2.add(t.toString()) }
if (sel2.isEmpty()) prefs2.edit().remove("picks").apply(); else prefs2.edit().putStringSet("picks", sel2).apply()
loadHomeRows()
Toast.makeText(this, "✅ تم الحفظ — الرئيسية تعرض أقسامك", Toast.LENGTH_SHORT).show()
} catch (e: Exception) {} })
.setNeutralButton("🗑️ تلقائي", { d2, w2 -> try { prefs2.edit().remove("picks").apply(); loadHomeRows(); Toast.makeText(this, "✅ رجع الترتيب التلقائي", Toast.LENGTH_SHORT).show() } catch (e: Exception) {} })
.setNegativeButton("إلغاء", null).show()
} catch (e: Exception) {}
}

private fun tagOf(cb: android.widget.CheckBox): String { try { var t = cb.getTag(); if (t != null) return t.toString() } catch (e: Exception) {}; return cb.getText().toString() }

// ═══════ 🎬 صفوف المحتوى (نمط نتفليكس) ═══════
private fun loadHomeRows() {
try {
var f: java.io.File = java.io.File(getFilesDir(), "home_summary.json")
if (!f.exists()) return;
var txt: String = f.readText()
var root: org.json.JSONObject = org.json.JSONObject(txt)
var box: LinearLayout? = findViewById(R.id.home_rows_box) ?: return
box!!.removeAllViews()
var dm = getResources().getDisplayMetrics()
var cardW: Int = (150 * dm.density).toInt()
var imgH: Int = (84 * dm.density).toInt()
var pr3 = getSharedPreferences("home_ui", MODE_PRIVATE)
var picks2: MutableSet<String> = java.util.HashSet<String>(pr3.getStringSet("picks", null) ?: java.util.HashSet<String>())
var picksStr: String = pr3.getString("picks_str", "") ?: ""
if (picks2.isEmpty() && !picksStr.isEmpty()) { for (tk in picksStr.split(",")) { var tks: String = tk.trim(); if (!tks.isEmpty()) picks2.add(tks) } }
var rowsDef: Array<Array<String>> = arrayOf(arrayOf("live", "📺 قنوات مباشرة"), arrayOf("movie", "🎬 أفلام"), arrayOf("series", "🎞️ مسلسلات"))
var anyRow: Boolean = false
if (!picks2.isEmpty()) {
for (rd in rowsDef) {
var cat: String = rd[0]
var arr: org.json.JSONArray = (root.optJSONArray(cat) ?: org.json.JSONArray())
if (arr.length() == 0) continue;
var pickedCats: java.util.ArrayList<String> = java.util.ArrayList<String>()
for (pk in picks2) if (pk.startsWith(cat + "|")) pickedCats.add(pk.substring(cat.length + 1))
for (pc in pickedCats) {
var items: org.json.JSONArray = org.json.JSONArray()
for (i in 0 until arr.length()) {
var o2 = arr.getJSONObject(i)
if (o2.optString("g", "عام").equals(pc)) { items.put(o2); if (items.length() >= 15) break }
}
if (items.length() == 0) continue
buildRow(box!!, "📌 " + pc, items, cat, cardW, imgH, dm)
anyRow = true
}
}
} else {
for (rd in rowsDef) {
var arr: org.json.JSONArray? = root.optJSONArray(rd[0]); if (arr == null || arr.length() == 0) continue;
buildRow(box!!, rd[1], arr, rd[0], cardW, imgH, dm)
anyRow = true
}
}
if (!anyRow) {
for (rd in rowsDef) {
var arrD: org.json.JSONArray = (root.optJSONArray(rd[0]) ?: org.json.JSONArray())
if (arrD.length() == 0) continue
buildRow(box!!, rd[1], arrD, rd[0], cardW, imgH, dm)
anyRow = true
}
}
var sc: View? = findViewById(R.id.home_rows_scroll)
if (sc != null && anyRow) sc!!.setVisibility(View.VISIBLE);
} catch (e: Exception) {}
}
private fun buildRow(box: LinearLayout, title: String, items: org.json.JSONArray, mode: String, cardW: Int, imgH: Int, dm: android.util.DisplayMetrics) {
try {
var ttl: TextView = TextView(this); ttl.setText(title); ttl.setTextColor(0xFFF5C542.toInt()); ttl.setTextSize(16f); ttl.setPadding(0, (18*dm.density).toInt(), 0, (8*dm.density).toInt()); ttl.setTypeface(null, android.graphics.Typeface.BOLD)
box.addView(ttl)
var scr: android.widget.HorizontalScrollView = android.widget.HorizontalScrollView(this); scr.setHorizontalScrollBarEnabled(false);
var row: LinearLayout = LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
for (i in 0 until items.length()) {
var o: org.json.JSONObject = items.getJSONObject(i)
var card: LinearLayout = LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setGravity(android.view.Gravity.CENTER);
var clp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(cardW, LinearLayout.LayoutParams.WRAP_CONTENT); clp.setMargins(6,0,6,0); card.setLayoutParams(clp)
card.setBackgroundResource(R.drawable.bg_home_card); card.setPadding(4,4,4,6); card.setFocusable(true); card.setClickable(true)
var iv: ImageView = ImageView(this); iv.setLayoutParams(LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, imgH)); iv.setScaleType(ImageView.ScaleType.CENTER_CROP)
var name: String = o.optString("n",""); var logo: String = o.optString("l","")
if (!logo.isEmpty()) Glide.with(this).load(logo).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).override(300,180).centerCrop().into(iv) else iv.setImageResource(R.drawable.app_logo)
card.addView(iv)
var tv: TextView = TextView(this); tv.setText(name); tv.setTextColor(0xFFE8D89A.toInt()); tv.setTextSize(12f); tv.setMaxLines(1); tv.setGravity(android.view.Gravity.CENTER); tv.setPadding(2,6,2,2)
card.addView(tv)
var fmode: String = mode; var fname: String = name
card.setOnClickListener({ v -> try { var it2 = android.content.Intent(this, MainActivity::class.java); it2.putExtra("home_mode", fmode); it2.putExtra("auto_search", fname); it2.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP); startActivity(it2); } catch (e: Exception) {} })
card.setOnFocusChangeListener({ vv, has -> try { vv.animate().scaleX((if (has) 1.05f else 1f)).scaleY((if (has) 1.05f else 1f)).setDuration(140).start(); } catch (e: Exception) {} })
row.addView(card)
}
scr.addView(row)
box.addView(scr)
} catch (e: Exception) {}
}
private fun showAccountDialog() {
try {
var fb: SharedPreferences = getSharedPreferences(      "fb_session"      , MODE_PRIVATE)
var u: String? = fb.getString(      "username"      ,       ""      ) ?:     ""  
if (u!!.isEmpty()) { Toast.makeText(this,       "سجّل الدخول أولاً"      , Toast.LENGTH_SHORT).show(); return; }
var loading: AlertDialog = PremiumDialogBuilder152(this).setTitle(      "👤 حسابي"      ).setMessage(      "جاري جلب بيانات الحساب..."      ).setCancelable(true).create()
loading.show();
try {
FirebaseDatabase.getInstance().getReference(      "users"      ).child(u).get()
.addOnSuccessListener({ snap ->
try {
loading.dismiss();
var expiry: String = sval(snap.child(      "expiry"      ))
var sid: String = sval(snap.child(      "server_id"      ))
var b: String = sval(snap.child(      "blocked"      )).toLowerCase(java.util.Locale.US)
var m: StringBuilder = StringBuilder()
m.append(      "👤 المستخدم: "      ).append(u).append(      "\n"      );
m.append(      "⏰ انتهاء الاشتراك: "      ).append((if (expiry.isEmpty())     "غير محدد ♾️"     else expiry)).append(      "\n"      );
var active: Boolean = expiryOk(expiry) && !b.equals(      "true"      ) && !b.equals(      "1"      )
m.append((if (b.equals(      "true"      ) || b.equals(      "1"      ))     "⛔ الحالة: محظور"     else ((if (active)     "✅ الحالة: نشط"     else     "⏰ الحالة: منتهي"    )))).append(      "\n"      );
if (!sid.isEmpty()) m.append(      "🖥️ السيرفر: "      ).append(sid);
var bld: AlertDialog.Builder = PremiumDialogBuilder152(this).setTitle(      "👤 حسابي — Rabie Pro"      ).setMessage(m.toString()).setPositiveButton(      "👍 حسناً"      , null)
if (!sid.isEmpty()) {
try {
FirebaseDatabase.getInstance().getReference(      "servers"      ).child(sid).child(      "name"      ).get()
.addOnSuccessListener({ n ->
try {
var name: String = sval(n)
if (!name.isEmpty()) bld.setMessage(m.toString().replace(      "🖥️ السيرفر: "       + sid,       "🖥️ السيرفر: "       + name));
} catch (e: Exception) {}
bld.show();
}).addOnFailureListener({ e ->  bld.show() });
} catch (e: Exception) { bld.show(); }
} else bld.show();
} catch (e: Exception) { try { loading.dismiss(); } catch (e: Exception) {} }
})
.addOnFailureListener({ e ->
try {
loading.dismiss();
PremiumDialogBuilder152(this)
.setTitle(      "👤 حسابي — Rabie Pro"      )
.setMessage(      "👤 المستخدم: "       + u +       "\n⚠️ تعذر جلب التفاصيل — تحقق من الإنترنت"      )
.setPositiveButton(      "👍 حسناً"      , null)
.show();
} catch (e: Exception) {}
});
} catch (e: Exception) { try { loading.dismiss(); } catch (e: Exception) {} }
} catch (e: Exception) {}
}

private fun sval(c: DataSnapshot): String { try { var v: Any? = c.getValue(); return(if (v == null)     ""     else java.util.Objects.toString(v).trim()); } catch (e: Exception) { return       ""      ; } }

private fun expiryOk(expiry: String): Boolean {
try {
if (expiry == null || expiry.trim().isEmpty()) return true;
var s: String = expiry.trim().replace(      "."      ,       "-"      ).replace(      "/"      ,       "-"      ).replace(      " "      ,       ""      )
var p: Array<String> = s.split("-").toTypedArray()
if (p.size != 3) return true;
var a: Int = Integer.parseInt(p[0]); var b: Int = Integer.parseInt(p[1]); var c: Int = Integer.parseInt(p[2])
var year: Int = 0
var month: Int = 0
var day: Int = 0
if (p[0].length == 4 || a > 31) { year = a; month = b; day = c; }
else { day = a; month = b; year = c; }
if (month < 1 || month > 12 || day < 1 || day > 31 || year < 2000 || year > 2100) return true;
var exp = java.util.Calendar.getInstance()
exp.clear();
exp.set(year, month - 1, day, 23, 59, 59);
return System.currentTimeMillis() <= exp.getTimeInMillis();
} catch (e: Exception) { return true; }
}

// شاشة ترحيب مرة واحدة فقط في الجلسة
private fun showWelcomeOnce() {
var sp: View = findViewById(R.id.home_splash)
if (sp == null) return;
if (WELCOME_SHOWN) {
sp.setVisibility(View.GONE);
sp.setAlpha(0f);
return;
}
sp.setAlpha(1f);
sp.setVisibility(View.VISIBLE);
handler.postDelayed({ ->
WELCOME_SHOWN = true;
sp.animate().alpha(0f).setDuration(650).withStartAction({ ->
try { findViewById<View>(R.id.btn_home_live).requestFocus(); } catch (e: Exception) {}
}).withEndAction({ ->  sp.setVisibility(View.GONE) }).start();
}, 1600);
}

private fun setupCard(id: Int) {
var v: View? = findViewById(id!!)
if (v == null) return;
v.setOnFocusChangeListener({ vv, hasFocus ->
vv.animate().scaleX((if (hasFocus) 1.06f else 1f)).scaleY((if (hasFocus) 1.06f else 1f)).setDuration(140).start();
try { vv.setTranslationZ((if (hasFocus) 10f else 0f)); } catch (e: Exception) {}
});
}

private fun bind(id: Int?, action: Runnable) {
var v: View? = findViewById(id!!)
if (v == null) return;
v.setOnClickListener({ v2 ->  action.run() });
}

private fun animateEntrance() {
var ids: IntArray = intArrayOf(R.id.btn_home_live, R.id.btn_home_movies, R.id.btn_home_series, R.id.btn_home_account, R.id.btn_home_change, R.id.btn_home_settings, R.id.btn_home_refresh, R.id.btn_home_exit)
var delay: Long = 100
for (id in ids) {
var v: View? = findViewById(id!!)
if (v == null) continue;
v.setAlpha(0f);
v.setTranslationY(60f);
v.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(430).setInterpolator(android.view.animation.DecelerateInterpolator(1.4f)).start();
delay += 70;
}
}

// فتح الرئيسية دون إعادة إنشائها إن كانت حية: لا شاشة ترحيب ولا إعادة تحميل
private fun openMain(mode: String?, action: String?) {
try {
var i: Intent = Intent(this, MainActivity::class.java)
i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
if (mode != null) i.putExtra(      "home_mode"      , mode);
if (action != null) i.putExtra(      "home_action"      , action);
startActivity(i);
try { overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } catch (e: Exception) {}
} catch (e: Exception) {
Toast.makeText(this,       "❌ خطأ: "       + e.message, Toast.LENGTH_SHORT).show();
}
}

// نافذة الخروج الذهبية الموحدة (نفسها في الإعدادات)
private fun showUnifiedExitDialog() {
try {
var view: View = android.view.LayoutInflater.from(this).inflate(R.layout.dialog_home_exit, null)
var d: AlertDialog = AlertDialog.Builder(this, android.R.style.Theme_Translucent_NoTitleBar).setView(view).setCancelable(true).create()
view.findViewById<View>(R.id.btn_home_exit_yes).setOnClickListener({ v ->  d.dismiss(); finishAffinity(); });
view.findViewById<View>(R.id.btn_home_exit_no).setOnClickListener({ v ->  d.dismiss() });
d.show();
} catch (e: Exception) { try { finishAffinity(); } catch (e: Exception) {} }
}

private fun hideSystemUI() {
try { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN); } catch (e: Exception) {}
}

 protected override fun onResume() { super.onResume(); hideSystemUI(); try { loadHomeRows() } catch (e: Exception) {} }

 public override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideSystemUI(); }

 public override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
// زر الرجوع لا يخرج من التطبيق: يصغّره فقط (يبقى حياً في الذاكرة)
if (keyCode == KeyEvent.KEYCODE_BACK) { try { moveTaskToBack(true); } catch (e: Exception) { finishAffinity(); }; return true; }
return super.onKeyDown(keyCode, event);
}
}


// ==== statics ====
var WELCOME_SHOWN: Boolean = false
