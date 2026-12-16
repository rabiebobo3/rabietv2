package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONObject;
import com.rabie.tv2.domain.sources.StalkerApiUrl
/** Independent per-genre browsing route. A candidate is mapped off-screen and published
 * only after all metadata pages are available; the previous group remains on failure. */
class StalkerLiveGroupRepository<T : ChannelRecord>(
    transport: TextRequestTransport,
    private val encode: (String) -> String,
    private val create: () -> T,
    private val valid: () -> Boolean
) {
    private val pages = StalkerOrderedPagesTransport(transport)
    fun load(api: String, genre: String, name: String, allow: (T) -> Boolean,
             success: (List<T>) -> Unit, failure: (String?) -> Unit) {
        if (!valid()) return
        val url = com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(api) +
            "?action=get_ordered_list&type=itv&genre=" + encode(genre) + "&p=1&JsHttpRequest=1-xml"
        pages.get(url, response@{ body ->
            if (!valid()) return@response
            val result = ArrayList<T>()
            try {
                val root = JSONObject(body)
                val js = root.optJSONObject("js")
                if (js != null && StalkerResponseStatus.hasError(js)) throw IllegalArgumentException("denied")
                val items = StalkerResponseDecoder.extractStalkerArray(body)
                    ?: throw IllegalArgumentException("missing live array")
                val ids = HashSet<String>()
                for (i in 0 until items.length()) {
                    if (!valid()) return@response
                    val item = items.getJSONObject(i)
                    val id = item.optString("id", "")
                    if (id.isEmpty()) throw IllegalArgumentException("missing live id")
                    if (!ids.add(id)) continue
                    val c = create()
                    c.id = id; c.n = item.optString("name", "Unknown")
                    c.cmd = StalkerLiveCommand.read(item)
                    c.u = StalkerResponseDecoder.extractStalkerUrl(c.cmd, api, id)
                    c.g = name; c.categoryId = genre; c.pid = "root"; c.isF = "0"
                    c.streamType = "live"; c.l = item.optString("logo", item.optString("logo_url", ""))
                    if (allow(c)) result.add(c)
                }
            } catch (_: Exception) { if (valid()) failure("invalid live group"); return@response }
            if (valid()) success(result)
        }, { if (valid()) failure(it) })
    }
    /** Provisional pages are presentation-only. Completion is separate, and only it may be
     * committed to a durable catalogue. A revoked source suppresses all subsequent delivery. */
    fun loadProgressively(api: String, genre: String, name: String, allow: (T) -> Boolean,
                          page: (List<T>) -> Unit, complete: (Boolean) -> Unit, failure: (String?) -> Unit) {
        if (!valid()) return
        val url = StalkerApiUrl.endpoint(api) +
            "?action=get_ordered_list&type=itv&genre=" + encode(genre) + "&p=1&JsHttpRequest=1-xml"
        val ids = HashSet<String>()
        var receivedPage = false
        var verifiedMetadata = false
        fun decode(body: String): List<T> {
            val root = JSONObject(body)
            val js = root.optJSONObject("js")
            if (js != null && StalkerResponseStatus.hasError(js)) throw IllegalArgumentException("denied")
            val items = StalkerResponseDecoder.extractStalkerArray(body)
                ?: throw IllegalArgumentException("missing live array")
            val result = ArrayList<T>()
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val id = item.optString("id", "")
                if (id.isEmpty()) throw IllegalArgumentException("missing live id")
                if (!ids.add(id)) continue
                val c = create()
                c.id = id; c.n = item.optString("name", "Unknown")
                c.cmd = StalkerLiveCommand.read(item)
                c.u = StalkerResponseDecoder.extractStalkerUrl(c.cmd, api, id)
                c.g = name; c.categoryId = genre; c.pid = "root"; c.isF = "0"
                c.streamType = "live"; c.l = item.optString("logo", item.optString("logo_url", ""))
                if (allow(c)) result.add(c)
            }
            return result
        }
        pages.getProgressively(url, { body ->
            if (valid()) {
                if (!receivedPage) {
                    val js = JSONObject(body).optJSONObject("js")
                    verifiedMetadata = js != null && com.rabie.tv2.domain.sources.StalkerPageBoundary.pages(
                        js.optLong("total_items", -1), js.optLong("max_page_items", -1)) != null
                }
                val entries = decode(body); receivedPage = true; if (valid()) page(entries)
            }
        }, { body ->
            if (valid()) {
                // Decode an unpaged legacy envelope when no page callback was emitted.
                try { if (!receivedPage) page(decode(body)); if (valid()) complete(verifiedMetadata) }
                catch (_: Exception) { if (valid()) failure("invalid live group") }
            }
        }, { if (valid()) failure(it) })
    }

}
