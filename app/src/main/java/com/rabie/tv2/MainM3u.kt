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
// MainM3u.kt — قوائم M3U والتحميل العام للبيانات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.getM3UAttr(line: String, key: String): String { if (line == null || key == null) return       ""      ; try { var m1: Matcher = Pattern.compile(key +       "=\"([^\"]*)\""      , Pattern.CASE_INSENSITIVE).matcher(line); if (m1.find()) return m1.group(1).trim(); var m2: Matcher = Pattern.compile(key +       "=([^\\s]+)"      , Pattern.CASE_INSENSITIVE).matcher(line); if (m2.find()) return m2.group(1).trim(); } catch (e: Exception) {}; return       ""      ; }

internal fun MainActivity.getOrCreateM3uSeries(group: String, name: String, logo: String): Ch { var group: String = group; var name: String = name; var logo: String = logo; if (group == null || group.isEmpty()) group =       "عام"      ; if (name == null || name!!.isEmpty()) name = group; if (logo == null) logo =       ""      ; var key: String = group +       "|"       + name; var existing: Ch? = m3uSeriesFolders.get(key); if (existing != null) { if ((existing.l == null || existing.l.isEmpty()) && !logo.isEmpty()) existing.l = logo; return existing; }; var s: Ch = Ch(); s.n = name; s.u =       ""      ; s.g = group; s.l = logo; s.id =       "m3u_series_"       + Integer.toHexString(key.hashCode()); s.pid =       "root"      ; s.isF =       "1"      ; s.streamType =       "series"      ; s.streamId = s.id; s.order = database.size; synchronized (database) { database.add(s); }; series.getOrPut(group) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(s); m3uSeriesFolders.put(key, s); return s; }

internal fun MainActivity.getOrCreateM3uSeason(seriesFolder: Ch, seasonNum: Int, logo: String): Ch? { var logo: String = logo; if (seriesFolder == null) return null; if (logo == null) logo =       ""      ; var key: String = seriesFolder.id +       "|"       + seasonNum; var existing: Ch? = m3uSeasonFolders.get(key); if (existing != null) { if ((existing.l == null || existing.l.isEmpty()) && !logo.isEmpty()) existing.l = logo; return existing; }; var s: Ch = Ch(); s.n =       "الموسم "       + seasonNum; s.u =       ""      ; s.g = seriesFolder.g; s.l = logo; s.id =       "m3u_season_"       + seriesFolder.id +       "_"       + seasonNum; s.pid = seriesFolder.id; s.isF =       "1"      ; s.streamType =       "season"      ; s.streamId = java.util.Objects.toString(seasonNum); s.movieId = seriesFolder.streamId; s.seasonId = java.util.Objects.toString(seasonNum); s.order = database.size; synchronized (database) { database.add(s); }; m3uSeasonFolders.put(key, s); return s; }

internal fun MainActivity.addM3UItem(c: Ch) { if (c == null) return; if (isKidsMode && isAdultContent(c)) return; if (c.id == null || c.id.isEmpty()) c.id =       "m3u_"       + UUID.randomUUID().toString(); if (c.g == null || c.g.isEmpty()) c.g =       "عام"      ; if (c.pid == null || c.pid.isEmpty()) c.pid =       "root"      ; var type: String = (if (c.streamType == null)     ""     else c.streamType.toLowerCase()); if (      "1"      .equals(c.isF) || type!!.equals(      "series"      ) || type!!.equals(      "season"      )) { if (type!!.isEmpty()) c.streamType =(if ((c.pid != null && !      "root"      .equals(c.pid)))     "season"     else     "series"    ); if (c.streamId == null || c.streamId.isEmpty()) c.streamId = c.id; if (      "season"      .equals(c.streamType) && (c.movieId == null || c.movieId.isEmpty()) && c.pid != null && !      "root"      .equals(c.pid)) c.movieId = c.pid; synchronized (database) { database.add(c); }; if (getT(c).equals(      "series"      )) series.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c); return; }; if (!type!!.equals(      "movie"      ) && !type!!.equals(      "live"      )) { var title: String = (if (c.n == null)     ""     else c.n); var seasonNum: Int = -1; var seriesName: String =  ""      ; var m1: Matcher = Pattern.compile(      "(?i)\\bS\\s*(\\d+)\\s*E\\s*\\d+\\b"      ).matcher(title); var m2: Matcher = Pattern.compile(      "(?i)\\b(\\d{1,2})x\\d{1,3}\\b"      ).matcher(title); var m3: Matcher = Pattern.compile(      "الموسم\\s*(\\d+)"      ).matcher(title); var m4: Matcher = Pattern.compile(      "(?i)Episode\\s*\\d+"      ).matcher(title); var m5: Matcher = Pattern.compile(      "الحلقة\\s*(\\d+)"      ).matcher(title); if (m1.find()) { seasonNum = Integer.parseInt(m1.group(1)); seriesName = title.substring(0, m1.start()).trim(); } else if (m2.find()) { seasonNum = Integer.parseInt(m2.group(1)); seriesName = title.substring(0, m2.start()).trim(); } else if (m3.find()) { seasonNum = Integer.parseInt(m3.group(1)); seriesName = title.substring(0, m3.start()).trim(); } else if (m4.find()) { seasonNum = 1; seriesName = title.substring(0, m4.start()).trim(); } else if (m5.find()) { seasonNum = 1; seriesName = title.substring(0, m5.start()).trim(); }; if (seasonNum > 0) { seriesName = seriesName.trim(); while (seriesName.endsWith(      "-"      ) || seriesName.endsWith(      "_"      )) seriesName = seriesName.substring(0, seriesName.length - 1).trim(); if (seriesName.isEmpty()) seriesName = c.g; var seriesFolder: Ch = getOrCreateM3uSeries(c.g, seriesName, c.l); var seasonFolder: Ch? = getOrCreateM3uSeason(seriesFolder, seasonNum, c.l); if (seasonFolder != null) { c.pid = seasonFolder.id; c.streamType =       "episode"      ; c.movieId = seriesFolder.streamId; c.seasonId = java.util.Objects.toString(seasonNum); if (seriesFolder.l == null || seriesFolder.l.isEmpty()) seriesFolder.l = c.l; if (seasonFolder.l == null || seasonFolder.l.isEmpty()) seasonFolder.l = c.l; } } }; synchronized (database) { database.add(c); }; var t: String = getT(c); var target: MutableMap<String, MutableList<Ch>> = (if (t.equals(      "movie"      )) movie else ((if (t.equals(      "series"      )) series else live))); target.getOrPut(c.g) {  ArrayList() } .add(c); }

internal fun MainActivity.loadData() {
try {
// 🚀 قاعدة التحميل الواحد: تحميل كامل حقيقي مرة واحدة كل جلسة (يبني اتصال السيرفر والتوكن)، وبعدها تنقّل فوري بلا أي إعادة تحميل
if (!forceReload && loadedThisSession) { setModeAfterLoad(); return; }
forceReload = false;
database.clear(); live.clear(); movie.clear(); series.clear(); m3uSeriesFolders.clear(); m3uSeasonFolders.clear(); stalkerGenres.clear(); stalkerMovieCategories.clear(); stalkerSeriesCategories.clear(); xtLiveCats.clear(); xtVodCats.clear(); xtSeriesCats.clear(); xtreamCache.clear(); xtreamCacheTime.clear();
if (!activeServerId.isEmpty()) {
watchdogArmed = true; watchdogT = System.currentTimeMillis(); m3uRetries = 0;
var servers: MutableList<Server> = getServersList()
for (s in servers!!) if (s.id.equals(activeServerId)) {
var type: String = s.type
if (type!!.equals(getString(R.string.server_m3u)) || type!!.equals(getString(R.string.server_github))) fetchM3U(s.url);
else if (type!!.equals(getString(R.string.server_local))) { if (s.filePath != null && !s.filePath.isEmpty()) readLocalM3U(Uri.parse(s.filePath)); }
else if (type!!.equals(getString(R.string.server_xtream))) fetchXtreamData(s.url, s.username, s.password);
else if (type!!.equals(getString(R.string.server_mac))) { var u: String = s.url + ((if (s.url!!.contains(      "?"      ))     "&"     else     "?"    )) +       "mac="       + s.mac; fetchStalkerMacPortal(u); }
return;
}
}
Toast.makeText(this,       "لا يوجد سيرفر مفعّل — فعّل سيرفراً من الإعدادات أو سجّل دخولك"      , Toast.LENGTH_LONG).show();
} catch (e: Exception) { Toast.makeText(this,       "⚠️ خطأ في التحميل"      , Toast.LENGTH_SHORT).show(); }
}

internal fun MainActivity.readLocalM3U(uri: Uri) { try {
    contentResolver.openInputStream(uri)!!.bufferedReader().use { parseReader135(it) }
    loadedThisSession = true; if(refreshActive151)finishRefresh151(database.isNotEmpty())else setModeAfterLoad()
} catch (e: Exception) { if(refreshActive151)finishRefresh151(false);Toast.makeText(this, "خطأ في قراءة الملف", Toast.LENGTH_LONG).show() } }

internal fun MainActivity.fetchM3U(url: String) {
    val generation = m3uLoad135.incrementAndGet()
    showLoading(true)
    Thread {
        var connection: java.net.HttpURLConnection? = null
        try {
            connection = java.net.URL(url.trim()).openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 15000; connection.readTimeout = 25000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (connection.responseCode !in 200..299) throw java.io.IOException("HTTP " + connection.responseCode)
            val file = java.io.File.createTempFile("playlist135", ".m3u", cacheDir)
            try {
                connection.inputStream.use { input -> file.outputStream().use { output ->
                    val buffer = ByteArray(16384); var total = 0L
                    while (true) { val n = input.read(buffer); if (n < 0) break
                        if (generation != m3uLoad135.get() || isFinishing) throw java.io.InterruptedIOException("Cancelled")
                        total += n; if (total > 128L * 1024 * 1024) throw java.io.IOException("Playlist too large")
                        output.write(buffer, 0, n)
                    }
                } }
                runOnUiThread {
                    if (generation == m3uLoad135.get() && !isFinishing) {
                        try { file.bufferedReader(Charsets.UTF_8).use { parseReader135(it) }
                            loadedThisSession = true; m3uRetries = 0; if(refreshActive151)finishRefresh151(database.isNotEmpty())else setModeAfterLoad()
                        } finally { file.delete(); showLoading(false) }
                    } else file.delete()
                }
            } catch (e: Exception) { file.delete(); throw e }
        } catch (e: Exception) { runOnUiThread {
            if (generation == m3uLoad135.get() && !isFinishing) {
                showLoading(false)
                if(refreshActive151)finishRefresh151(false)
                Toast.makeText(this, "تعذر تحميل قائمة M3U: " + e.message, Toast.LENGTH_LONG).show()
            }
        } } finally { connection?.disconnect() }
    }.start()
}

internal fun MainActivity.parse(text: String) { text.reader().buffered().use { parseReader135(it) } }

internal fun MainActivity.parseReader135(reader: java.io.BufferedReader) { try { database.clear(); live.clear(); movie.clear(); series.clear(); m3uSeriesFolders.clear(); m3uSeasonFolders.clear(); var cur: Ch? = null; while (true) { val raw135 = reader.readLine() ?: break; val l = raw135.trim().removePrefix("\uFEFF"); if (l.contains(      "#EXTINF:"      )) { cur = Ch(); var lastComma: Int = l.lastIndexOf(      ","      ); cur.n =(if (lastComma > 0) l.substring(lastComma + 1).trim() else     "Unknown"    ); cur.g = getM3UAttr(l,       "group-title"      ); if (cur.g.isEmpty()) cur.g =       "عام"      ; cur.l = getM3UAttr(l,       "tvg-logo"      ); cur.id =(if (l.contains(      "tvg-id=\""      )) l.split(      "tvg-id=\""      )[1].split(      "\""      )[0] else     ""    ); cur.pid =(if (l.contains(      "parent-id=\""      )) l.split(      "parent-id=\""      )[1].split(      "\""      )[0] else     "root"    ); cur.isF =(if (l.contains(      "is-folder=\""      )) l.split(      "is-folder=\""      )[1].split(      "\""      )[0] else     "0"    ); var customType: String = getM3UAttr(l, "r-type"); if (customType.isEmpty()) customType = getM3UAttr(l,       "type"      ); if (customType.isEmpty()) customType = getM3UAttr(l,       "stream-type"      ); if (!customType.isEmpty()) cur.streamType = customType.toLowerCase(); var seriesId: String = getM3UAttr(l,       "series-id"      ); if (!seriesId.isEmpty()) cur.movieId = seriesId; var seasonNumber: String = getM3UAttr(l,       "season-number"      ); if (!seasonNumber.isEmpty()) { cur.seasonId = seasonNumber; if (cur.streamType == null || cur.streamType.isEmpty()) cur.streamType =       "episode"      ; }; if (!      "root"      .equals(cur.pid) && (cur.streamType == null || cur.streamType.isEmpty())) cur.streamType =       "episode"      ; cur.order = database.size; } else if (cur != null && !l.trim().isEmpty() && !l.trim().startsWith(      "#"      )) { var url: String = l.trim(); var isValidUrl: Boolean = url!!.startsWith(      "http"      ) || url!!.startsWith(      "rtmp"      ) || url!!.startsWith(      "rtsp"      ) || url!!.startsWith(      "mms"      ) || url!!.startsWith(      "magnet"      ) || url!!.startsWith(      "file"      ) || url!!.contains(      "://"      ); if (isValidUrl) { cur!!.u = url; addM3UItem(cur); cur = null; } } } } catch (e: Exception) {} }
