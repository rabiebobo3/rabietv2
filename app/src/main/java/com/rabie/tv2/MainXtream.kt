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
// MainXtream.kt — سيرفرات Xtream Codes
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.configureXtream(host: String, username: String, password: String) { this.xtreamHost =(if (host != null) host!!.trim()!!.replace(Regex(      "/+$"      ),     ""      ) else     ""    ); this.xtreamUsername =(if (username != null) username.trim() else     ""    ); this.xtreamPassword =(if (password != null) password.trim() else     ""    ); xtreamCache.clear(); xtreamCacheTime.clear(); }

internal fun MainActivity.buildXtreamApiUrl(action: String?, params: MutableMap<String, String>?): String? { var url: StringBuilder = StringBuilder(xtreamHost +       "/player_api.php?"      ); url!!.append(      "username="      ).append(Uri.encode(xtreamUsername)); url!!.append(      "&password="      ).append(Uri.encode(xtreamPassword)); if (action != null && !action!!.isEmpty()) url!!.append(      "&action="      ).append(action); if (params != null) { for (eXt in params.entries) { if (eXt.value != null && !eXt.value.isEmpty()) url!!.append(      "&"      ).append(eXt.key!!).append(      "="      ).append(Uri.encode(eXt.value)); } }; return url!!.toString(); }

internal fun MainActivity.fetchXtreamApi(action: String?, params: MutableMap<String, String>?, callback: XtreamCallback) { if (!isNetworkAvailable()) { callback.onError(      "No Internet"      ); return; }; var url: String? = buildXtreamApiUrl(action, params); if (xtreamCache.containsKey(url!!) && xtreamCacheTime.containsKey(url!!)) if (System.currentTimeMillis() - (xtreamCacheTime.get(url!!) ?: 0L) < XTREAM_CACHE_TTL) { callback.onSuccess((xtreamCache[url] ?: "")); return; }; var req: StringRequest = object : CatalogueStringRequest135(Request.Method.GET, url, Response.Listener<String> { response ->  try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); if (obj.has(      "user_info"      )) { var userInfo: JsonObject = obj.getAsJsonObject(      "user_info"      ); var status: String = (if (userInfo.has(      "status"      )) userInfo.get(      "status"      ).getAsString().toLowerCase() else     ""    ); if (!status.isEmpty() && !status.equals(      "active"      ) && !status.equals(      "valid"      )) { callback.onError(      "Account status: "       + status); return@Listener; } }; if (obj.has(      "message"      )) { var msg: String = obj.get(      "message"      ).getAsString().toLowerCase(); if (msg.contains(      "invalid username"      ) || msg.contains(      "invalid password"      ) || msg.contains(      "expired"      ) || msg.contains(      "disabled"      )) { callback.onError(obj.get(      "message"      ).getAsString()); return@Listener; } } } catch (e: Exception) {}; if (!response.startsWith("@catalogue135:") && !response.startsWith("@catalogue145:") && response.length < 262144) { xtreamCache.put(url!!, response); xtreamCacheTime.put(url!!, System.currentTimeMillis()); }; callback.onSuccess(response); }, Response.ErrorListener { error ->  callback.onError((if (error != null) error.message else     "Unknown error"    )) }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(); h.put(      "Accept"      ,       "application/json,text/javascript,*/*"      ); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }

internal fun MainActivity.fetchXtreamData(serverUrl: String, username: String, password: String) { if (!isNetworkAvailable()) { runOnUiThread({ ->  showLoading(false); Toast.makeText(this,       "⚠️ لا يوجد إنترنت"      , Toast.LENGTH_SHORT).show(); }); return; }; showLoading(true); debugLog.setLength(0); configureXtream(serverUrl, username, password); if (xtreamHost.isEmpty() || xtreamUsername.isEmpty() || xtreamPassword.isEmpty()) { runOnUiThread({ ->  showLoading(false); Toast.makeText(this,       "❌ بيانات Xtream ناقصة"      , Toast.LENGTH_SHORT).show(); }); return; }; fetchXtreamApi(      "get_user_info"      , null, object : XtreamCallback {override fun onSuccess(response: String?) { loadAllXtreamContent(); }; public override fun onError(error: String?){ runOnUiThread({ ->  showLoading(false); Toast.makeText(this@fetchXtreamData,       "❌ خطأ: "       + error, Toast.LENGTH_LONG).show(); failoverNext("خطأ اتصال Xtream"); }); } }); }

internal fun MainActivity.loadAllXtreamContent() {
vodReady116 = false; seriesReady116 = false
runOnUiThread({ -> try { startCatLoading("جاري تحميل القنوات...") } catch (eL0: Exception) {} })
// ═══ v117: جلب مثل Ultimate — القنوات أولاً ثم الأفلام/المسلسلات بالخلفية (متسلسل لضمان الأسماء) ═══
fetchXtreamApi("get_live_categories", null, object : XtreamCallback {override fun onSuccess(res: String?) { parseXtreamCategories(res, xtLiveCats); fetchXtreamApi("get_live_streams", null, object : XtreamCallback {override fun onSuccess(res2: String?) { parseXtreamLiveStreams(res2); runOnUiThread({ -> try { var cnt116: Int = 0; synchronized (live) { for (l in catalogueSnapshot136(live).values) cnt116 += l.size }; showLoading(false); try { saveSmartCache() } catch (eSC30: Exception) {}; loadedThisSession = true; setModeAfterLoad(); } catch (eD30: Exception) {} }); }; public override fun onError(err: String?){ runOnUiThread({ -> try { showLoading(false) } catch (eS30: Exception) {} }); } }); }; public override fun onError(err: String?){ runOnUiThread({ -> try { showLoading(false) } catch (eS31: Exception) {} }); } })
fetchXtreamApi("get_vod_categories", null, object : XtreamCallback {override fun onSuccess(res: String?) { parseXtreamCategories(res, xtVodCats); fetchXtreamApi("get_vod_streams", null, object : XtreamCallback {override fun onSuccess(res2: String?) { parseXtreamVodStreams(res2); vodReady116 = true; try { saveSmartCache() } catch (eSC31: Exception) {}; runOnUiThread({ -> try { if (currentMode.equals("movie")) renderGallery(currentPid) } catch (eR30: Exception) {} }); }; public override fun onError(err: String?){} }); }; public override fun onError(err: String?){} })
fetchXtreamApi("get_series_categories", null, object : XtreamCallback {override fun onSuccess(res: String?) { parseXtreamCategories(res, xtSeriesCats); fetchXtreamApi("get_series", null, object : XtreamCallback {override fun onSuccess(res2: String?) { parseXtreamSeriesList(res2); seriesReady116 = true; try { saveSmartCache() } catch (eSC32: Exception) {}; runOnUiThread({ -> try { if (currentMode.equals("series")) renderGallery(currentPid) } catch (eR31: Exception) {} }); }; public override fun onError(err: String?){} }); }; public override fun onError(err: String?){} })
}

// Reads one channel/movie object at a time; closes and deletes the spool even on failure.
internal fun MainActivity.catalogueElements135(json: String?): Sequence<com.google.gson.JsonElement> = CatalogueJson135.elements(json)

internal fun MainActivity.parseXtreamCategories(json: String?, map: MutableMap<String, String>) { try { val arr = catalogueElements135(json); for (el in arr) { var obj: JsonObject = el.getAsJsonObject(); var id: String = (if (obj.has(      "category_id"      )) obj.get(      "category_id"      ).getAsString() else     ""    ); var name: String = (if (obj.has(      "category_name"      )) obj.get(      "category_name"      ).getAsString() else     ""    ); if (!id!!.isEmpty() && !name!!.isEmpty()) map.put(id, name); } } catch (e: Exception) {} }

internal fun MainActivity.parseXtreamLiveStreams(json: String?) { try { val arr = catalogueElements135(json); var encUser: String = Uri.encode(xtreamUsername); var encPass: String = Uri.encode(xtreamPassword); for (el in arr) { var item: JsonObject = el.getAsJsonObject(); if (!item.has(      "stream_id"      )) continue; var ch: Ch = Ch(); ch.n =(if (item.has(      "name"      )) item.get(      "name"      ).getAsString() else     "Unknown"    ); var catId: String = (if (item.has(      "category_id"      )) item.get(      "category_id"      ).getAsString() else     ""    ); ch.g = xtLiveCats.getOrDefault(catId,       "عام"      ); ch.l =(if (item.has(      "stream_icon"      )) item.get(      "stream_icon"      ).getAsString() else     ""    ); ch.id = item.get(      "stream_id"      ).getAsString(); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; var ext: String = (if (item.has(      "container_extension"      )) item.get(      "container_extension"      ).getAsString() else     "ts"    ); ch.u = xtreamHost +       "/live/"       + encUser +       "/"       + encPass +       "/"       + ch.id +       "."       + ext; ch.streamType =       "live"      ; synchronized (database) { database.add(ch); }; synchronized (live) { live.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); } } } catch (e: Exception) {} }

internal fun MainActivity.parseXtreamVodStreams(json: String?) { try { val seen145 = HashSet<String>(); synchronized (movie) { for ((group145, items145) in movie) synchronized(items145) { for (item145 in items145) seen145.add(group145 + "\u0000" + item145.id) } }; val arr = catalogueElements135(json); var encUser: String = Uri.encode(xtreamUsername); var encPass: String = Uri.encode(xtreamPassword); for (el in arr) { var item: JsonObject = el.getAsJsonObject(); if (!item.has(      "stream_id"      )) continue; var ch: Ch = Ch(); ch.n =(if (item.has(      "name"      )) item.get(      "name"      ).getAsString() else     "Unknown"    ); var catId: String = (if (item.has(      "category_id"      )) item.get(      "category_id"      ).getAsString() else     ""    ); ch.g = xtVodCats.getOrDefault(catId,       "عام"      ); ch.l =(if (item.has(      "stream_icon"      )) item.get(      "stream_icon"      ).getAsString() else     ""    ); ch.id = item.get(      "stream_id"      ).getAsString(); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; var ext: String = (if (item.has(      "container_extension"      )) item.get(      "container_extension"      ).getAsString() else     "mp4"    ); ch.u = xtreamHost +       "/movie/"       + encUser +       "/"       + encPass +       "/"       + ch.id +       "."       + ext; ch.streamType =       "movie"      ; val dupM = !seen145.add(ch.g + "\u0000" + ch.id); if (!dupM) { synchronized (database) { database.add(ch); }; synchronized (movie) { movie.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); } } } } catch (e: Exception) {} }

internal fun MainActivity.parseXtreamSeriesList(json: String?) { try { val seen145 = HashSet<String>(); synchronized (series) { for ((group145, items145) in series) synchronized(items145) { for (item145 in items145) seen145.add(group145 + "\u0000" + item145.id) } }; val arr = catalogueElements135(json); for (el in arr) { var item: JsonObject = el.getAsJsonObject(); if (!item.has(      "series_id"      )) continue; var ch: Ch = Ch(); ch.n =(if (item.has(      "name"      )) item.get(      "name"      ).getAsString() else     "Unknown"    ); var catId: String = (if (item.has(      "category_id"      )) item.get(      "category_id"      ).getAsString() else     ""    ); ch.g = xtSeriesCats.getOrDefault(catId,       "مسلسلات"      ); ch.l =(if (item.has(      "cover"      )) item.get(      "cover"      ).getAsString() else     ""    ); ch.id =       "xseries_"       + item.get(      "series_id"      ).getAsString(); ch.pid =       "root"      ; ch.isF =       "1"      ; ch.streamType =       "series"      ; ch.streamId = item.get(      "series_id"      ).getAsString(); ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; val dupS2 = !seen145.add(ch.g + "\u0000" + ch.id); if (!dupS2) { synchronized (database) { database.add(ch); }; synchronized (series) { series.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); } } } } catch (e: Exception) {} }

internal fun MainActivity.fetchXtreamSeriesInfo(apiBase: String, username: String, password: String, seriesId: String, parentId: String, genreName: String, coverImage: String) { if (seriesId == null || seriesId.isEmpty()) return; startCatLoading(      "📺 جاري تحميل الحلقات..."      ); var params: MutableMap<String, String> = HashMap(); params.put(      "series_id"      , seriesId); fetchXtreamApi(      "get_series_info"      , params, object : XtreamCallback {override fun onSuccess(response: String?) { try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); if (obj.has(      "episodes"      )) { var episodesObj: JsonObject = obj.getAsJsonObject(      "episodes"      ); var encUser: String = Uri.encode(xtreamUsername); var encPass: String = Uri.encode(xtreamPassword); for (seasonKey in episodesObj.keySet()) { var seasonEl: JsonElement = episodesObj.get(seasonKey); if (!seasonEl.isJsonArray()) continue; var seasonFolder: Ch = findOrCreateXtreamSeasonFolder(seriesId, parentId, genreName, coverImage, seasonKey,       "الموسم "       + seasonKey); var eps: JsonArray = seasonEl.getAsJsonArray(); for (i in 0 until eps.size()) { var ep: JsonObject = eps.get(i).getAsJsonObject(); var epId: String = (if (ep.has(      "id"      )) ep.get(      "id"      ).getAsString() else ((if (ep.has(      "episode_id"      )) ep.get(      "episode_id"      ).getAsString() else     ""    ))); if (epId.isEmpty()) continue; var title: String = (if (ep.has(      "title"      )) ep.get(      "title"      ).getAsString() else     "الحلقة "       + (i + 1)); var ext: String = (if (ep.has(      "container_extension"      )) ep.get(      "container_extension"      ).getAsString() else     "mp4"    ); var itemId: String =  "ep_"       + seriesId +       "_"       + seasonKey +       "_"       + epId; if (findChById(itemId) != null) continue; var e: Ch = Ch(); e.n = title; e.u = xtreamHost +       "/series/"       + encUser +       "/"       + encPass +       "/"       + epId +       "."       + ext; e.g = genreName; e.l = coverImage; e.id = itemId; e.pid = seasonFolder.id; e.isF =       "0"      ; e.streamType =       "episode"      ; e.movieId = seriesId; e.seasonId = seasonKey; e.order = database.size; if (isKidsMode && isAdultContent(e)) continue; synchronized (database) { database.add(e); } } } } } catch (e: Exception) {}; runOnUiThread({ ->  showLoading(false); if (currentMode.equals(      "series"      )) renderGallery(currentPid); }); }; public override fun onError(error: String?){ runOnUiThread({ ->  showLoading(false); }); } }); }

internal fun MainActivity.findOrCreateXtreamSeasonFolder(seriesId: String, parentId: String, genre: String, cover: String, seasonKey: String, seasonName: String): Ch { var genre: String = genre; var cover: String = cover; var seasonName: String = seasonName; if (genre == null || genre.isEmpty()) genre =       "عام"      ; if (cover == null) cover =       ""      ; if (seasonName == null || seasonName.isEmpty()) seasonName =       "موسم "       + seasonKey; var folderId: String =  "xseason_"       + seriesId +       "_"       + seasonKey; var existing: Ch? = findChById(folderId); if (existing != null) return existing; var s: Ch = Ch(); s.n = seasonName; s.u =       ""      ; s.g = genre; s.l = cover; s.id = folderId; s.pid = parentId; s.isF =       "1"      ; s.streamType =       "season"      ; s.streamId = seasonKey; s.movieId = seriesId; s.seasonId = seasonKey; s.order = database.size; synchronized (database) { database.add(s); }; return s; }
