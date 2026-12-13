package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191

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
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.domain.sources.ScopedTextTransport191
import com.rabie.tv2.domain.sources.StalkerSeasonIdentity
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
// ═══════════════════════════════════════════════════════════════════
// MainStalker.kt — سيرفرات Stalker/MAC: الجلب والتشغيل والحلقات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

// Responsibility group: MainStalkerSeries.kt — declarations moved verbatim; compatibility package retained.

internal fun MainStalkerSeriesScope191.getSeriesId(c: Ch): String { if (c == null) return       ""      ; if (      "season"      .equals(c.streamType)) { if (c.movieId != null && !c.movieId.isEmpty()) return c.movieId; }; if (c.streamId != null && !c.streamId.isEmpty()) return c.streamId; if (c.movieId != null && !c.movieId.isEmpty()) return c.movieId; if (c.id != null) return c.id.replace(      "xseries_"      ,       ""      ).replace(      "series_"      ,       ""      ).replace(      "m3u_series_"      ,       ""      ).trim(); return       ""      ; }

internal fun MainStalkerSeriesScope191.fetchStalkerSeriesTree(seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String) { if (seriesId == null || seriesId.isEmpty()) return; startCatLoading(      "📺 جاري تحميل حلقات المسلسل..."      ); var sid: String = seriesId.replace(      "series_"      ,       ""      ).trim(); var eSid: String = Uri.encode(sid); var urls: MutableList<String>? = arrayListOf( stalkerSessionState.basePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"      , stalkerSessionState.basePath +       "/server/load.php?type=vod&action=get_ordered_list&movie_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"      , stalkerSessionState.basePath +       "/server/load.php?type=series&action=get_ordered_list&series_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"       ); tryStalkerSeriesUrl(urls, 0, sid, parentId, genreName, coverImage, seriesName); }

internal fun MainStalkerSeriesScope191.tryStalkerSeriesUrl(urls: MutableList<String>?, index: Int,
    seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String) {
    val current = sourceActivationLease(sourceRuntime191.activeServerId)
    // Resolve queue/tag configuration per candidate, as recursive191 calls did.
    val transport = object : com.rabie.tv2.domain.sources.TextRequestTransport {
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            legacyStalkerText191().get(url, onSuccess, onError)
        }
    }
    stalkerDataPort191().loadSeriesTree(transport, 
        urls, index,
        process = { items, done ->
            processStalkerSeriesItems(items, seriesId, parentId, genreName, coverImage, seriesName,
                Runnable { done() })
        },
        onLoaded = { runOnUiThread {
            if (!current()) return@runOnUiThread
            showLoading(false)
            if (catalogueScreenState.mode.equals("series")) renderGallery(catalogueScreenState.parentId)
        } },
        onExhausted = { runOnUiThread {
            if (!current()) return@runOnUiThread
            showLoading(false)
            Toast.makeText(this, "❌ لم يتم العثور على مواسم", Toast.LENGTH_SHORT).show()
        } }
    )
}

internal fun MainStalkerSeriesScope191.processStalkerSeriesItems(items: JSONArray, seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String, onDone: Runnable): Int =
    stalkerDataPort191().processSeries(
        items,
        resolveFolder = { id, name, number, explicit, index ->
            findOrCreateStalkerSeasonFolder(seriesId, parentId, genreName, coverImage, id, name, number, explicit, index)
        },
        addNested = { nested, folder ->
            addStalkerEpisodesFromArray(nested, seriesId, folder.id, genreName, coverImage, folder.streamId)
        },
        addEpisode = { item, season, index ->
            createStalkerEpisode(item, seriesId, parentId, genreName, coverImage, season, index)
        },
        fetchSeason = { season, done ->
            fetchStalkerEpisodes(seriesId, season.streamId, season.id, genreName, coverImage, season.n, Runnable { done() })
        },
        onDone = { onDone.run() }
    )

internal fun MainStalkerSeriesScope191.findOrCreateStalkerSeasonFolder(seriesId: String, parentId: String, genre: String,
    cover: String, itemId: String, name: String, seasonNumber: String, explicitSeasonId: String, index: Int): Ch =
    stalkerDataPort191().resolveSeason({ Ch() }, 
        seriesId, parentId, genre, cover, itemId, name, seasonNumber, explicitSeasonId, index,
        find = { findChById(it) },
        nextOrder = { catalogueStore191.database.size },
        emit = { folder -> synchronized(catalogueStore191.database) { catalogueStore191.database.add(folder) } }
    )

internal fun MainStalkerSeriesScope191.addStalkerEpisodesFromArray(arr: JSONArray, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String): Int =
    stalkerDataPort191().addEpisodes(arr) { item, index ->
        createStalkerEpisode(item, seriesId, parentFolderId, genre, cover, seasonId, index)
    }

internal fun MainStalkerSeriesScope191.createStalkerEpisode(item: JSONObject, seriesId: String, parentFolderId: String,
    genre: String, cover: String, seasonId: String, index: Int): Boolean =
    stalkerDataPort191().addEpisode({ Ch() }, 
        item, seriesId, parentFolderId, genre, cover, seasonId, index,
        exists = { findChById(it) != null },
        nextOrder = { catalogueStore191.database.size },
        allow = { !navigationState191.isKidsMode || !isAdultContent(it) },
        emit = { channel -> synchronized(catalogueStore191.database) { catalogueStore191.database.add(channel) } }
    )

internal fun MainStalkerSeriesScope191.fetchStalkerEpisodes(seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, seasonName: String, onDone: Runnable) { if (seriesId == null || seriesId.trim().isEmpty()) { if (onDone != null) onDone.run(); return; }; var finalSeriesId: String = seriesId.trim(); var finalSeasonId: String = (if (seasonId == null)     ""     else seasonId.trim()); var finalParentFolderId: String = (if (parentFolderId == null)     ""     else parentFolderId.trim()); startCatLoading(      "📺 جاري تحميل الحلقات..."      ); var encodedMovie: String = Uri.encode(finalSeriesId); var encodedSeason: String = Uri.encode(finalSeasonId); var urls: MutableList<String> = ArrayList(); urls!!.add(stalkerSessionState.basePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + encodedMovie +       "&p=1&JsHttpRequest=1-xml"      ); if (!finalSeriesId.contains(      ":"      )) { var colonId: String = finalSeriesId +       ":"       + finalSeriesId; urls!!.add(stalkerSessionState.basePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + Uri.encode(colonId) +       "&p=1&JsHttpRequest=1-xml"      ); }; if (!finalSeasonId.isEmpty()) urls!!.add(stalkerSessionState.basePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + encodedMovie +       "&season_id="       + encodedSeason +       "&p=1&JsHttpRequest=1-xml"      ); fetchStalkerEpisodesRequest(urls, 0, finalSeriesId, finalSeasonId, finalParentFolderId, genre, cover, seasonName, onDone); }

internal fun MainStalkerSeriesScope191.fetchStalkerEpisodesRequest(urls: MutableList<String>, index: Int, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, seasonName: String, onDone: Runnable) {
    val transport = object : com.rabie.tv2.domain.sources.TextRequestTransport {
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            legacyEpisodeText191().get(url, onSuccess, onError)
        }
    }
    stalkerDataPort191().loadEpisodeCandidates(
        urls, index, transport,
        process = process@{ response -> var data: JSONArray? = stalkerDataPort191().decodeSeasonRows(response); if (data == null) { return@process false; }; val foundSeason = stalkerDataPort191().mapSeasonRows(
                data, seriesId, seasonId, parentFolderId, genre, cover,
                sameSeason = { wanted, id, sid, number -> isSameMacPortalSeason(wanted, id, sid, number) },
                exists = { id -> findChById(id) != null },
                createEntry = { Ch() },
                allow = { episode -> !(navigationState191.isKidsMode && isAdultContent(episode)) },
                emit = { episode -> synchronized(catalogueStore191.database) { episode.order = catalogueStore191.database.size; catalogueStore191.database.add(episode) } }
            ); 
            val checkEpisodes = getEpisodesForParent(parentFolderId)
            foundSeason && !checkEpisodes.isEmpty()
        },
        onLoaded = { finishEpisodesLoad(parentFolderId, onDone) },
        onExhausted = { finishEpisodesLoad(parentFolderId, onDone) }
    )
}

internal fun MainStalkerSeriesScope191.isSameMacPortalSeason(wantedSeasonId: String, returnedId: String, returnedSeasonId: String, returnedSeasonNumber: String): Boolean =
    com.rabie.tv2.domain.sources.StalkerSeasonIdentity.matches(wantedSeasonId, returnedId, returnedSeasonId, returnedSeasonNumber)

internal fun MainStalkerSeriesScope191.finishEpisodesLoad(parentFolderId: String, onDone: Runnable) { val current = sourceActivationLease(sourceRuntime191.activeServerId); if (onDone != null) runOnUiThread { if (current()) onDone.run() }; }

internal fun MainStalkerSeriesScope191.getEpisodesForParent(parentId: String): MutableList<Ch> { var episodes: MutableList<Ch> = ArrayList(); if (parentId == null || parentId.isEmpty()) return episodes; synchronized (catalogueStore191.database) { for (c in databaseSnapshot136()) if (parentId.equals(c.pid) &&       "episode"      .equals(c.streamType) && !c.isDeleted) episodes.add(c); }; return episodes; }

/** Response parsing belongs to data; keep the191 call contract and exact decoder. */
internal fun MainStalkerSeriesScope191.extractStalkerArray(response: String): JSONArray? =
    stalkerDataPort191().extractArray(response)

internal fun MainStalkerSeriesScope191.extractStalkerUrl(cmd: String, base: String, streamId: String): String =
    stalkerDataPort191().extractUrl(cmd, base, streamId)


/** Preserve episode-specific191 headers; do not reuse the lighter category header policy. */
private fun MainStalkerSeriesScope191.legacyEpisodeText191(): com.rabie.tv2.domain.sources.TextRequestTransport =
    com.rabie.tv2.domain.sources.ScopedTextTransport191(stalkerDataPort191().transport(
        sourceRequests191.requestQueue, sourceRequests191.requestTag, 300000,
        headers = { stalkerDataPort191().episodeHeaders(stalkerSessionState.headers, stalkerSessionState.token, stalkerSessionState.cookie, stalkerSessionState.basePath) }
    ), sourceActivationLease(sourceRuntime191.activeServerId))
