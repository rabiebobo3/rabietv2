package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONArray;
/**191/148 single-response candidate traversal. No implicit page aggregation:
 * transport owns only the requested URL; mutation and completion stay behind ports. */
class StalkerSeriesTreeRepository(private val transport: TextRequestTransport) {
    fun load(urls: List<String>?, index: Int, process: (JSONArray, () -> Unit) -> Int,
             onLoaded: () -> Unit, onExhausted: () -> Unit) {
        com.rabie.tv2.domain.sources.StalkerCandidateTraversal191().traverse(
            candidates = urls,
            startIndex = index,
            request = { url, success, error -> transport.get(url, success, error) },
            accept = { response ->
                val items = try { StalkerResponseDecoder.extractStalkerArray(response) } catch (_: Exception) { null }
                if (items == null || items.length() == 0) false
                else process(items, onLoaded) > 0
            },
            onAccepted = {},
            onExhausted = onExhausted
        )
    }
}
