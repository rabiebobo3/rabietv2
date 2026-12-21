package com.rabie.tv2.features.catalogue.screen

import com.rabie.tv2.core.common.ui.getT
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.settings.SettingValue191

import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.catalogue.SmartCacheRepository
import com.rabie.tv2.domain.catalogue.SmartCacheSnapshot
import com.rabie.tv2.features.catalogue.cache.CatalogueCachePolicy191
import com.rabie.tv2.features.main.util.*

// ═══════════════════════════════════════════════════════════════════
// MainSmartCache.kt — كاش الكتالوج وكاش الروابط
// (دوال امتداد على نطاقات ربط الكتالوج؛ لا تعتمد على Activity مباشرة)
// ═══════════════════════════════════════════════════════════════════

internal fun MainSmartCacheScope191.getCachedLink(key: String): String? { if (key == null) return null; var u: String = playbackLinkCache191.linkCacheUrl.get(key) ?: ""; var t: Long = playbackLinkCache191.linkCacheTime.get(key) ?: 0L; if (u == null || t == null || u.isEmpty()) return null; if (System.currentTimeMillis() - t > (if (key.startsWith("lv:")) CatalogueCachePolicy191.LIVE_LINK_TTL_MILLIS else CatalogueCachePolicy191.LINK_CACHE_TTL_MILLIS)) { playbackLinkCache191.linkCacheUrl.remove(key); playbackLinkCache191.linkCacheTime.remove(key); return null; }; return u; }

internal fun MainSmartCacheScope191.putCachedLink(key: String, url: String) { if (key == null || url == null || url!!.isEmpty()) return; playbackLinkCache191.linkCacheUrl.put(key, url!!); playbackLinkCache191.linkCacheTime.put(key, System.currentTimeMillis()); }

internal fun MainSmartCacheScope191.clearLinkCache() { playbackLinkCache191.linkCacheUrl.clear(); playbackLinkCache191.linkCacheTime.clear(); playbackLinkCache191.linkCacheUsed = false; playbackLinkCache191.linkCacheLastKey = null; playbackLinkCache191.linkCacheOriginCh = null; navigationState191.sideExpandId = null; }

internal fun MainSmartCacheScope191.collectSideEpisodes(rootId: String): MutableList<Ch> { var out: MutableList<Ch> = ArrayList(); if (rootId == null || rootId.isEmpty()) return out; synchronized (catalogueStore191.database) { for (c in databaseSnapshot136()) { if (c.isDeleted || rootId.equals(c.id)) continue; if (rootId.equals(c.pid) &&       "episode"      .equals(c.streamType)) out.add(c); else if (rootId.equals(c.pid) &&       "1"      .equals(c.isF)) { for (e in databaseSnapshot136()) if (!e.isDeleted && c.id.equals(e.pid) &&       "episode"      .equals(e.streamType)) out.add(e); } } }; return out; }

private fun MainSmartCacheScope191.smartCacheRepository(): com.rabie.tv2.domain.catalogue.SmartCacheRepository<Ch> = smartCacheRepository191

internal fun MainSmartCacheScope191.loadSmartCache(): Boolean =
    com.rabie.tv2.domain.catalogue.SmartCacheRepository.load191(
        fresh = { stalkerIndexFresh9() }, repository = { smartCacheRepository() },
        serverId = { sourceRuntime191.activeServerId }, ttlMillis = { CatalogueCachePolicy191.SMART_CACHE_TTL_MILLIS },
        onReadError = { addDebug("SmartCache stream error: " + it.message) },
        onOversized = { addDebug("SmartCache: file too large, deleted") },
        restore = { restoredCache ->
            restoredCache.restore191(object : com.rabie.tv2.domain.catalogue.SmartCacheSnapshot.RestorePort<Ch> {
                override fun clearDatabase() { catalogueStore191.database.clear() }
                override fun appendDatabase(entries: MutableList<Ch>) { synchronized(catalogueStore191.database) { catalogueStore191.database.addAll(entries) } }
                override fun clearLive() { catalogueStore191.live.clear() }
                override fun clearMovies() { catalogueStore191.movie.clear() }
                override fun clearSeries() { catalogueStore191.series.clear() }
                override fun databaseSnapshot(): Iterable<Ch> = databaseSnapshot136()
                override fun deleted(entry: Ch): Boolean = entry.isDeleted
                override val kidsMode: Boolean get() = navigationState191.isKidsMode
                override fun adult(entry: Ch): Boolean = isAdultContent(entry)
                override fun deletedGroup(entry: Ch): Boolean = personalLibrary191.deletedGroups.contains(entry.g)
                override fun type(entry: Ch): String = getT(entry)
                override fun addMovie(entry: Ch) { catalogueStore191.movie.getOrPut(entry.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(entry) }
                override fun addSeries(entry: Ch) { catalogueStore191.series.getOrPut(entry.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(entry) }
                override fun addLive(entry: Ch) { catalogueStore191.live.getOrPut(entry.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(entry) }
                override fun movieCategories(value: MutableMap<String, String>) { catalogueStore191.stalkerMovieCategories = value }
                override fun seriesCategories(value: MutableMap<String, String>) { catalogueStore191.stalkerSeriesCategories = value }
                override fun genres(value: MutableMap<String, String>) { catalogueStore191.stalkerGenres = value }
                override fun xtLive(value: MutableMap<String, String>) { xtreamSessionState191.xtLiveCats = value }
                override fun xtVod(value: MutableMap<String, String>) { xtreamSessionState191.xtVodCats = value }
                override fun xtSeries(value: MutableMap<String, String>) { xtreamSessionState191.xtSeriesCats = value }
                override fun hasDatabaseEntries(): Boolean = !catalogueStore191.database.isEmpty()
            })
        },
        failed = { error -> addDebug(      "SmartCache load error: "       + error.message) }
    )

internal fun MainSmartCacheScope191.deleteSmartCacheFile() {
    com.rabie.tv2.domain.catalogue.SmartCacheRepository.delete191(
        repository = { smartCacheRepository() }, serverId = { sourceRuntime191.activeServerId },
        preferencesReady = { screenPreferences191.cacheReady },
        removeTimestamp = { cacheId -> SettingsFeatureAccess191.remove(screenPreferences191.cachePref, "cache_time_" + cacheId) }
    )
}

internal fun MainSmartCacheScope191.saveSmartCache() {
    cacheSaveCoordinator.request()
}

internal fun MainSmartCacheScope191.saveSmartCacheInternal() {
    com.rabie.tv2.domain.catalogue.SmartCacheRepository.save191(
        object : com.rabie.tv2.domain.catalogue.SmartCacheRepository.SavePort<Ch> {
            override val refreshing: Boolean get() = catalogueRefreshState191.active
            override val serverId: String get() = sourceRuntime191.activeServerId
            override fun categories(): com.rabie.tv2.domain.catalogue.SmartCacheSnapshot<Ch> {
                val categories = com.rabie.tv2.domain.catalogue.SmartCacheSnapshot<Ch>().also {
                    it.stalkerMovieCategories = catalogueStore191.stalkerMovieCategories
                    it.stalkerSeriesCategories = catalogueStore191.stalkerSeriesCategories
                    it.stalkerGenres = catalogueStore191.stalkerGenres
                    it.xtLiveCats = xtreamSessionState191.xtLiveCats; it.xtVodCats = xtreamSessionState191.xtVodCats; it.xtSeriesCats = xtreamSessionState191.xtSeriesCats
                }
                return categories
            }
            override fun repository(): com.rabie.tv2.domain.catalogue.SmartCacheRepository<Ch> = smartCacheRepository()
            override fun chunk(start: Int, count: Int): MutableList<Ch> {
                val chunk = ArrayList<Ch>()
                synchronized(catalogueStore191.database) {
                    var index = start
                    val end = Math.min(catalogueStore191.database.size, start + count)
                    while (index < end) { chunk.add(catalogueStore191.database[index]); index++ }
                }
                return chunk
            }
            override val preferencesReady: Boolean get() = screenPreferences191.cacheReady
            override fun markSaved(cacheId: String) {
                SettingsFeatureAccess191.write(screenPreferences191.cachePref, "cache_time_" + cacheId, SettingValue191.Counter(System.currentTimeMillis()))
            }
            override fun saved() { addDebug(      "SmartCache saved: "       + catalogueStore191.database.size +       " items"      ) }
            override fun failed(error: Throwable) { addDebug(      "SmartCache save error: "       + error.message) }
        }
    )
}

internal fun MainSmartCacheScope191.isSmartCacheValid(): Boolean =
    com.rabie.tv2.domain.catalogue.SmartCacheRepository.valid191(
        fresh = { stalkerIndexFresh9() }, repository = { smartCacheRepository() },
        serverId = { sourceRuntime191.activeServerId }, ttlMillis = { CatalogueCachePolicy191.SMART_CACHE_TTL_MILLIS }
    )

private fun MainSmartCacheScope191.stalkerIndexFresh9(): Boolean =
    com.rabie.tv2.domain.catalogue.SmartCacheRepository.indexFresh191(
        isStalker = { isStalkerServer() },
        readTimestamp = { SettingsFeatureAccess191.readLong(screenPreferences191.settingsPref, "stalker_index_time_" + sourceRuntime191.activeServerId, 0L) },
        nowMillis = { System.currentTimeMillis() }, ttlMillis = { CatalogueCachePolicy191.SMART_CACHE_TTL_MILLIS }
    )
