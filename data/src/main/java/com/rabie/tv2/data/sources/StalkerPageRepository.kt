package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONArray;
import org.json.JSONObject;
import com.rabie.tv2.domain.sources.StalkerApiUrl
import com.rabie.tv2.domain.sources.StalkerPageBoundary
/** Provider paging/mapping. Adapter owns counters, catalogue locks, progress UI and pumping. */
class StalkerPageRepository<T : ChannelRecord>(
    private val transport: TextRequestTransport,
    private val createEntry: () -> T,
    private val valid: () -> Boolean,
    private val onFailure: () -> Unit = {},
    private val stopOnNoNewItems: Boolean = true,
    private val parse: ((() -> Unit) -> Unit) = { it() },
    private val onPageCount: (Int) -> Unit = {}
) {
    constructor(transport: TextRequestTransport, createEntry: () -> T) : this(transport, createEntry, { true })

    enum class Kind(val type: String) { MOVIE("vod"), SERIES("series") }

    fun load(basePath: String, categoryId: String, categoryName: String, page: Int, kind: Kind,
             nextOrder: () -> Int, allow: (T) -> Boolean, exists: (T) -> Boolean,
             emit: (T) -> Unit, progress: () -> Unit, finish: (Boolean) -> Unit) {
        if (!valid()) return
        // One request owns exactly one transport callback. The separate finish gate
        // protects terminal delivery if parsing/dispatch fails after success was claimed.
        val callbackClaimed = java.util.concurrent.atomic.AtomicBoolean(false)
        val finishClaimed = java.util.concurrent.atomic.AtomicBoolean(false)
        val deliverFinish: (Boolean) -> Unit = { stopped ->
            if (finishClaimed.compareAndSet(false, true) && valid()) finish(stopped)
        }
        val url = com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(basePath) + "?type=" + kind.type +
            "&action=get_ordered_list&category=" + java.net.URLEncoder.encode(categoryId, "UTF-8") +
            "&genre=" + java.net.URLEncoder.encode(categoryId, "UTF-8") + "&p=" + page + "&JsHttpRequest=1-xml"
        try {
            transport.get(url, response@{ response ->
                if (!callbackClaimed.compareAndSet(false, true)) return@response
                var stopped = true
                try {
                    parse {
                        try {
                            if (!valid()) return@parse
                            val metadata = JSONObject(response).optJSONObject("js")
                            val pageCount = metadata?.let {
                                com.rabie.tv2.domain.sources.StalkerPageBoundary.pages(it.optLong("total_items", -1), it.optLong("max_page_items", -1))
                            }
                            if (pageCount != null && valid()) onPageCount(pageCount)
                            val pageItems = items(response)
                            if (pageItems == null && valid()) onFailure()
                            if (pageItems == null || pageItems.length() == 0) {
                                stopped = true
                            } else {
                                var added = 0
                                for (index in 0 until pageItems.length()) {
                                    if (!valid()) return@parse
                                    val entry = map(pageItems.getJSONObject(index), categoryId, categoryName, kind)
                                    if (!valid()) return@parse
                                    entry.order = nextOrder()
                                    if (!valid()) return@parse
                                    if (!allow(entry)) continue
                                    if (!valid()) return@parse
                                    val duplicate = exists(entry)
                                    if (!valid()) return@parse
                                    if (!duplicate) { emit(entry); added++ }
                                }
                                if (!valid()) return@parse
                                progress()
                                stopped = com.rabie.tv2.domain.sources.StalkerPageBoundary.done(page, pageItems.length(), added, pageCount, stopOnNoNewItems)
                            }
                        } catch (_: Exception) {
                            // Retain accepted rows and the legacy stop-on-error policy.
                            if (valid()) onFailure()
                            stopped = true
                        }
                        // Outside the processing catch: consumer failures are never retried.
                        deliverFinish(stopped)
                    }
                } catch (error: Exception) {
                    // Includes a rejected/failed parse dispatch; do not retry if its body
                    // already delivered a terminal callback before the exception escaped.
                    if (finishClaimed.compareAndSet(false, true)) {
                        if (valid()) onFailure()
                        if (valid()) finish(true)
                    } else throw error
                }
            }, { message ->
                if (!callbackClaimed.compareAndSet(false, true)) return@get
                if (valid()) onFailure()
                deliverFinish(true)
            })
        } catch (error: Exception) {
            if (callbackClaimed.compareAndSet(false, true)) {
                if (valid()) onFailure()
                deliverFinish(true)
            } else throw error
        }
    }

    private fun items(response: String): JSONArray? {
        val js = JSONObject(response).get("js")
        if (js is JSONArray) return js
        if (js is JSONObject && js.has("data")) return js.getJSONArray("data")
        return null
    }

    private fun map(item: JSONObject, categoryId: String, categoryName: String, kind: Kind): T {
        val entry = createEntry()
        if (kind == Kind.MOVIE) {
            entry.n = item.optString("name", "فيلم")
            entry.u = item.optString("cmd", "")
            entry.g = categoryName
            entry.l = item.optString("screenshot_uri", "")
            if (entry.l.isEmpty()) entry.l = item.optString("cover", "")
            entry.id = item.optString("id", "")
            entry.pid = "root"
            entry.isF = "0"
            entry.streamType = "movie"
            if (item.optInt("is_series", 0) == 1) {
                entry.isF = "1"
                entry.streamType = "series"
                entry.streamId = entry.id
                entry.movieId = entry.id
                entry.portalType = "vod"
            }
        } else {
            val id = item.optString("id", "")
            val name = item.optString("name", "مسلسل")
            val logo = item.optString("screenshot_uri", item.optString("cover", ""))
            var command = item.optString("cmd", "")
            if (command.isEmpty()) command = id
            entry.n = name
            entry.u = command
            entry.g = categoryName
            entry.l = logo
            entry.id = "series_" + id
            entry.pid = "root"
            entry.isF = "1"
            entry.streamType = "series"
            entry.streamId = id
            entry.categoryId = categoryId
        }
        return entry
    }
    companion object {
        /**191 grouped insertion policy; suppliers retain current collection/monitor identity reads. */
        fun <T : ChannelRecord> accept191(entry: T,
            database: () -> MutableList<T>, groups: () -> MutableMap<String, MutableList<T>>,
            allow: (T) -> Boolean): Boolean { entry.order = database().size; if (!allow(entry)) return false; var duplicate: Boolean = false; synchronized (groups()) { var existing: MutableList<T>? = groups().get(entry.g); if (existing != null) for (previous in existing) if (previous.id != null && previous.id.equals(entry.id)) { duplicate = true; break; } }; if (!duplicate) { synchronized (database()) { database().add(entry); }; synchronized (groups()) { groups().getOrPut(entry.g) { java.util.Collections.synchronizedList(ArrayList<T>()) } .add(entry); }; return true; }; return false; }

        /**191 page response policy only; no URL normalization or metadata paging. */
        fun loadPage191(url: String, transport: TextRequestTransport,
                        accept: (JSONObject) -> Boolean, progress: () -> Unit,
                        finish: (Boolean) -> Unit) {
            // A transport may misbehave and invoke success/error more than once. The page
            // owns one terminal delivery, including synchronous dispatch failures.
            val terminal = java.util.concurrent.atomic.AtomicBoolean(false)
            fun complete(stop: Boolean) {
                if (terminal.compareAndSet(false, true)) finish(stop)
            }
            try {
                transport.get(url, response@{ response ->
                    if (!terminal.compareAndSet(false, true)) return@response
                    var stop = true
                    try {
                        var items: JSONArray? = null
                        val js = JSONObject(response).get("js")
                        if (js is JSONArray) items = js
                        else if (js is JSONObject && js.has("data")) items = js.getJSONArray("data")
                        if (items != null && items.length() > 0) {
                            var added = 0
                            for (index in 0 until items.length()) {
                                if (accept(items.getJSONObject(index))) added++
                            }
                            progress()
                            stop = StalkerPageBoundary.done(1, items.length(), added, null, true)
                        }
                    } catch (_: Exception) {
                        // Keep already accepted rows; malformed pages terminate this lane.
                        stop = true
                    }
                    // Deliberately outside the parsing catch: consumer exceptions must not
                    // be reclassified as parse failures or trigger a second terminal callback.
                    finish(stop)
                }, { complete(true) })
            } catch (error: Exception) {
                // If the callback already won, preserve its exception boundary.
                if (terminal.compareAndSet(false, true)) finish(true) else throw error
            }
        }

        /** Actual191 entry fields only; caller retains order/filters/locks/paging. */
        fun <T : ChannelRecord> mapMovie191(item: JSONObject, categoryName: String, createEntry: () -> T): T { var ch: T = createEntry(); ch.n = item.optString(      "name"      ,       "\u0641\u064a\u0644\u0645"      ); ch.u = item.optString(      "cmd"      ,       ""      ); ch.g = categoryName; ch.l = item.optString(      "screenshot_uri"      ,       ""      ); if (ch.l.isEmpty()) ch.l = item.optString(      "cover"      ,       ""      ); ch.id = item.optString(      "id"      ,       ""      ); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.streamType =       "movie"      ; return ch; }
        fun <T : ChannelRecord> mapSeries191(item: JSONObject, categoryId: String, categoryName: String, createEntry: () -> T): T { var seriesId: String = item.optString(      "id"      ,       ""      ); var seriesName: String = item.optString(      "name"      ,       "\u0645\u0633\u0644\u0633\u0644"      ); var seriesLogo: String = item.optString(      "screenshot_uri"      , item.optString(      "cover"      ,       ""      )); var cmd: String = item.optString(      "cmd"      ,       ""      ); if (cmd == null || cmd.isEmpty()) cmd = seriesId; var sCh: T = createEntry(); sCh.n = seriesName; sCh.u = cmd; sCh.g = categoryName; sCh.l = seriesLogo; sCh.id =       "series_"       + seriesId; sCh.pid =       "root"      ; sCh.isF =       "1"      ; sCh.streamType =       "series"      ; sCh.streamId = seriesId; sCh.categoryId = categoryId; return sCh; }
    }
}
