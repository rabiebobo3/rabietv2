package com.rabie.tv2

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

// ═══════════════════════════════════════════════════════════════════
// MainStalker.kt — سيرفرات Stalker/MAC: الجلب والتشغيل والحلقات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

// Responsibility group: MainStalkerCatalogue.kt — declarations moved verbatim; compatibility package retained.

internal fun MainStalkerCatalogueScope191.fetchStalkerGenres(basePath: String, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=itv&action=get_genres&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  com.rabie.tv2.data.sources.StalkerCategoryRepository.decodeResponse(response, com.rabie.tv2.data.sources.StalkerCategoryRepository.Kind.LIVE) { catalogueStore191.stalkerGenres }; onComplete.run(); }, { error ->  onComplete.run() }) }

internal fun MainStalkerCatalogueScope191.fetchStalkerLive(basePath: String, onComplete: Runnable) { val current = sourceActivationLease(sourceRuntime191.activeServerId); var url: String = basePath +       "/server/load.php?type=itv&action=get_all_channels&JsHttpRequest=1-xml"      ; var req: StringRequest = object : CatalogueStringRequest135(Request.Method.GET, url, Response.Listener<String> { response -> if (!current()) return@Listener; try { com.rabie.tv2.data.sources.StalkerLiveRepository.decode191(
        response, basePath, genres = { catalogueStore191.stalkerGenres }, createEntry = { Ch() },
        resolveUrl = { cmd, base, id -> extractStalkerUrl(cmd, base, id) },
        nextOrder = { catalogueStore191.database.size },
        allow = { ch -> !(navigationState191.isKidsMode && isAdultContent(ch)) },
        emit = { ch ->
            synchronized(catalogueStore191.database) { catalogueStore191.database.add(ch) }
            synchronized(catalogueStore191.live) { catalogueStore191.live.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(ch) }
        }
    ) } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } finally { onComplete.run(); } }, Response.ErrorListener { error -> if (current()) onComplete.run() }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerSessionState.headers); h.put(      "Cookie"      , stalkerSessionState.cookie); return h; } }; req.setTag(sourceRequests191.requestTag); req.setRetryPolicy(DefaultRetryPolicy(12000, 2, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); sourceRequests191.requestQueue.add(req); }

internal fun MainStalkerCatalogueScope191.loadStalkerMovieCategories(basePath: String?, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=vod&action=get_categories&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  com.rabie.tv2.data.sources.StalkerCategoryRepository.decodeResponse(response, com.rabie.tv2.data.sources.StalkerCategoryRepository.Kind.MOVIE) { catalogueStore191.stalkerMovieCategories }; onComplete.run(); }, { error ->  onComplete.run() }) }

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesCategories(basePath: String?, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=series&action=get_categories&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  com.rabie.tv2.data.sources.StalkerCategoryRepository.decodeResponse(response, com.rabie.tv2.data.sources.StalkerCategoryRepository.Kind.SERIES) { catalogueStore191.stalkerSeriesCategories }; onComplete.run(); }, { error ->  onComplete.run() }) }

internal fun MainStalkerCatalogueScope191.loadStalkerMoviesInCategory(categoryId: String, categoryName: String) { if (stalkerSessionState.token == null || stalkerSessionState.token.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); navigationState191.forceReload = true; loadData(); return; }; stalkerScreen191.movies.reset191(); startCatLoading(      "\ud83c\udfac \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0623\u0641\u0644\u0627\u0645..."      ); pumpStalkerMovies(categoryId, categoryName); }

internal fun MainStalkerCatalogueScope191.pumpStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).pump()

internal fun MainStalkerCatalogueScope191.maybeFinishStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).finishIfReady()

internal fun MainStalkerCatalogueScope191.loadStalkerMoviesPage(categoryId: String, categoryName: String, page: Int) { val source = sourceActivationLease(sourceRuntime191.activeServerId); val pageLease = stalkerScreen191.movies.lease(); val current = { source() && pageLease() }; var url: String = stalkerSessionState.basePath +       "/server/load.php?type=vod&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; com.rabie.tv2.data.sources.StalkerPageRepository.loadPage191(
        url, com.rabie.tv2.domain.sources.ScopedTextTransport191(legacyStalkerText191(), current),
        accept = accept@{ item -> var ch: Ch = com.rabie.tv2.data.sources.StalkerPageRepository.mapMovie191(item, categoryName) { Ch() }; com.rabie.tv2.data.sources.StalkerPageRepository.accept191(
            ch, database = { catalogueStore191.database }, groups = { catalogueStore191.movie },
            allow = { entry -> !(navigationState191.isKidsMode && isAdultContent(entry)) }
        ) },
        progress = { bumpCatLoading() },
        finish = { stop -> stalkerScreen191.movies.complete191(stop); runOnUiThread({ -> if (!current()) return@runOnUiThread; pumpStalkerMovies(categoryId, categoryName) }); }
    ) }

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesInCategory(categoryId: String, categoryName: String) { if (stalkerSessionState.token == null || stalkerSessionState.token.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); navigationState191.forceReload = true; loadData(); return; }; stalkerScreen191.series.reset191(); startCatLoading(      "\ud83d\udcfa \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0633\u0644\u0633\u0644\u0627\u062a..."      ); pumpStalkerSeries(categoryId, categoryName); }

internal fun MainStalkerCatalogueScope191.pumpStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).pump()

internal fun MainStalkerCatalogueScope191.maybeFinishStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).finishIfReady()

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesPage(categoryId: String, categoryName: String, page: Int) { val source = sourceActivationLease(sourceRuntime191.activeServerId); val pageLease = stalkerScreen191.series.lease(); val current = { source() && pageLease() }; var url: String = stalkerSessionState.basePath +       "/server/load.php?type=series&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; com.rabie.tv2.data.sources.StalkerPageRepository.loadPage191(
        url, com.rabie.tv2.domain.sources.ScopedTextTransport191(legacyStalkerText191(), current),
        accept = accept@{ item -> var sCh: Ch = com.rabie.tv2.data.sources.StalkerPageRepository.mapSeries191(item, categoryId, categoryName) { Ch() }; com.rabie.tv2.data.sources.StalkerPageRepository.accept191(
            sCh, database = { catalogueStore191.database }, groups = { catalogueStore191.series },
            allow = { entry -> !(navigationState191.isKidsMode && isAdultContent(entry)) }
        ) },
        progress = { bumpCatLoading() },
        finish = { stop -> stalkerScreen191.series.complete191(stop); runOnUiThread({ -> if (!current()) return@runOnUiThread; pumpStalkerSeries(categoryId, categoryName) }); }
    ) }

/** Adapt the existing191 counters, not a second paging-state store.
 * The domain coordinator owns dispatch/finish policy; requests and UI stay here. */
private fun MainStalkerCatalogueScope191.legacyCategoryPages191(
    movies: Boolean, categoryId: String, categoryName: String
): com.rabie.tv2.domain.catalogue.CataloguePageCoordinator {
    val state = if (movies) stalkerScreen191.movies else stalkerScreen191.series
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val pageLease = state.lease()
    return com.rabie.tv2.domain.catalogue.CataloguePageCoordinator(
        state, ST_WINDOW, ST_MAX_PAGES,
        load = { page ->
            if (movies) loadStalkerMoviesPage(categoryId, categoryName, page)
            else loadStalkerSeriesPage(categoryId, categoryName, page)
        },
        onFinished = {
            runOnUiThread { if (source() && pageLease()) { showLoading(false); renderGallery("root") } }
        }
    )
}

