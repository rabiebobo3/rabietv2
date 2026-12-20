package com.rabie.tv2.portal

import java.net.URLEncoder;
import java.util.Collections;

enum class CatalogueBranch { LIVE_GROUP, MOVIE_CATEGORY, SERIES_CATEGORY, NATIVE_SERIES, LEGACY_VOD_SEASONS, LEGACY_VOD_EPISODES, LIVE_GENRES, MOVIE_CATEGORIES, SERIES_CATEGORIES, LIVE_ALL }

data class CatalogueRoute(val branch: CatalogueBranch, val group: String = "", val movie: String = "", val season: String = "") {
    private fun q(s: String) = URLEncoder.encode(s, "UTF-8")
    /** Evidence: tvstyle$cc, Player$o4/$p4/$q4, TV$ec/$fc.
     * Native series and legacy VOD are deliberately not interchangeable fallbacks. */
    fun page(api: String, number: Int): String {
        require(number in 1..2000)
        val query = when (branch) {
            CatalogueBranch.LIVE_GENRES -> "type=itv&action=get_genres"
            CatalogueBranch.MOVIE_CATEGORIES -> "type=vod&action=get_categories"
            CatalogueBranch.SERIES_CATEGORIES -> "type=series&action=get_categories"
            CatalogueBranch.LIVE_ALL -> "type=itv&action=get_all_channels"
            CatalogueBranch.LIVE_GROUP -> { require(group.isNotEmpty()); "action=get_ordered_list&type=itv&genre=" + q(group) }
            CatalogueBranch.MOVIE_CATEGORY -> { require(group.isNotEmpty()); "action=get_ordered_list&type=vod&category=" + q(group) }
            CatalogueBranch.SERIES_CATEGORY -> { require(group.isNotEmpty()); "action=get_ordered_list&type=series&category=" + q(group) }
            CatalogueBranch.NATIVE_SERIES -> { require(movie.isNotEmpty()); "type=series&action=get_ordered_list&movie_id=" + q(movie) }
            CatalogueBranch.LEGACY_VOD_SEASONS -> { require(movie.isNotEmpty()); "type=vod&action=get_ordered_list&movie_id=" + q(movie) }
            CatalogueBranch.LEGACY_VOD_EPISODES -> { require(movie.isNotEmpty() && season.isNotEmpty()); "type=vod&action=get_ordered_list&movie_id=" + q(movie) + "&season_id=" + q(season) }
        }
        require(paged || number == 1)
        return api + "?" + query + (if (paged) "&p=" + number else "") + "&JsHttpRequest=1-xml"
    }
    val paged: Boolean get() = branch !in setOf(CatalogueBranch.LIVE_GENRES, CatalogueBranch.MOVIE_CATEGORIES, CatalogueBranch.SERIES_CATEGORIES, CatalogueBranch.LIVE_ALL)
}

/** Snapshot identity excludes expiring tokens, includes portal/account/route.
 * These are catalogue records, never create_link/auth responses or resolved media links. */
data class CatalogueCacheKey(val session: SessionKey, val route: CatalogueRoute)
class CatalogueSnapshot(val key: CatalogueCacheKey, val savedAt: Long, records: List<String>) {
    val records: List<String> = Collections.unmodifiableList(ArrayList(records))
}

/** Streaming parser adapters feed complete page records to this assembler. Missing/reordered
 * pages or changed metadata cannot replace the previously committed snapshot. */
class CatalogueAssembly(private val key: CatalogueCacheKey, private val lease: SessionLease,
                        private val current: () -> SessionLease?, private val now: () -> Long) {
    private var next = 1
    private var total: Long? = null
    private var pageSize: Long? = null
    private var pages: Int? = null
    private var bytes = 0L
    private var failed = false
    private var complete = false
    private val records = ArrayList<String>()
    fun append(number: Int, items: List<String>, declaredTotal: Long?, declaredSize: Long?): Boolean {
        if (failed || complete || current() != lease || number != next) return reject()
        if ((declaredTotal == null) != (declaredSize == null)) return reject()
        if (number == 1 && declaredTotal != null && declaredSize != null) {
            if (declaredTotal !in 0..100000 || declaredSize !in 1..100000) return reject()
            val count = ((declaredTotal + declaredSize - 1) / declaredSize).coerceAtLeast(1)
            if (count > 2000) return reject()
            total = declaredTotal; pageSize = declaredSize; pages = count.toInt()
        } else if (number > 1 && (declaredTotal != total || declaredSize != pageSize)) return reject()
        for (item in items) {
            bytes += item.toByteArray(Charsets.UTF_8).size
            if (bytes > 16_000_000 || records.size >= 100000) return reject()
            records.add(item)
        }
        if (pages != null && number < pages!! && items.isEmpty()) return reject()
        complete = pages == null || number == pages
        if (complete && total != null && records.size.toLong() != total) return reject()
        next++
        return true
    }
    private fun reject(): Boolean { failed = true; return false }
    fun nextPage(): Int? = if (failed || complete || current() != lease) null else next
    fun snapshot(): CatalogueSnapshot? = if (!failed && complete && current() == lease) CatalogueSnapshot(key, now(), records) else null
}

/** Transaction boundary used by persistence adapters. Failed refresh retains old snapshot;
 * exact TTL/future timestamps are misses, not deletions or timestamp renewal. */
open class CatalogueSnapshotStore {
    private val entries = HashMap<CatalogueCacheKey, CatalogueSnapshot>()
    @Synchronized open fun commit(snapshot: CatalogueSnapshot) { entries[snapshot.key] = snapshot }
    @Synchronized open fun fresh(key: CatalogueCacheKey, now: Long, ttl: Long): CatalogueSnapshot? {
        val value = entries[key] ?: return null
        val age = now - value.savedAt
        return if (ttl > 0 && age >= 0 && age < ttl) value else null
    }
    @Synchronized open fun previous(key: CatalogueCacheKey): CatalogueSnapshot? = entries[key]
}
