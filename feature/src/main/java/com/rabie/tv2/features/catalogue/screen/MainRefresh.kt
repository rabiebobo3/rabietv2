package com.rabie.tv2.features.catalogue.screen

import com.rabie.tv2.R

import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191

import android.content.Context.MODE_PRIVATE;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.core.common.ui.rvOf

import com.rabie.tv2.core.settings.SettingsFeatureAccess191
// ═══════════════════════════════════════════════════════════════════
// MainRefresh.kt — تحديث بيانات السيرفر وحفظ/استعادة سياق التصفح (إصلاح v156/v151)
// (دوال امتداد على نطاقات ربط الكتالوج؛ لا تعتمد على Activity مباشرة)
// ═══════════════════════════════════════════════════════════════════

internal fun MainRefreshScope191.setModeAfterLoad() { if (catalogueRefreshState191.active) return; try { cleanAllNames() } catch (eC0: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eC0) };
try { exportHomeSummary(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
// تحديث صامت: البيانات تجدد بالخلفية دون إعادة رسم — فوكسك يبقى مكانه
var m: String? = null
if (navigationState191.pendingHomeMode != null && !navigationState191.pendingHomeMode.isEmpty()) m = navigationState191.pendingHomeMode;
else if (catalogueScreenState.mode != null && !catalogueScreenState.mode.isEmpty()) m = catalogueScreenState.mode; // لا قفز للقنوات: ثبّت الوضع الحالي
else m =       "live"      ;
if (m !in listOf("live", "movie", "series", "fav", "history")) m = "live";
navigationState191.pendingHomeMode =       ""      ;
navigationState191.rebuildPending = true;
try { setMode(m); } catch (e: Exception) { try { setMode(      "live"      ); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
}

internal fun MainRefreshScope191.traceRefresh156(event: String) {
    try {
        val p156 = getSharedPreferences("refresh_diagnostics156", MODE_PRIVATE)
        val lines156 = (p156.getString("events", "") ?: "").lines().filter { it.isNotBlank() }.takeLast(19)
        p156.edit().putString("events", (lines156 + (System.currentTimeMillis().toString() + " " + event)).joinToString("\n")).apply()
    } catch (_: Exception) {}
}

internal fun MainRefreshScope191.captureRefreshView156() {
    val first156 = (screenViews191.rvI.layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition() ?: 0
    val group156 = currentFocus?.let { rvOf(it) == screenViews191.rvG } ?: false
    screenViews191.refreshView156 = RefreshView156(catalogueScreenState.mode, catalogueScreenState.category, catalogueScreenState.parentId, catalogueScreenState.history.toList(), first156.coerceAtLeast(0), group156)
    traceRefresh156("begin_" + catalogueScreenState.mode)
    navigationDialogs191.dismissRoot()
}

internal fun MainRefreshScope191.restoreRefreshView156() {
    val view156 = screenViews191.refreshView156
    screenViews191.refreshView156 = null
    if (view156 == null) { setModeAfterLoad(); return }
    navigationState191.refreshSettling156 = true
    try {
        catalogueScreenState.mode = view156.mode
        if (view156.category.isNotEmpty()) com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "last_group_" + view156.mode, com.rabie.tv2.domain.settings.SettingValue191.Text(view156.category))
        setModeAfterLoad()
        if (catalogueScreenState.category == view156.category && view156.pid != "root" && databaseSnapshot136().any { it.pid == view156.pid && it.g == view156.category }) {
            catalogueScreenState.history.clear(); catalogueScreenState.history.addAll(view156.parents)
            renderGallery(view156.pid)
        }
        screenViews191.rvI.postDelayed({
            if (!isFinishing && !isDestroyed && !catalogueRefreshState191.active && catalogueScreenState.mode == view156.mode && catalogueScreenState.category == view156.category) {
                if (view156.focusedGroup) screenViews191.rvG.requestFocus()
                else if (catalogueScreenState.items.isNotEmpty()) {
                    val pos156 = view156.firstItem.coerceAtMost(catalogueScreenState.items.size - 1)
                    screenViews191.rvI.scrollToPosition(pos156)
                    screenViews191.rvI.post { screenViews191.rvI.findViewHolderForAdapterPosition(pos156)?.itemView?.requestFocus() }
                }
            }
        }, 240)
        traceRefresh156("restored_" + catalogueScreenState.mode)
    } catch (_: Exception) {
        showLoading(false)
        traceRefresh156("restore_failed_stayed")
        Toast.makeText(this, "اكتمل طلب التحديث؛ تعذّر استعادة موضع القائمة", Toast.LENGTH_LONG).show()
    } finally { navigationState191.refreshSettling156 = false }
}

internal fun MainRefreshScope191.installRefreshListener151(){
    sourceRequests191.requestQueue.addRequestFinishedListener<Any>{request->
        if(catalogueRefreshState191.active && catalogueRefreshState191.providerStarted && !request.isCanceled){
            if (isStalkerServer() && (!stalkerSessionState.catalogueHealthy || stalkerSessionState.cataloguePartial)) { finishRefresh151(false); return@addRequestFinishedListener }
            val uri=Uri.parse(request.url);val action=uri.getQueryParameter("action")?:""
            if (getServersList().firstOrNull { it.id == sourceRuntime191.activeServerId }?.type == getString(R.string.server_xtream)) return@addRequestFinishedListener
            val type=uri.getQueryParameter("type")?:""
            val part=when(action){
                "get_live_streams","get_all_channels"->"live"
                "get_vod_streams"->"movie"
                "get_series"->"series"
                "get_categories"->if(type=="vod")"movie" else if(type=="series")"series" else ""
                else->""
            }
            catalogueRefreshState191.recordPart191(part,
                delivered = { request.hasHadResponseDelivered() },
                hasDatabase = { catalogueStore191.database.isNotEmpty() }, finish = { finishRefresh151(it) })
        }
    }
}

internal fun MainRefreshScope191.finishRefresh151(success:Boolean) {
    catalogueRefreshState191.finish191(
        success, activeServer = { sourceRuntime191.activeServerId }, clearView = { screenViews191.refreshView156 = null },
        trace = { traceRefresh156(it) },
        succeeded = {
            navigationState191.loadedThisSession=true;smartPlayback191.watchdogArmed=false;saveSmartCache();restoreRefreshView156()
            Toast.makeText(this,"✓ تم جلب القائمة من السيرفر وتحديث الكاش",Toast.LENGTH_LONG).show()
        },
        failed = { rollback ->
            cancelSourceRequests()
            rollback?.invoke();navigationState191.loadedThisSession=catalogueStore191.database.isNotEmpty();smartPlayback191.watchdogArmed=false
            showLoading(false);restoreRefreshView156()
            Toast.makeText(this,"تعذر إكمال تحديث السيرفر؛ احتُفظ بالقائمة السابقة",Toast.LENGTH_LONG).show()
        }
    )
}

internal fun MainRefreshScope191.refreshPanelThenLoad151(server:Server,generation:Int){
    val assigned=(SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "assigned_ids", "")).split(",").map{it.trim()}
    val synthetic=server.id.startsWith("fb_")
    fun valid()=catalogueRefreshState191.valid191(generation, { sourceRuntime191.activeServerId }, { isFinishing })
    fun load(s:Server){
        if(!valid())return
        catalogueRefreshState191.expected.clear();catalogueRefreshState191.done.clear()
        if(s.type==getString(R.string.server_mac) || s.type==getString(R.string.server_xtream))catalogueRefreshState191.expected.addAll(listOf("live","movie","series"))else catalogueRefreshState191.expected.add("playlist")
        val list=getServersList();val index=list.indexOfFirst{it.id==s.id}
        if(index>=0)list[index]=s else list.add(s)
        saveServersList(list)
        playbackResources191.skipSmartCacheOnce=true;navigationState191.forceReload=true;navigationState191.loadedThisSession=false;sourceRuntime191.failover.silent=false
        clearLinkCache();catalogueRefreshState191.providerStarted=true;loadData()
    }
    if(!synthetic && !assigned.contains(server.id)){load(server);return}
    Thread {
        try {
            fun fetchNode(node:String, id:String):org.json.JSONObject? {
                val path=java.net.URLEncoder.encode(id,"UTF-8")
                val connection=java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/"+node+"/"+path+".json").openConnection() as java.net.HttpURLConnection
                try{
                    connection.connectTimeout=10000;connection.readTimeout=12000;connection.useCaches=false;connection.setRequestProperty("Cache-Control","no-cache")
                    if(connection.responseCode!=200)throw java.io.IOException("Panel HTTP error")
                    val text=connection.inputStream.bufferedReader().use{val buffer=CharArray(65537);var size=0;while(size<buffer.size){val n=it.read(buffer,size,buffer.size-size);if(n<0)break;size+=n};if(size>65536)throw java.io.IOException("Panel response too large");String(buffer,0,size)}
                    return if(text.trim()=="null")null else org.json.JSONObject(text)
                }finally{connection.disconnect()}
            }
            // Read the CURRENT account assignment, not the cached server_id from login.
            val session = getSharedPreferences("fb_session", MODE_PRIVATE)
            val user = session.getString("username", "").orEmpty().trim()
            if (user.isBlank()) throw java.io.IOException("Missing panel account")
            val account = fetchNode("users", user) ?: throw java.io.IOException("Panel account missing")
            val blocked = account.optString("blocked", "").lowercase(java.util.Locale.ROOT)
            if (blocked in setOf("true", "1")) throw java.io.IOException("Panel account blocked")
            val remoteId = account.optString("server_id", "").trim()
            if (remoteId.isBlank()) throw java.io.IOException("Panel assignment missing")
            val json=fetchNode("servers", remoteId)?:if(remoteId.matches(Regex("\\d+")))fetchNode("servers", "server"+remoteId)else null
            if(json==null)throw java.io.IOException("Panel server missing")
            val s=Server();s.id=server.id;s.isActive="1";s.name=json.optString("name",server.name)
            s.url=json.optString("url","").ifBlank{json.optString("portal","")}
            s.username=json.optString("username","");s.password=json.optString("password","");s.mac=json.optString("mac","")
            s.type=when(json.optString("type","xtream").lowercase()){"mac"->getString(R.string.server_mac);"m3u"->getString(R.string.server_m3u);"xtream"->getString(R.string.server_xtream);else->throw java.io.IOException("Unsupported panel server")}
            if(s.url.isBlank())throw java.io.IOException("Empty panel server")
            runOnUiThread{if(valid()) {
                catalogueRefreshState191.panelCommit = { session.edit().putString("fb_server_id", remoteId).apply() }
                load(s)
            }}
        }catch(e:Exception){runOnUiThread{if(valid())finishRefresh151(false)}}
    }.start()
}

internal fun MainRefreshScope191.refreshFromHome151(network:Boolean){
    if(catalogueRefreshState191.active){Toast.makeText(this,"جلب القائمة من السيرفر جارٍ بالفعل",Toast.LENGTH_SHORT).show();return}
    if(!network){
        captureRefreshView156()
        val ok=loadSmartCache()
        if(ok){navigationState191.loadedThisSession=true;restoreRefreshView156();Toast.makeText(this,"✓ تم تحميل الكاش؛ اضغط تحديث مرة ثانية للجلب من السيرفر",Toast.LENGTH_LONG).show()}
        else {restoreRefreshView156();Toast.makeText(this,"لا يوجد كاش صالح؛ اضغط تحديث مرة ثانية للجلب من السيرفر",Toast.LENGTH_LONG).show()}
        return
    }
    if(!isNetworkAvailable()){Toast.makeText(this,"لا يوجد إنترنت؛ احتُفظ بالقائمة السابقة",Toast.LENGTH_LONG).show();return}
    captureRefreshView156()
    cancelSourceRequests()
    if(catalogueStore191.database.isEmpty())loadSmartCache() // rollback snapshot on a cold-start second press
    val pageEpoch = catalogueRefreshState191.captureRollback191(
        readServers = { getServersList() }, activeServer = { sourceRuntime191.activeServerId },
        readLong = { com.rabie.tv2.core.settings.SettingsFeatureAccess191.readLong(screenPreferences191.settingsPref, it, 0L) },
        captureSession = { stalkerSessionState.captureRefreshRollback191() },
        captureXtream = { xtreamSessionState191.captureRefreshRollback191() },
        captureCatalogue = { catalogueRefreshState191.captureCatalogue191(
        database = { catalogueStore191.database }, snapshotDatabase = { databaseSnapshot136() },
        live = { catalogueStore191.live }, movie = { catalogueStore191.movie }, series = { catalogueStore191.series },
        snapshotGroups = { catalogueSnapshot136(it) },
        captureMaps = { listOf(catalogueRefreshState191.snapshotMap191(catalogueStore191.m3uSeriesFolders),catalogueRefreshState191.snapshotMap191(catalogueStore191.m3uSeasonFolders),catalogueRefreshState191.snapshotMap191(catalogueStore191.stalkerGenres),catalogueRefreshState191.snapshotMap191(catalogueStore191.stalkerMovieCategories),catalogueRefreshState191.snapshotMap191(catalogueStore191.stalkerSeriesCategories),catalogueRefreshState191.snapshotMap191(xtreamSessionState191.xtLiveCats),catalogueRefreshState191.snapshotMap191(xtreamSessionState191.xtVodCats),catalogueRefreshState191.snapshotMap191(xtreamSessionState191.xtSeriesCats),catalogueRefreshState191.snapshotMap191(xtreamSessionState191.xtreamCache),catalogueRefreshState191.snapshotMap191(xtreamSessionState191.xtreamCacheTime)) }
    ) },
        saveServers = { saveServersList(it) },
        restoreTimes = { pageKey, pageTime, indexKey, indexTime ->
            com.rabie.tv2.core.settings.SettingsFeatureAccess191.writeAll(screenPreferences191.settingsPref, mapOf(
                pageKey to com.rabie.tv2.domain.settings.SettingValue191.Counter(pageTime),
                indexKey to com.rabie.tv2.domain.settings.SettingValue191.Counter(indexTime)
            ))
        }
    )
    catalogueRefreshState191.server=sourceRuntime191.activeServerId;catalogueRefreshState191.active=true;catalogueRefreshState191.providerStarted=false
    com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, pageEpoch.first, com.rabie.tv2.domain.settings.SettingValue191.Counter(pageEpoch.second + 1L))
    val generation=++catalogueRefreshState191.generation
    catalogueRefreshState191.expected.clear();catalogueRefreshState191.done.clear()
    val server=getServersList().firstOrNull{it.id==sourceRuntime191.activeServerId}
    if(server==null){finishRefresh151(false);return}
    Toast.makeText(this,"تحديث إعداد السيرفر من اللوحة ثم جلب القائمة من البداية",Toast.LENGTH_LONG).show()
    refreshPanelThenLoad151(server,generation)
    uiTasks191.handler.postDelayed({if(catalogueRefreshState191.active && generation==catalogueRefreshState191.generation)finishRefresh151(false)},90000)
}
