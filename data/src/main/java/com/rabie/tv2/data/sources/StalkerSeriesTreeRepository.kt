package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.sources.StalkerSeriesTreeTraversal191
import com.rabie.tv2.domain.sources.TextRequestTransport
import org.json.JSONArray

/** Transport may aggregate pages before one candidate is decoded. */
class StalkerSeriesTreeRepository(private val transport: TextRequestTransport) {
    fun load(urls: List<String>?, index: Int, process: (JSONArray, () -> Unit) -> Int,
             onLoaded: () -> Unit, onExhausted: () -> Unit) {
        // Preserve the original invalid-input boundary while keeping normal paging intact.
        val candidates = urls!!
        if (index < 0) throw IndexOutOfBoundsException("negative candidate index: $index")
        StalkerSeriesTreeTraversal191().traverse(
            candidates, index,
            request = { url, ok, error -> transport.get(url, ok, error) },
            decode = { response ->
                val items = try { StalkerResponseDecoder.extractStalkerArray(response) } catch (_: Exception) { null }
                if (items == null || items.length() == 0) null else items
            },
            process = process,
            onLoaded = onLoaded,
            onExhausted = onExhausted
        )
    }
}
