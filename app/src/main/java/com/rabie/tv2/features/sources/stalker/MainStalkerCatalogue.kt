package com.rabie.tv2.features.sources.stalker
import com.rabie.tv2.features.main.util.ST_MAX_PAGES
import com.rabie.tv2.features.main.util.ST_WINDOW

import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191

import android.net.Uri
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
    val url = com.rabie.tv2.domain.sources.StalkerRequestCandidates(Uri::encode).liveGenres(basePath)
    loadStalkerCategories191(url, "live", valid, onComplete)
}

internal fun MainStalkerCatalogueScope191.fetchStalkerLive(basePath: String, onComplete: Runnable, valid: () -> Boolean = { true }) {
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val current = { source() && valid() }
    val url = basePath + "/server/load.php?type=itv&action=get_all_channels&JsHttpRequest=1-xml"
    // The all-live catalogue is one source operation; its terminal lifecycle (one-shot
    // success/error/dispatch-failure ownership, single completion) lives in Domain.
    com.rabie.tv2.domain.sources.StalkerLiveCatalogueLoad191.run(
        { current() },
        { onSuccess, onError ->
            stalkerTransportPort191().catalogueTransport(
                sourceRequests191.requestTag, 12000, 2
            ) { HashMap(stalkerSessionState.headers).also { it["Cookie"] = stalkerSessionState.cookie } }.get(
                url,
                { response -> onSuccess.accept(response) },
                { onError.run() }
            )
        },
        { response ->
            stalkerCatalogueDataPort191().decodeLive(
                response, basePath, genres = { catalogueStore191.stalkerGenres },
                resolveUrl = { cmd, base, id -> extractStalkerUrl(cmd, base, id) },
                nextOrder = { catalogueStore191.database.size },
                allow = { ch -> current() && !(navigationState191.isKidsMode && isAdultContent(ch)) },
                emit = { ch -> if (current()) {
                    synchronized(catalogueStore191.database) { if (current()) catalogueStore191.database.add(ch) }
                    synchronized(catalogueStore191.live) {
                        if (current()) catalogueStore191.live.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(ch)
                    }
                } }
            )
        },
        { e -> com.rabie.tv2.core.diagnostics.Diag.swallowed(e) },
        onComplete
    )
}

internal fun MainStalkerCatalogueScope191.loadStalkerMovieCategories(basePath: String?, onComplete: Runnable, valid: () -> Boolean = { true }) {
    val url = com.rabie.tv2.domain.sources.StalkerRequestCandidates(Uri::encode).categories(basePath, "vod")
    loadStalkerCategories191(url, "movie", valid, onComplete)
}

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesCategories(basePath: String?, onComplete: Runnable, valid: () -> Boolean = { true }) {
    val url = com.rabie.tv2.domain.sources.StalkerRequestCandidates(Uri::encode).categories(basePath, "series")
    loadStalkerCategories191(url, "series", valid, onComplete)
}

/**
 * One terminal completion for each production category request, owned by Domain
 * (`StalkerCategoryLoad191`) and bound to both the active source lease and caller validity.
 */
private fun MainStalkerCatalogueScope191.loadStalkerCategories191(
    url: String, kind: String, valid: () -> Boolean, onComplete: Runnable
) {
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val current = { source() && valid() }
    com.rabie.tv2.domain.sources.StalkerCategoryLoad191.run(
        { current() },
        { onSuccess, onError ->
            com.rabie.tv2.domain.sources.ScopedTextTransport191(legacyStalkerText191(), current).get(
                url,
                { response -> onSuccess.accept(response) },
                { onError.run() }
            )
        },
        { response ->
            stalkerCatalogueDataPort191().decodeCategories(response, kind, current) {
                when (kind) {
                    "live" -> catalogueStore191.stalkerGenres
                    "movie" -> catalogueStore191.stalkerMovieCategories
                    else -> catalogueStore191.stalkerSeriesCategories
                }
            }
        },
        { e -> com.rabie.tv2.core.diagnostics.Diag.swallowed(e) },
        onComplete
    )
}

internal fun MainStalkerCatalogueScope191.loadStalkerMoviesInCategory(categoryId: String, categoryName: String) { if (stalkerSessionState.token == null || stalkerSessionState.token.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); navigationState191.forceReload = true; loadData(); return; }; stalkerScreen191.movies.reset191(); startCatLoading(      "\ud83c\udfac \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0623\u0641\u0644\u0627\u0645..."      ); pumpStalkerMovies(categoryId, categoryName); }

internal fun MainStalkerCatalogueScope191.pumpStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).pump()

internal fun MainStalkerCatalogueScope191.maybeFinishStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).finishIfReady()

internal fun MainStalkerCatalogueScope191.loadStalkerMoviesPage(categoryId: String, categoryName: String, page: Int) =
    loadStalkerCategoryPage191(true, categoryId, categoryName, page)

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesInCategory(categoryId: String, categoryName: String) { if (stalkerSessionState.token == null || stalkerSessionState.token.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); navigationState191.forceReload = true; loadData(); return; }; stalkerScreen191.series.reset191(); startCatLoading(      "\ud83d\udcfa \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0633\u0644\u0633\u0644\u0627\u062a..."      ); pumpStalkerSeries(categoryId, categoryName); }

internal fun MainStalkerCatalogueScope191.pumpStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).pump()

internal fun MainStalkerCatalogueScope191.maybeFinishStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).finishIfReady()

internal fun MainStalkerCatalogueScope191.loadStalkerSeriesPage(categoryId: String, categoryName: String, page: Int) =
    loadStalkerCategoryPage191(false, categoryId, categoryName, page)

/**
 * One request lifecycle for both paged content kinds. Each request is owned by the active source
 * lease AND the per-kind page lease, so a source switch or a newly selected category retires it.
 * Single-terminal delivery of the page itself is owned by the Data page loader (`loadPage191`).
 */
private fun MainStalkerCatalogueScope191.loadStalkerCategoryPage191(
    movies: Boolean, categoryId: String, categoryName: String, page: Int
) {
    val kind = com.rabie.tv2.domain.sources.StalkerCategoryKind191.of(movies)
    val state = if (movies) stalkerScreen191.movies else stalkerScreen191.series
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val pageLease = state.lease()
    val current = { source() && pageLease() }
    val url: String = com.rabie.tv2.domain.sources.StalkerRequestCandidates(Uri::encode)
        .orderedCategoryPage(stalkerSessionState.basePath, kind.portalType(), categoryId, page)
    stalkerCatalogueDataPort191().loadPage191(
        url, com.rabie.tv2.domain.sources.ScopedTextTransport191(legacyStalkerText191(), current),
        accept = accept@{ item ->
            val entry: Ch =
                if (movies) stalkerCatalogueDataPort191().mapMovie191(item, categoryName) { Ch() }
                else stalkerCatalogueDataPort191().mapSeries191(item, categoryId, categoryName) { Ch() }
            stalkerCatalogueDataPort191().accept191(
                entry, database = { catalogueStore191.database },
                groups = { if (movies) catalogueStore191.movie else catalogueStore191.series },
                allow = { candidate -> !(navigationState191.isKidsMode && isAdultContent(candidate)) }
            )
        },
        progress = { bumpCatLoading() },
        finish = { stop ->
            state.complete191(stop)
            runOnUiThread({ ->
                if (!current()) return@runOnUiThread
                if (movies) pumpStalkerMovies(categoryId, categoryName) else pumpStalkerSeries(categoryId, categoryName)
            })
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

