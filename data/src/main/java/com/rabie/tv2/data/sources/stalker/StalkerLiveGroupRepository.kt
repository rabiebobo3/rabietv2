package com.rabie.tv2.data.sources.stalker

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
}
