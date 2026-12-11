package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONArray;

/**191/148 single-response candidate traversal. No implicit page aggregation:
 * transport owns only the requested URL; mutation and completion stay behind ports. */
class StalkerSeriesTreeRepository(private val transport: TextRequestTransport) {
    fun load(urls: List<String>?, index: Int, process: (JSONArray, () -> Unit) -> Int,
             onLoaded: () -> Unit, onExhausted: () -> Unit) {
        val candidates = urls!!
        if (index >= candidates.size) { onExhausted(); return }
        fun next() = load(candidates, index + 1, process, onLoaded, onExhausted)
        transport.get(candidates[index], { response ->
            var items: JSONArray? = null
            try { items = StalkerResponseDecoder.extractStalkerArray(response) } catch (_: Exception) {}
            if (items == null || items.length() == 0) next()
            else {
                val created = process(items, onLoaded)
                if (created == 0) next()
            }
        }, { next() })
    }
}
