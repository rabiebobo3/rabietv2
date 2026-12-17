package com.rabie.tv2.features.sources.xtream

import com.rabie.tv2.features.sources.binding.MainXtreamScope191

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
import com.google.gson.JsonElement;
import com.rabie.tv2.core.contracts.XtreamCallback191;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.catalogue.XtreamCatalogueLoadPort
import com.rabie.tv2.domain.catalogue.XtreamCatalogueLoader
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.servers.MainFailover.*

// ═══════════════════════════════════════════════════════════════════
// MainXtream.kt — سيرفرات Xtream Codes
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainXtreamScope191.configureXtream(host: String, username: String, password: String) =
    xtreamSessionState191.configure191(host, username, password)

internal fun MainXtreamScope191.fetchXtreamApi(action: String?, params: MutableMap<String, String>?, callback: XtreamCallback191) {
    val isCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
    xtreamRequestPort191().fetch(
        session = xtreamSessionState191,
        ttlMillis = XTREAM_CACHE_TTL, online = { isNetworkAvailable() },
        nowMillis = { System.currentTimeMillis() }, valid = isCurrent,
        encode = { Uri.encode(it) }, action = action, params = params,
        onSuccess = { callback.onSuccess(it) }, onError = { callback.onError(it) }
    )
}

internal fun MainXtreamScope191.fetchXtreamData(serverUrl: String, username: String, password: String) {
    val sourceIsCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
    com.rabie.tv2.domain.sources.XtreamLoginCoordinator191(
        object : com.rabie.tv2.domain.sources.XtreamLoginPort191 {
            override fun online() = isNetworkAvailable()
            override fun offline() {
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this@fetchXtreamData, "⚠️ لا يوجد إنترنت", Toast.LENGTH_SHORT).show()
                }
            }
            override fun showLoading() = showLoading(true)
            override fun clearDebug() { navigationState191.debugLog.setLength(0) }
            override fun configure() = configureXtream(serverUrl, username, password)
            override fun credentialsReady() = xtreamSessionState191.xtreamHost.isNotEmpty() &&
                xtreamSessionState191.xtreamUsername.isNotEmpty() && xtreamSessionState191.xtreamPassword.isNotEmpty()
            override fun missingCredentials() {
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this@fetchXtreamData, "❌ بيانات Xtream ناقصة", Toast.LENGTH_SHORT).show()
                }
            }
            override fun requestUserInfo(success: () -> Unit, error: (String?) -> Unit) {
                fetchXtreamApi("get_user_info", null, object : XtreamCallback191 {
                    override fun onSuccess(response: String?) = success()
                    override fun onError(message: String?) = error(message)
                })
            }
            override fun isCurrent() = sourceIsCurrent()
            override fun loadCatalogue() = loadAllXtreamContent()
            override fun failed(error: String?) {
                runOnUiThread {
                    if (!sourceIsCurrent()) return@runOnUiThread
                    showLoading(false)
                    Toast.makeText(this@fetchXtreamData, "❌ خطأ: " + error, Toast.LENGTH_LONG).show()
                    failoverNext("خطأ اتصال Xtream")
                }
            }
        }
    ).start()
}

internal fun MainXtreamScope191.loadAllXtreamContent() {
    val isCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
    val port = object : com.rabie.tv2.domain.catalogue.XtreamCatalogueLoadPort {
        override fun begin() {
            playbackResources191.vodReady116 = false; playbackResources191.seriesReady116 = false
            runOnUiThread { try { if (isCurrent()) startCatLoading("جاري تحميل القنوات...") } catch (_: Exception) {} }
        }
        override fun fetch(action: String, success: (String?) -> Unit, error: (String?) -> Unit) {
            fetchXtreamApi(action, null, object : XtreamCallback191 {
                override fun onSuccess(response: String?) = success(response)
                override fun onError(message: String?) = error(message)
            })
        }
        override fun categories(kind: String, response: String?) {
            xtreamCataloguePort191().categoryResponse(
                kind, response, xtreamSessionState191, catalogueStore191,
                catalogueReplySource191, { !navigationState191.isKidsMode || !isAdultContent(it) }
            )
        }
        override fun entries(kind: String, response: String?) {
            xtreamCataloguePort191().entryResponse(
                kind, response, xtreamSessionState191, catalogueStore191,
                catalogueReplySource191, { !navigationState191.isKidsMode || !isAdultContent(it) }
            )
        }
        override fun ready(kind: String) {
            com.rabie.tv2.domain.catalogue.XtreamCatalogueLoader.complete191(
                kind,
                liveReady = { runOnUiThread {
                    if (!isCurrent()) return@runOnUiThread
                    try {
                        var count = 0
                        synchronized(catalogueStore191.live) { for (items in catalogueSnapshot136(catalogueStore191.live).values) count += items.size }
                        showLoading(false)
                        try { saveSmartCache() } catch (_: Exception) {}
                        navigationState191.loadedThisSession = count > 0
                        serverVerification191.verified = count > 0; serverVerification191.lastAttemptAt = System.currentTimeMillis()
                        if (catalogueRefreshState191.active) finishRefresh151(count > 0) else setModeAfterLoad()
                    } catch (_: Exception) {}
                 } },
                markReady = { completed ->
                    if (completed == "movie") playbackResources191.vodReady116 = true else playbackResources191.seriesReady116 = true
                },
                save = { saveSmartCache() },
                scheduleRender = { completed ->
                    runOnUiThread { try { if (isCurrent() && catalogueScreenState.mode == completed) renderGallery(catalogueScreenState.parentId) } catch (_: Exception) {} }
                }
            )
        }
        override fun liveFailed() {
            runOnUiThread { if (isCurrent()) { if (catalogueRefreshState191.active) finishRefresh151(false) else showLoading(false) } }
        }
    }
    com.rabie.tv2.domain.catalogue.XtreamCatalogueLoader(port, isCurrent).start(liveFirst = true)
}

// Reads one channel/movie object at a time; closes and deletes the spool even on failure.
internal fun MainXtreamScope191.fetchXtreamSeriesInfo(apiBase: String, username: String, password: String, seriesId: String, parentId: String, genreName: String, coverImage: String) {
    val current = sourceActivationLease(sourceRuntime191.activeServerId)
    lateinit var coordinator: com.rabie.tv2.domain.catalogue.XtreamSeriesInfoCoordinator191
    coordinator = com.rabie.tv2.domain.catalogue.XtreamSeriesInfoCoordinator191(
        object : com.rabie.tv2.domain.catalogue.XtreamSeriesInfoPort191 {
            override fun showLoading() = startCatLoading("📺 جاري تحميل الحلقات...")
            override fun request(seriesId: String, success: (String?) -> Unit, error: (String?) -> Unit) {
                val params: MutableMap<String, String> = HashMap()
                params["series_id"] = seriesId
                fetchXtreamApi("get_series_info", params, object : XtreamCallback191 {
                    override fun onSuccess(response: String?) = success(response)
                    override fun onError(message: String?) = error(message)
                })
            }
            override fun isCurrent() = current()
            override fun importEpisodes(response: String?) {
                xtreamEpisodePort191().readEpisodes(
                    response, xtreamSessionState191, seriesId, genreName, coverImage, { Uri.encode(it) },
                    seasonFolderId = { key -> findOrCreateXtreamSeasonFolder(
                        seriesId, parentId, genreName, coverImage, key, "الموسم " + key).id },
                    exists = { findChById(it) != null }, nextOrder = { catalogueStore191.database.size },
                    allow = { !navigationState191.isKidsMode || !isAdultContent(it) },
                    emit = { channel -> synchronized(catalogueStore191.database) { catalogueStore191.database.add(channel) } }
                )
            }
            override fun completed() {
                runOnUiThread {
                    if (!coordinator.isCurrent()) return@runOnUiThread
                    showLoading(false)
                    if (catalogueScreenState.mode.equals("series")) renderGallery(catalogueScreenState.parentId)
                }
            }
            override fun failed(error: String?) {
                runOnUiThread { if (coordinator.isCurrent()) showLoading(false) }
            }
        }
    )
    coordinator.load(seriesId)
}

internal fun MainXtreamScope191.findOrCreateXtreamSeasonFolder(seriesId: String, parentId: String, genre: String, cover: String, seasonKey: String, seasonName: String): Ch { var genre: String = genre; var cover: String = cover; var seasonName: String = seasonName; if (genre == null || genre.isEmpty()) genre =       "عام"      ; if (cover == null) cover =       ""      ; if (seasonName == null || seasonName.isEmpty()) seasonName =       "موسم "       + seasonKey; var folderId: String =  "xseason_"       + seriesId +       "_"       + seasonKey; var existing: Ch? = findChById(folderId); if (existing != null) return existing; var s: Ch = Ch(); s.n = seasonName; s.u =       ""      ; s.g = genre; s.l = cover; s.id = folderId; s.pid = parentId; s.isF =       "1"      ; s.streamType =       "season"      ; s.streamId = seasonKey; s.movieId = seriesId; s.seasonId = seasonKey; s.order = catalogueStore191.database.size; synchronized (catalogueStore191.database) { catalogueStore191.database.add(s); }; return s; }
