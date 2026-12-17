package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.main.util.ST_WINDOW
import com.rabie.tv2.features.main.util.ST_MAX_PAGES

import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.domain.catalogue.CataloguePageCoordinator
import com.rabie.tv2.domain.sources.ScopedTextTransport191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.sources.m3u.*
// ═══════════════════════════════════════════════════════════════════
// MainStalker.kt — سيرفرات Stalker/MAC: الجلب والتشغيل والحلقات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

// Responsibility group: MainStalkerCatalogue.kt — declarations moved verbatim; compatibility package retained.

internal fun MainStalkerCatalogueScope191.fetchStalkerGenres(basePath: String, onComplete: Runnable, valid: () -> Boolean = { true }) {
    loadStalkerCategories191(this, basePath + "/server/load.php?type=itv&action=get_genres&JsHttpRequest=1-xml", "live", valid, onComplete)
}

internal fun MainStalkerCatalogueScope191.fetchStalkerLive(basePath: String, onComplete: (Boolean) -> Unit, valid: () -> Boolean = { true }) {
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val current = { source() && valid() }
    val url = basePath + "/server/load.php?type=itv&action=get_all_channels&JsHttpRequest=1-xml"
    var complete = false
    com.rabie.tv2.domain.sources.StalkerLiveCatalogueLoad191.run(
        { current() },
        { success, failure ->
            stalkerTransportPort191().catalogueTransport(sourceRequests191.requestTag, 12000, 2) {
                HashMap(stalkerSessionState.headers).also { it["Cookie"] = stalkerSessionState.cookie }
            }.get(url, { success.accept(it) }, { failure.run() })
        },
        { response ->
            var observed = 0
            val merge = com.rabie.tv2.domain.catalogue.StalkerLiveMerge191(catalogueStore191, current) { ch ->
                personalLibrary191.deletedGroups.contains(ch.g) ||
                    personalLibrary191.deletedItems.any { it.g == ch.g && it.id == ch.id && ch.id.isNotEmpty() }
            }
            stalkerDataPort191().decodeLive(
                response, basePath, genres = { catalogueStore191.stalkerGenres },
                resolveUrl = { cmd, base, id -> extractStalkerUrl(cmd, base, id) },
                nextOrder = { catalogueStore191.database.size },
                allow = { ch -> observed++; current() && !(navigationState191.isKidsMode && isAdultContent(ch)) },
                emit = { ch -> merge.accept(ch) }
            )
            // Keep old cache when the full snapshot is empty, failed, or interrupted.
            complete = observed > 0
        },
        { e -> com.rabie.tv2.core.diagnostics.Diag.swallowed(e) },
        { onComplete(complete) }
    )
}

internal fun MainStalkerCatalogueScope191.loadStalkerMovieCategories(basePath: String?, onComplete: Runnable, valid: () -> Boolean = { true }) {
    loadStalkerCategories191(this, basePath + "/server/load.php?type=vod&action=get_categories&JsHttpRequest=1-xml", "movie", valid, onComplete)
}

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesCategories(basePath: String?, onComplete: Runnable, valid: () -> Boolean = { true }) {
    loadStalkerCategories191(this, basePath + "/server/load.php?type=series&action=get_categories&JsHttpRequest=1-xml", "series", valid, onComplete)
}

private fun loadStalkerCategories191(scope: MainStalkerCatalogueScope191, url: String, kind: String, valid: () -> Boolean, onComplete: Runnable) = with(scope) {
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val current = { source() && valid() }
    com.rabie.tv2.domain.sources.StalkerCategoryRequest191.load(
        legacyStalkerText191(), url, current,
        decode = { response ->
            stalkerDataPort191().decodeCategories(response, kind, current) {
                when (kind) {
                    "live" -> catalogueStore191.stalkerGenres
                    "movie" -> catalogueStore191.stalkerMovieCategories
                    else -> catalogueStore191.stalkerSeriesCategories
                }
            }
        },
        complete = { onComplete.run() }
    )
}

internal fun MainStalkerCatalogueScope191.loadStalkerMoviesInCategory(categoryId: String, categoryName: String) { if (stalkerSessionState.token == null || stalkerSessionState.token.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); navigationState191.forceReload = true; loadData(); return; }; stalkerScreen191.movies.reset191(); startCatLoading(      "\ud83c\udfac \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0623\u0641\u0644\u0627\u0645..."      ); pumpStalkerMovies(categoryId, categoryName); }

internal fun MainStalkerCatalogueScope191.pumpStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).pump()

internal fun MainStalkerCatalogueScope191.maybeFinishStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).finishIfReady()

internal fun MainStalkerCatalogueScope191.loadStalkerMoviesPage(categoryId: String, categoryName: String, page: Int) =
    loadStalkerCategoryPage191(this, true, categoryId, categoryName, page)

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesInCategory(categoryId: String, categoryName: String) { if (stalkerSessionState.token == null || stalkerSessionState.token.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); navigationState191.forceReload = true; loadData(); return; }; stalkerScreen191.series.reset191(); startCatLoading(      "\ud83d\udcfa \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0633\u0644\u0633\u0644\u0627\u062a..."      ); pumpStalkerSeries(categoryId, categoryName); }

internal fun MainStalkerCatalogueScope191.pumpStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).pump()

internal fun MainStalkerCatalogueScope191.maybeFinishStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).finishIfReady()

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesPage(categoryId: String, categoryName: String, page: Int) =
    loadStalkerCategoryPage191(this, false, categoryId, categoryName, page)

/** Shared page lifecycle, preserving per-kind state and the existing wire URL. */
private fun loadStalkerCategoryPage191(
    scope: MainStalkerCatalogueScope191, movies: Boolean, categoryId: String, categoryName: String, page: Int
) = with(scope) {
    val kind = com.rabie.tv2.domain.sources.StalkerCategoryKind191.of(movies)
    val state = if (movies) stalkerScreen191.movies else stalkerScreen191.series
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val pageLease = state.lease()
    val current = { source() && pageLease() }
    val url = stalkerSessionState.basePath + "/server/load.php?type=" + kind.portalType() +
        "&action=get_ordered_list&genre=" + categoryId + "&p=" + page + "&JsHttpRequest=1-xml"
    stalkerDataPort191().loadPage191(
        url, com.rabie.tv2.domain.sources.ScopedTextTransport191(legacyStalkerText191(), current),
        accept = { item ->
            val entry: Ch = if (movies) stalkerDataPort191().mapMovie191(item, categoryName) { Ch() }
                else stalkerDataPort191().mapSeries191(item, categoryId, categoryName) { Ch() }
            stalkerDataPort191().accept191(entry, database = { catalogueStore191.database },
                groups = { if (movies) catalogueStore191.movie else catalogueStore191.series },
                allow = { candidate -> !(navigationState191.isKidsMode && isAdultContent(candidate)) })
        },
        progress = { if (current()) bumpCatLoading() },
        finish = { stop ->
            if (current()) {
                state.complete191(stop)
                runOnUiThread {
                    if (current()) {
                        if (movies) pumpStalkerMovies(categoryId, categoryName) else pumpStalkerSeries(categoryId, categoryName)
                    }
                }
            }
        }
    )
}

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

