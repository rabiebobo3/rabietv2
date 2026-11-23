package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import com.rabie.tv2.MainActivity.Ch
import com.rabie.tv2.MainActivity.Server
import com.rabie.tv2.MainActivity.XtreamCallback
import com.rabie.tv2.MainActivity.ServerItem
import com.rabie.tv2.MainActivity.RefreshView156
import com.rabie.tv2.MainActivity.FullSideAdapter
import com.rabie.tv2.MainActivity.GroupAdapter
import com.rabie.tv2.MainActivity.ItemAdapter
import com.rabie.tv2.MainActivity.ManageAdapter
import com.rabie.tv2.MainActivity.ServerAdapter

// ═══════════════════════════════════════════════════════════════════
// MainSearch.kt — البحث (نصي وصوتي) وتطبيع الأسماء
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.setupSearch() {
if (!isInit_edtSearchMain) return;
edtSearchMain.addTextChangedListener(object : TextWatcher {
 public override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
 public override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
var q: String = s.toString()
if (isInit_btnClearSearch) { if (q.length > 0) btnClearSearch.setVisibility(View.VISIBLE); else btnClearSearch.setVisibility(View.GONE); }
filterSearch(q);
}
 public override fun afterTextChanged(s: Editable) {}
});
if (isInit_btnClearSearch) btnClearSearch.setOnClickListener({ v ->  edtSearchMain.setText(      ""      ); btnClearSearch.setVisibility(View.GONE); });
btnVoiceSearch = findViewById(R.id.btn_voice_search);
if (btnVoiceSearch != null) btnVoiceSearch!!.setOnClickListener({ v -> startVoiceSearch(); });
}

// ═══════ 🎤 البحث الصوتي بالعربية ═══════
internal fun MainActivity.startVoiceSearch() {
try {
if (android.os.Build.VERSION.SDK_INT >= 23 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) { requestPermissions(arrayOf<String>(android.Manifest.permission.RECORD_AUDIO), 9101); return; }
var pm: android.content.pm.PackageManager = getPackageManager();
var vi: android.content.Intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
if (pm.queryIntentActivities(vi, 0).isEmpty()) { Toast.makeText(this, "⚠️ الجهاز لا يدعم الإدخال الصوتي — استعمل الكتابة", Toast.LENGTH_LONG).show(); try { if (isInit_edtSearchMain) edtSearchMain.requestFocus(); } catch (e: Exception) {}; return; }
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, "ar");
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar");
vi.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "قول اسم القناة أو الفيلم...");
startActivityForResult(vi, 9100);
} catch (e: Exception) { Toast.makeText(this, "⚠️ تعذر بدء البحث الصوتي", Toast.LENGTH_SHORT).show(); }
}

internal fun MainActivity.arToLat(x0: String): String { try { var x: String = normAr(x0); var sb: StringBuilder = StringBuilder(); for (ch in x) { when (ch) { 'ا' -> sb.append('a'); 'ب' -> sb.append('b'); 'ت' -> sb.append('t'); 'ث' -> sb.append('s'); 'ج' -> sb.append('j'); 'ح' -> sb.append('h'); 'خ' -> sb.append("kh"); 'د' -> sb.append('d'); 'ذ' -> sb.append('z'); 'ر' -> sb.append('r'); 'ز' -> sb.append('z'); 'س' -> sb.append('s'); 'ش' -> sb.append("sh"); 'ص' -> sb.append('s'); 'ض' -> sb.append('d'); 'ط' -> sb.append('t'); 'ظ' -> sb.append('z'); 'ع' -> sb.append('a'); 'غ' -> sb.append("gh"); 'ف' -> sb.append('f'); 'ق' -> sb.append('k'); 'ك' -> sb.append('k'); 'ل' -> sb.append('l'); 'م' -> sb.append('m'); 'ن' -> sb.append('n'); 'ه' -> sb.append('h'); 'و' -> sb.append('w'); 'ي' -> sb.append('y'); ' ' -> {}; else -> { if (ch >= 'a' && ch <= 'z') sb.append(ch); else if (ch >= '0' && ch <= '9') sb.append(ch) } } }; return sb.toString(); } catch (e: Exception) { return ""; } }

internal fun MainActivity.latinPh(x0: String): String { try { var x: String = x0.toLowerCase(); var sb: StringBuilder = StringBuilder(); for (ch in x) { if (ch >= 'a' && ch <= 'z') { when (ch) { 'c' -> sb.append('k'); 'q' -> sb.append('k'); 'g' -> sb.append('j'); 'x' -> sb.append("ks"); else -> sb.append(ch) } } else if (ch >= '0' && ch <= '9') sb.append(ch) }; return sb.toString(); } catch (e: Exception) { return ""; } }

internal fun MainActivity.lcsRatio(a: String, b: String): Float { try { if (a.isEmpty() || b.isEmpty()) return 0f; var n: Int = a.length; var m: Int = b.length; if (n * m > 900000) return 0f; var prev: IntArray = IntArray(m + 1); var cur: IntArray = IntArray(m + 1); for (i in 1..n) { for (j in 1..m) { cur[j] = (if (a[i-1] == b[j-1]) prev[j-1] + 1 else Math.max(prev[j], cur[j-1])) }; var tmp: IntArray = prev; prev = cur; cur = tmp; java.util.Arrays.fill(cur, 0) }; var l: Int = prev[m]; return (2.0f * l) / (n + m); } catch (e: Exception) { return 0f } }

internal fun MainActivity.latBest(c: Ch, latQ: String): Float { try { if (c.n == null || latQ.isEmpty()) return 0f; var latN: String? = latPhCache.get(c.n); if (latN == null) { latN = latinPh(c.n); if (latPhCache.size < 15000) latPhCache.put(c.n, latN) }; var best: Float = lcsRatio(latQ, latN); var sp: Int = latN!!.indexOf('k'); try { var full: String = latN; var i1: Int = indexOfWord2(full); if (i1 > 0) { var r2: Float = lcsRatio(latQ, full.substring(i1)); if (r2 > best) best = r2; } } catch (e: Exception) {}; return best; } catch (e: Exception) { return 0f } }

internal fun MainActivity.indexOfWord2(full: String): Int { try { var cnt: Int = 0; for (i in 0 until full.length) { if (full[i] == ' ') { cnt++; if (cnt == 1) return i + 1 } }; return -1; } catch (e: Exception) { return -1 } }

internal fun MainActivity.normAr(sx: String): String { try { if (sx == null) return ""; var cc: String? = arNormCache.get(sx); if (cc != null) return cc; var x: String = sx.toLowerCase(); x = arRgxD.replace(x, ""); x = x.replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ة','ه').replace('ى','ي').replace('ؤ','و').replace('ئ','ي'); if (arNormCache.size < 12000) arNormCache.put(sx, x); return x; } catch (e: Exception) { return sx; } }

internal fun MainActivity.filterSearch(q: String) { var q: String = q; 
try {
if (q == null) q =       ""      ;
q = normAr(q.trim());
if (q.isEmpty()) {
isSearchActive = false;
if (originalItemsForSearch != null && !originalItemsForSearch.isEmpty()) {
currentItems = ArrayList(originalItemsForSearch);
originalItemsForSearch.clear();
rvI.setAdapter(this@filterSearch.ItemAdapter(currentItems));
} else renderGallery(currentPid);
return;
}
if (!isSearchActive) originalItemsForSearch = ArrayList(currentItems);
isSearchActive = true;
var source: MutableList<Ch> = ArrayList()
if (currentMode.equals(      "fav"      )) source = favList;
else if (currentMode.equals(      "history"      )) source = watchHistory;
else {
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
for (list in catalogueSnapshot136(target).values) source.addAll(list);
for (c in databaseSnapshot136()) if (c.pid != null && !c.pid.equals(      "root"      ) && !source.contains(c)) source.add(c);
}
var filtered: MutableList<Ch> = ArrayList()
var qToks: kotlin.collections.List<String> = ArrayList<String>()
try { if (q.contains(" ")) qToks = q.split(" "); } catch (e: Exception) {}
for (c in source) {
if (c.isDeleted) continue;
if (isKidsMode && isAdultContent(c)) continue;
var okM: Boolean = false
if (c.n != null) { var nl: String = normAr(c.n); if (!nl.isEmpty()) { if (nl.contains(q)) okM = true; else if (qToks.size > 1) { var allT: Boolean = true; for (t in qToks) { if (t.length >= 2 && !nl.contains(t)) { allT = false; break } }; okM = allT; } } }
if (!okM && c.g != null && normAr(c.g).contains(q)) okM = true;
if (okM) filtered.add(c);
}
currentItems = filtered!!;
rvI.setAdapter(this@filterSearch.ItemAdapter(currentItems));
if (voiceAutoPlay) {
voiceAutoPlay = false;
if (filtered.isEmpty()) {
var latQ: String = arToLat(q)
var bestC: Ch? = null; var bestR: Float = 0f
var sugg: MutableList<Ch> = ArrayList<Ch>()
try {
for (c in source) {
if (c.isDeleted || c.n == null) continue;
if (isKidsMode && isAdultContent(c)) continue;
var r: Float = (if (latQ.isEmpty()) 0f else latBest(c, latQ))
if (r > bestR) { bestR = r; bestC = c }
if (r >= 0.45f && sugg.size < 12) sugg.add(c)
}
} catch (e: Exception) {}
if (bestC != null && bestR >= 0.70f) {
var pn: String = bestC!!.n; Toast.makeText(this, "🎬 " + pn, Toast.LENGTH_SHORT).show();
var pc: Ch = bestC!!
handler.postDelayed({ -> try { if (isStalkerServer() && "movie".equals(pc.streamType)) playStalkerMovie(pc, 0, true); else if (isStalkerServer() && "episode".equals(pc.streamType)) playStalkerEpisode(pc); else playSmart(pc, 0, true); } catch (e: Exception) {} }, 700);
handler.postDelayed({ -> try { if (isInit_edtSearchMain) edtSearchMain.setText(""); } catch (e: Exception) {} }, 900);
} else if (!sugg.isEmpty()) { currentItems = sugg; rvI.setAdapter(this@filterSearch.ItemAdapter(currentItems)); Toast.makeText(this, "🎤 هذه أقرب النتائج لـ: " + q, Toast.LENGTH_LONG).show(); handler.postDelayed({ -> try { if (isInit_edtSearchMain) edtSearchMain.setText(""); } catch (e: Exception) {} }, 1600); }
else { Toast.makeText(this, "🎤 لم أجد: " + q, Toast.LENGTH_SHORT).show(); handler.postDelayed({ -> try { if (isInit_edtSearchMain) edtSearchMain.setText(""); } catch (e: Exception) {} }, 1600); }
} else {
var pick: Ch? = null
if (filtered.size == 1) pick = filtered.get(0)
else { for (c in filtered) { if (normAr(c.n).equals(q)) { pick = c; break } }; if (pick == null) { var stc: Int = 0; for (c in filtered) { if (normAr(c.n).startsWith(q)) { stc++; pick = c; } }; if (stc != 1) pick = null; } }
if (pick != null) { var pn: String = pick!!.n; Toast.makeText(this, "🎬 " + pn, Toast.LENGTH_SHORT).show(); handler.postDelayed({ -> try { var pc: Ch = pick!!; if (isStalkerServer() && "movie".equals(pc.streamType)) playStalkerMovie(pc, 0, true); else if (isStalkerServer() && "episode".equals(pc.streamType)) playStalkerEpisode(pc); else playSmart(pc, 0, true); } catch (e: Exception) {} }, 700); handler.postDelayed({ -> try { if (isInit_edtSearchMain) edtSearchMain.setText(""); } catch (e: Exception) {} }, 900); }
else Toast.makeText(this, "🎤 اختر من النتائج — وجدت " + filtered.size, Toast.LENGTH_SHORT).show();
}
}
} catch (e: Exception) { addDebug(      "Search error: "       + e.message); }
}

internal fun MainActivity.cleanChName(raw: String): String { try { var t: String = raw.trim(); if (t.isEmpty()) return t; t = reJ1.replace(t, "").trim(); t = reJ2.replace(t, " ").trim(); t = reJ3.replace(t, " "); if (nameMapArr == null) { try { var nmS: String = settingsPref.getString("namemap", "") ?: ""; if (!nmS.isEmpty()) { var jo: org.json.JSONObject = org.json.JSONObject(nmS); var mm: String = jo.optString("m", ""); nameMapArr = mm.split("\\n").toTypedArray() } } catch (eM: Exception) {}; if (nameMapArr == null) nameMapArr = arrayOf() }; var arr: Array<String>? = nameMapArr; if (arr != null && !arr.isEmpty()) { var rt: String = raw.trim(); for (ln in arr) { var k: Int = ln.indexOf("=>"); if (k > 0) { var oldN: String = ln.substring(0, k).trim(); var newN: String = ln.substring(k + 2).trim(); if (!oldN.isEmpty() && !newN.isEmpty() && (t.equals(oldN) || rt.equals(oldN))) return newN } } }; return if (t.isEmpty()) rt2(raw) else t } catch (e: Exception) { return raw } }

internal fun MainActivity.rt2(raw: String): String { return raw.trim() }

internal fun MainActivity.cleanAllNames() { try { var seen: java.util.HashSet<Int> = java.util.HashSet(); synchronized(database) { for (c in databaseSnapshot136()) { var h: Int = System.identityHashCode(c); if (seen.contains(h)) continue; seen.add(h); c.n = cleanChName(c.n) } }; synchronized(live) { for (k in catalogueSnapshot136(live).keys) { var lst: MutableList<Ch>? = live.get(k); if (lst != null) for (c in lst) { var h2: Int = System.identityHashCode(c); if (seen.contains(h2)) continue; seen.add(h2); c.n = cleanChName(c.n) } } }; synchronized(movie) { for (k in catalogueSnapshot136(movie).keys) { var lst2: MutableList<Ch>? = movie.get(k); if (lst2 != null) for (c in lst2) { var h3: Int = System.identityHashCode(c); if (seen.contains(h3)) continue; seen.add(h3); c.n = cleanChName(c.n) } } }; addDebug("تنظيف الأسماء: تم") } catch (e: Exception) {} }

internal fun MainActivity.normN116(s: String): String = RescueNames136.normalize(s)
