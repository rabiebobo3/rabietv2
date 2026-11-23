package com.rabie.tv2
import android.content.Context.MODE_PRIVATE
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
// MainRefresh.kt — تحديث بيانات السيرفر وحفظ/استعادة سياق التصفح (إصلاح v156/v151)
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.setModeAfterLoad() { if (refreshActive151) return; try { cleanAllNames() } catch (eC0: Exception) {}; 
try { exportHomeSummary(); } catch (e: Exception) {}
// تحديث صامت: البيانات تجدد بالخلفية دون إعادة رسم — فوكسك يبقى مكانه
var m: String? = null
if (pendingHomeMode != null && !pendingHomeMode.isEmpty()) m = pendingHomeMode;
else if (currentMode != null && !currentMode.isEmpty()) m = currentMode; // لا قفز للقنوات: ثبّت الوضع الحالي
else m =       "live"      ;
if (m !in listOf("live", "movie", "series", "fav", "history")) m = "live";
pendingHomeMode =       ""      ;
rebuildPending = true;
try { setMode(m); } catch (e: Exception) { try { setMode(      "live"      ); } catch (e: Exception) {} }
}

internal fun MainActivity.traceRefresh156(event: String) {
    try {
        val p156 = getSharedPreferences("refresh_diagnostics156", MODE_PRIVATE)
        val lines156 = (p156.getString("events", "") ?: "").lines().filter { it.isNotBlank() }.takeLast(19)
        p156.edit().putString("events", (lines156 + (System.currentTimeMillis().toString() + " " + event)).joinToString("\n")).apply()
    } catch (_: Exception) {}
}

internal fun MainActivity.captureRefreshView156() {
    val first156 = (rvI.layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition() ?: 0
    val group156 = currentFocus?.let { rvOf(it) == rvG } ?: false
    refreshView156 = RefreshView156(currentMode, currentCat, currentPid, historyStack.toList(), first156.coerceAtLeast(0), group156)
    traceRefresh156("begin_" + currentMode)
    rootNavigationDialog154?.dismiss()
}

internal fun MainActivity.restoreRefreshView156() {
    val view156 = refreshView156
    refreshView156 = null
    if (view156 == null) { setModeAfterLoad(); return }
    refreshSettling156 = true
    try {
        currentMode = view156.mode
        if (view156.category.isNotEmpty()) settingsPref.edit().putString("last_group_" + view156.mode, view156.category).apply()
        setModeAfterLoad()
        if (currentCat == view156.category && view156.pid != "root" && databaseSnapshot136().any { it.pid == view156.pid && it.g == view156.category }) {
            historyStack.clear(); historyStack.addAll(view156.parents)
            renderGallery(view156.pid)
        }
        rvI.postDelayed({
            if (!isFinishing && !isDestroyed && !refreshActive151 && currentMode == view156.mode && currentCat == view156.category) {
                if (view156.focusedGroup) rvG.requestFocus()
                else if (currentItems.isNotEmpty()) {
                    val pos156 = view156.firstItem.coerceAtMost(currentItems.size - 1)
                    rvI.scrollToPosition(pos156)
                    rvI.post { rvI.findViewHolderForAdapterPosition(pos156)?.itemView?.requestFocus() }
                }
            }
        }, 240)
        traceRefresh156("restored_" + currentMode)
    } catch (_: Exception) {
        showLoading(false)
        traceRefresh156("restore_failed_stayed")
        Toast.makeText(this, "اكتمل طلب التحديث؛ تعذّر استعادة موضع القائمة", Toast.LENGTH_LONG).show()
    } finally { refreshSettling156 = false }
}

internal fun <K,V> MainActivity.snapshotMap151(map:MutableMap<K,V>):()->Unit {
    val copy=synchronized(map){LinkedHashMap(map)}
    return { synchronized(map){map.clear();map.putAll(copy)} }
}

internal fun MainActivity.installRefreshListener151(){
    requestQueue.addRequestFinishedListener<Any>{request->
        if(refreshActive151 && refreshProviderStarted151 && !request.isCanceled){
            val uri=Uri.parse(request.url);val action=uri.getQueryParameter("action")?:""
            val type=uri.getQueryParameter("type")?:""
            val part=when(action){
                "get_live_streams","get_all_channels"->"live"
                "get_vod_streams"->"movie"
                "get_series"->"series"
                "get_categories"->if(type=="vod")"movie" else if(type=="series")"series" else ""
                else->""
            }
            if(part.isNotEmpty()){
                if(!request.hasHadResponseDelivered())finishRefresh151(false)
                else {refreshDone151.add(part);if(refreshDone151.containsAll(refreshExpected151))finishRefresh151(database.isNotEmpty())}
            }
        }
    }
}

internal fun MainActivity.finishRefresh151(success:Boolean){
    if(!refreshActive151)return
    val same=refreshServer151==activeServerId
    refreshActive151=false;refreshProviderStarted151=false;refreshGeneration151++
    val rollback=refreshRollback151;refreshRollback151=null
    if(!same){refreshView156=null;return}
    traceRefresh156(if(success) "network_success" else "network_failed_rollback")
    if(success){loadedThisSession=true;watchdogArmed=false;saveSmartCache();restoreRefreshView156();Toast.makeText(this,"✓ تم جلب القائمة من السيرفر وتحديث الكاش",Toast.LENGTH_LONG).show()}
    else {
        requestQueue.cancelAll(REQUEST_TAG);m3uLoad135.incrementAndGet()
        rollback?.invoke();loadedThisSession=database.isNotEmpty();watchdogArmed=false
        showLoading(false);restoreRefreshView156()
        Toast.makeText(this,"تعذر إكمال تحديث السيرفر؛ احتُفظ بالقائمة السابقة",Toast.LENGTH_LONG).show()
    }
}

internal fun MainActivity.refreshPanelThenLoad151(server:Server,generation:Int){
    val assigned=(settingsPref.getString("assigned_ids","")?:"").split(",").map{it.trim()}
    val synthetic=server.id.startsWith("fb_")
    val remoteId=if(synthetic)getSharedPreferences("fb_session",MODE_PRIVATE).getString("fb_server_id","")?:"" else server.id
    fun valid()=refreshActive151 && generation==refreshGeneration151 && activeServerId==refreshServer151 && !isFinishing
    fun load(s:Server){
        if(!valid())return
        refreshExpected151.clear();refreshDone151.clear()
        if(s.type==getString(R.string.server_mac) || s.type==getString(R.string.server_xtream))refreshExpected151.addAll(listOf("live","movie","series"))else refreshExpected151.add("playlist")
        val list=getServersList();val index=list.indexOfFirst{it.id==s.id}
        if(index>=0)list[index]=s else list.add(s)
        saveServersList(list)
        skipSmartCacheOnce=true;forceReload=true;loadedThisSession=false;failoverSilent=false
        clearLinkCache();refreshProviderStarted151=true;loadData()
    }
    if(remoteId.isBlank() || (!synthetic && !assigned.contains(server.id))){load(server);return}
    Thread {
        try {
            fun fetch(id:String):org.json.JSONObject? {
                val path=java.net.URLEncoder.encode(id,"UTF-8")
                val connection=java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/servers/"+path+".json").openConnection() as java.net.HttpURLConnection
                try{
                    connection.connectTimeout=10000;connection.readTimeout=12000;connection.useCaches=false;connection.setRequestProperty("Cache-Control","no-cache")
                    if(connection.responseCode!=200)throw java.io.IOException("Panel HTTP error")
                    val text=connection.inputStream.bufferedReader().use{val buffer=CharArray(65537);var size=0;while(size<buffer.size){val n=it.read(buffer,size,buffer.size-size);if(n<0)break;size+=n};if(size>65536)throw java.io.IOException("Panel response too large");String(buffer,0,size)}
                    return if(text.trim()=="null")null else org.json.JSONObject(text)
                }finally{connection.disconnect()}
            }
            val json=fetch(remoteId)?:if(remoteId.matches(Regex("\\d+")))fetch("server"+remoteId)else null
            if(json==null)throw java.io.IOException("Panel server missing")
            val s=Server();s.id=server.id;s.isActive="1";s.name=json.optString("name",server.name)
            s.url=json.optString("url","").ifBlank{json.optString("portal","")}
            s.username=json.optString("username","");s.password=json.optString("password","");s.mac=json.optString("mac","")
            s.type=when(json.optString("type","xtream").lowercase()){"mac"->getString(R.string.server_mac);"m3u"->getString(R.string.server_m3u);"xtream"->getString(R.string.server_xtream);else->throw java.io.IOException("Unsupported panel server")}
            if(s.url.isBlank())throw java.io.IOException("Empty panel server")
            runOnUiThread{if(valid())load(s)}
        }catch(e:Exception){runOnUiThread{if(valid())finishRefresh151(false)}}
    }.start()
}

internal fun MainActivity.refreshFromHome151(network:Boolean){
    if(refreshActive151){Toast.makeText(this,"جلب القائمة من السيرفر جارٍ بالفعل",Toast.LENGTH_SHORT).show();return}
    if(!network){
        captureRefreshView156()
        val ok=loadSmartCache()
        if(ok){loadedThisSession=true;restoreRefreshView156();Toast.makeText(this,"✓ تم تحميل الكاش؛ اضغط تحديث مرة ثانية للجلب من السيرفر",Toast.LENGTH_LONG).show()}
        else {restoreRefreshView156();Toast.makeText(this,"لا يوجد كاش صالح؛ اضغط تحديث مرة ثانية للجلب من السيرفر",Toast.LENGTH_LONG).show()}
        return
    }
    if(!isNetworkAvailable()){Toast.makeText(this,"لا يوجد إنترنت؛ احتُفظ بالقائمة السابقة",Toast.LENGTH_LONG).show();return}
    captureRefreshView156()
    requestQueue.cancelAll(REQUEST_TAG);m3uLoad135.incrementAndGet()
    if(database.isEmpty())loadSmartCache() // rollback snapshot on a cold-start second press
    val oldServers=getServersList()
    val oldToken=stalkerToken;val oldCookie=stalkerCookie;val oldBase=stalkerBasePath;val oldMac=stalkerMac;val oldHeaders=HashMap(stalkerHeaders)
    val oldXtHost=xtreamHost;val oldXtUser=xtreamUsername;val oldXtPass=xtreamPassword
    val oldDatabase=databaseSnapshot136()
    val oldLive=catalogueSnapshot136(live);val oldMovie=catalogueSnapshot136(movie);val oldSeries=catalogueSnapshot136(series)
    val restores=listOf(snapshotMap151(m3uSeriesFolders),snapshotMap151(m3uSeasonFolders),snapshotMap151(stalkerGenres),snapshotMap151(stalkerMovieCategories),snapshotMap151(stalkerSeriesCategories),snapshotMap151(xtLiveCats),snapshotMap151(xtVodCats),snapshotMap151(xtSeriesCats),snapshotMap151(xtreamCache),snapshotMap151(xtreamCacheTime))
    refreshRollback151={
        synchronized(database){database.clear();database.addAll(oldDatabase)}
        synchronized(live){live.clear();for((k,v)in oldLive)live[k]=ArrayList(v)}
        synchronized(movie){movie.clear();for((k,v)in oldMovie)movie[k]=ArrayList(v)}
        synchronized(series){series.clear();for((k,v)in oldSeries)series[k]=ArrayList(v)}
        restores.forEach{it()};saveServersList(oldServers)
        stalkerToken=oldToken;stalkerCookie=oldCookie;stalkerBasePath=oldBase;stalkerMac=oldMac;stalkerHeaders.clear();stalkerHeaders.putAll(oldHeaders)
        xtreamHost=oldXtHost;xtreamUsername=oldXtUser;xtreamPassword=oldXtPass
    }
    refreshServer151=activeServerId;refreshActive151=true;refreshProviderStarted151=false
    val generation=++refreshGeneration151
    refreshExpected151.clear();refreshDone151.clear()
    val server=getServersList().firstOrNull{it.id==activeServerId}
    if(server==null){finishRefresh151(false);return}
    Toast.makeText(this,"تحديث إعداد السيرفر من اللوحة ثم جلب القائمة من البداية",Toast.LENGTH_LONG).show()
    refreshPanelThenLoad151(server,generation)
    handler.postDelayed({if(refreshActive151 && generation==refreshGeneration151)finishRefresh151(false)},90000)
}
