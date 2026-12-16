package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.sources.StalkerPageBoundary;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONArray;
import org.json.JSONObject;
/** Complete a single ordered_list candidate before mapping its seasons/episodes.
 * Metadata owns paging; errors never publish a partial candidate as complete.
 * Source ownership/cancellation remains in the upstream activation lease.
 */
class StalkerOrderedPagesTransport(private val upstream: TextRequestTransport) : TextRequestTransport {
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) =
        getProgressively(url, {}, onSuccess, onError)

    /** Page callbacks are provisional; only onSuccess certifies a complete candidate. */
    fun getProgressively(url: String, onPage: (String) -> Unit,
                         onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!url.contains("action=get_ordered_list") || !Regex("[?&]p=1(?:&|$)").containsMatchIn(url)) {
            upstream.get(url, onSuccess, onError); return
        }
        val all = JSONArray()
        var first: JSONObject? = null
        var bytes = 0L
        var expectedTotal: Long? = null
        var expectedPages: Int? = null
        var terminal = false
        fun fail(reason: String?) { if (!terminal) { terminal = true; onError(reason) } }
        fun deliver() {
            if (terminal) return
            val envelope = first ?: return fail("missing ordered-list response")
            if (expectedTotal != null && all.length().toLong() != expectedTotal) return fail("incomplete ordered-list total")
            envelope.getJSONObject("js").put("data", all)
            terminal = true
            onSuccess(envelope.toString())
        }
        fun page(number: Int) {
            val request = url.replace(Regex("([?&])p=1(?=&|$)"), "${'$'}1p=$number")
            upstream.get(request, response@{ response ->
                if (terminal) return@response
                try {
                    bytes += response.toByteArray(Charsets.UTF_8).size
                    if (bytes > 16_000_000L) { fail("series response exceeds bound"); return@response }
                    val envelope = JSONObject(response)
                    val js = envelope.opt("js")
                    if (js !is JSONObject || js.opt("data") !is JSONArray) {
                        if (number == 1) { terminal = true; onSuccess(response) }
                        else fail("missing ordered-list page")
                        return@response
                    }
                    if (StalkerResponseStatus.hasError(js)) { fail("ordered-list denied"); return@response }
                    val items = js.getJSONArray("data")
                    if (first == null) first = envelope
                    if (all.length() + items.length() > 100000) { fail("series item bound"); return@response }
                    for (i in 0 until items.length()) all.put(items.get(i))
                    val total = js.optLong("total_items", -1)
                    val size = js.optLong("max_page_items", -1)
                    val pages = StalkerPageBoundary.pages(total, size)
                    if (number == 1 && pages != null) {
                        if (total > 100000 || (total + size - 1) / size > 2000) { fail("ordered-list metadata bound"); return@response }
                        expectedTotal = total; expectedPages = pages
                    } else if (expectedTotal != null && (total != expectedTotal || pages != expectedPages)) {
                        fail("ordered-list metadata changed"); return@response
                    }
                    // Do not publish a final page whose count contradicts the portal metadata.
                    if (expectedTotal != null && all.length().toLong() > expectedTotal!!) { fail("ordered-list exceeds total"); return@response }
                    if (pages != null && number >= pages && expectedTotal != null && all.length().toLong() != expectedTotal) { fail("incomplete ordered-list total"); return@response }
                    if (pages != null && number < pages && items.length() == 0) { fail("ordered-list ended before metadata total"); return@response }
                    onPage(response)
                    if (terminal) return@response
                    if (pages != null && number < pages && items.length() > 0) page(number + 1)
                    else if (pages != null && number < pages) fail("ordered-list ended before metadata total")
                    else deliver()
                } catch (error: Exception) {
                    // A completed delivery belongs to the caller. Do not swallow exceptions
                    // thrown by its processor or misreport them as malformed portal JSON.
                    if (terminal) throw error
                    fail("invalid ordered-list page")
                }
            }, { fail(it) })
        }
        page(1)
    }
}
