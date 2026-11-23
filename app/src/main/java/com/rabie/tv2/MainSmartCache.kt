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
// MainSmartCache.kt — كاش الكتالوج وكاش الروابط
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.getCachedLink(key: String): String? { if (key == null) return null; var u: String = linkCacheUrl.get(key) ?: ""; var t: Long = linkCacheTime.get(key) ?: 0L; if (u == null || t == null || u.isEmpty()) return null; if (System.currentTimeMillis() - t > (if (key.startsWith("lv:")) 5 * 60 * 1000L else LINK_CACHE_TTL_MS)) { linkCacheUrl.remove(key); linkCacheTime.remove(key); return null; }; return u; }

internal fun MainActivity.putCachedLink(key: String, url: String) { if (key == null || url == null || url!!.isEmpty()) return; linkCacheUrl.put(key, url!!); linkCacheTime.put(key, System.currentTimeMillis()); }

internal fun MainActivity.clearLinkCache() { linkCacheUrl.clear(); linkCacheTime.clear(); linkCacheUsed = false; linkCacheLastKey = null; linkCacheOriginCh = null; sideExpandId = null; }

internal fun MainActivity.collectSideEpisodes(rootId: String): MutableList<Ch> { var out: MutableList<Ch> = ArrayList(); if (rootId == null || rootId.isEmpty()) return out; synchronized (database) { for (c in databaseSnapshot136()) { if (c.isDeleted || rootId.equals(c.id)) continue; if (rootId.equals(c.pid) &&       "episode"      .equals(c.streamType)) out.add(c); else if (rootId.equals(c.pid) &&       "1"      .equals(c.isF)) { for (e in databaseSnapshot136()) if (!e.isDeleted && c.id.equals(e.pid) &&       "episode"      .equals(e.streamType)) out.add(e); } } }; return out; }

internal fun MainActivity.loadSmartCache(): Boolean {
try {
var cacheId: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var fileName: String =   "smart_cache_"       + cacheId +       ".json"  
var cacheFile = java.io.File(getFilesDir(), fileName)
if (!cacheFile.exists()) return false;
var lastMod: Long = cacheFile.lastModified()
if (System.currentTimeMillis() - lastMod > SMART_CACHE_TTL) return false;
// ملف فاسد ضخم (كاش إصدارات قديمة) → حذف فوري بدل انفجار الذاكرة
if (cacheFile.length() > 45000000L) { try { cacheFile.delete() } catch (eD: Exception) {} ; addDebug("SmartCache: file too large, deleted"); return false }
// قراءة بالبث: كل عنصر يفك فوراً — لا نص ضخم في الذاكرة إطلاقاً
var restored: MutableList<Ch> = ArrayList<Ch>()
var stm = LinkedHashMap<String,String>(); var sse = LinkedHashMap<String,String>(); var sgn = HashMap<String,String>()
var xlc = HashMap<String,String>(); var xvc = HashMap<String,String>(); var xsc = HashMap<String,String>()
try {
var jr: com.google.gson.stream.JsonReader = com.google.gson.stream.JsonReader(java.io.FileReader(cacheFile))
jr.setLenient(true)
jr.beginObject()
while (jr.hasNext()) {
var nm: String = jr.nextName()
if (nm.equals("database")) {
jr.beginArray()
while (jr.hasNext()) {
try { var c: Ch = Gson().fromJson(jr, Ch::class.java); if (c != null && restored.size < 20000) restored.add(c) else if (restored.size >= 20000) jr.skipValue() } catch (eI: Exception) { try { jr.skipValue() } catch (eS: Exception) {} }
}
jr.endArray()
} else if (nm.equals("stalkerMovieCategories")) { try { var t4 = object : TypeToken<LinkedHashMap<String,String>>() {}.getType(); var r4: LinkedHashMap<String,String>? = Gson().fromJson(jr, t4); if (r4 != null) stm.putAll(r4) } catch (e4: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("stalkerSeriesCategories")) { try { var t5 = object : TypeToken<LinkedHashMap<String,String>>() {}.getType(); var r5: LinkedHashMap<String,String>? = Gson().fromJson(jr, t5); if (r5 != null) sse.putAll(r5) } catch (e5: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("stalkerGenres")) { try { var t6 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r6: HashMap<String,String>? = Gson().fromJson(jr, t6); if (r6 != null) sgn.putAll(r6) } catch (e6: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtLiveCats")) { try { var t7 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r7: HashMap<String,String>? = Gson().fromJson(jr, t7); if (r7 != null) xlc.putAll(r7) } catch (e7: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtVodCats")) { try { var t8 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r8: HashMap<String,String>? = Gson().fromJson(jr, t8); if (r8 != null) xvc.putAll(r8) } catch (e8: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtSeriesCats")) { try { var t9 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r9: HashMap<String,String>? = Gson().fromJson(jr, t9); if (r9 != null) xsc.putAll(r9) } catch (e9: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else { try { jr.skipValue() } catch (eS: Exception) {} }
}
jr.endObject(); jr.close()
} catch (eJ: Throwable) { addDebug("SmartCache stream error: " + eJ.message) }
if (!restored.isEmpty()) {
database.clear()
synchronized(database) { database.addAll(restored) }
live.clear(); movie.clear(); series.clear()
for (c in databaseSnapshot136()) {
if (c.isDeleted) continue;
if (isKidsMode && isAdultContent(c)) continue;
if (deletedGroups.contains(c.g)) continue;
var t: String = getT(c)
if (t.equals(      "movie"      )) movie.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c);
else if (t.equals(      "series"      )) series.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c);
else live.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c);
}
}
if (!stm.isEmpty()) stalkerMovieCategories = stm
if (!sse.isEmpty()) stalkerSeriesCategories = sse
if (!sgn.isEmpty()) stalkerGenres = sgn
if (!xlc.isEmpty()) xtLiveCats = xlc
if (!xvc.isEmpty()) xtVodCats = xvc
if (!xsc.isEmpty()) xtSeriesCats = xsc
return !database.isEmpty();
} catch (t0: Throwable) { addDebug(      "SmartCache load error: "       + t0.message); return false; }
}

fun MainActivity.deleteSmartCacheFile() { try {
var cid: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var f3: java.io.File = java.io.File(getFilesDir(),   "smart_cache_"       + cid +       ".json"  )
if (f3.exists()) f3.delete()
if (isInit_cachePref) cachePref.edit().remove("cache_time_" + cid).apply()
} catch (e: Exception) {} }

internal fun MainActivity.saveSmartCache() {
    if(refreshActive151)return
    cacheSavePending135.set(true)
    if (!cacheSaveBusy135.compareAndSet(false, true)) return
    Thread {
        try { do { cacheSavePending135.set(false); saveSmartCacheInternal() } while (cacheSavePending135.get()) }
        finally { cacheSaveBusy135.set(false); if (cacheSavePending135.get()) saveSmartCache() }
    }.start()
}

internal fun MainActivity.saveSmartCacheInternal() {
try {
var cacheId: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var fileName: String =   "smart_cache_"       + cacheId +       ".json"  
var cacheFile = java.io.File(getFilesDir(), fileName)
// كتابة مجزأة: لا نبني النص الكبير كاملاً في الذاكرة (كان سبب OutOfMemoryError)
var writer = java.io.FileWriter(cacheFile)
writer.write("{\"database\":[")
var stepS: Int = 1200
var iS: Int = 0
var firstS: Boolean = true
while (true) {
if (iS >= 20000) break
var subS: MutableList<Ch> = ArrayList<Ch>()
synchronized(database) { var endS: Int = Math.min(database.size, iS + stepS); while (iS < endS) { subS.add(database.get(iS)); iS++ } }
if (subS.isEmpty()) break
var chunkS: String = Gson().toJson(subS)
if (chunkS.length >= 2) chunkS = chunkS.substring(1, chunkS.length - 1) else chunkS = ""
if (!firstS && !chunkS.isEmpty()) writer.write(",")
if (!chunkS.isEmpty()) { writer.write(chunkS); firstS = false }
subS.clear()
}
writer.write("],\"stalkerMovieCategories\":"); writer.write(Gson().toJson(stalkerMovieCategories))
writer.write(",\"stalkerSeriesCategories\":"); writer.write(Gson().toJson(stalkerSeriesCategories))
writer.write(",\"stalkerGenres\":"); writer.write(Gson().toJson(stalkerGenres))
writer.write(",\"xtLiveCats\":"); writer.write(Gson().toJson(xtLiveCats))
writer.write(",\"xtVodCats\":"); writer.write(Gson().toJson(xtVodCats))
writer.write(",\"xtSeriesCats\":"); writer.write(Gson().toJson(xtSeriesCats))
writer.write(",\"timestamp\":"); writer.write(java.lang.Long.toString(System.currentTimeMillis()))
writer.write(",\"serverId\":"); writer.write(Gson().toJson(activeServerId))
writer.write("}")
writer.close();
if (isInit_cachePref) cachePref.edit().putLong(      "cache_time_"       + cacheId, System.currentTimeMillis()).apply();
addDebug(      "SmartCache saved: "       + database.size +       " items"      );
} catch (t0: Throwable) { addDebug(      "SmartCache save error: "       + t0.message); }
}

internal fun MainActivity.isSmartCacheValid(): Boolean {
try {
var cacheId: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var cacheFile = java.io.File(getFilesDir(),       "smart_cache_"       + cacheId +       ".json"      )
if (!cacheFile.exists()) return false;
return System.currentTimeMillis() - cacheFile.lastModified() < SMART_CACHE_TTL;
} catch (e: Exception) { return false; }
}
