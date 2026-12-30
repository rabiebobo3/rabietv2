package com.rabie.tv2.data.sources.stalker

import com.google.gson.JsonElement;
import com.rabie.tv2.domain.favorites.valueOrDefaultCompat;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONObject;
import com.rabie.tv2.domain.sources.StalkerApiUrl
/** Stream provider channels; caller retains live catalogue synchronization and kids policy. */
class StalkerLiveRepository<T : ChannelRecord>(
    private val transport: TextRequestTransport,
    private val elements: (String) -> Sequence<JsonElement>,
    private val createEntry: () -> T,
    private val valid: () -> Boolean
) {
    constructor(transport: TextRequestTransport, elements: (String) -> Sequence<JsonElement>, createEntry: () -> T) :
        this(transport, elements, createEntry, { true })

    fun load(basePath: String, genres: () -> Map<String, String>, nextOrder: () -> Int,
             allow: (T) -> Boolean, emit: (T) -> Unit, onComplete: () -> Unit) {
        if (!valid()) return
        val url = com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(basePath) + "?type=itv&action=get_all_channels&JsHttpRequest=1-xml"
        transport.get(url, { response ->
            try { decode(response, basePath, genres, nextOrder, allow, emit) }
            finally { if (valid()) onComplete() }
        }, { if (valid()) onComplete() })
    }

    fun decode(response: String, basePath: String, genres: () -> Map<String, String>,
               nextOrder: () -> Int, allow: (T) -> Boolean, emit: (T) -> Unit) {
        try {
            // Do not break a suspended resource-owning Sequence. The scoped producer exits
            // when resumed; generic producers are drained without parsing or emitting.
            for (element in elements(response)) {
                if (!valid()) continue
                val item = JSONObject(element.toString())
                val channel = createEntry()
                if (!valid()) continue
                channel.n = item.optString("name", "Unknown")
                val command = StalkerLiveCommand.read(item)
                channel.u = StalkerResponseDecoder.extractStalkerUrl(
                    command, basePath, item.optString("id", ""))
                channel.cmd = command
                val genreId = item.optString("tv_genre_id", "0")
                channel.g = genres().valueOrDefaultCompat(genreId, item.optString("category_name", "عام"))
                if (!valid()) continue
                channel.l = item.optString("logo", "")
                if (channel.l.isEmpty()) channel.l = item.optString("logo_url", "")
                channel.id = item.optString("id", "")
                channel.pid = "root"
                channel.isF = "0"
                channel.order = nextOrder()
                if (!valid()) continue
                if (!allow(channel)) continue
                if (!valid()) continue
                emit(channel)
            }
        } catch (_: Exception) {
            // Existing partial-result contract: keep emitted entries, stop on malformed input.
        }
    }
    companion object {
        /** Actual191 loop; caller keeps its whole-response catch/finally and storage locks. */
        fun <T : ChannelRecord> decode191(response: String, basePath: String,
            genres: () -> Map<String, String>, createEntry: () -> T,
            resolveUrl: (String, String, String) -> String,
            nextOrder: () -> Int, allow: (T) -> Boolean, emit: (T) -> Unit) { for (element135 in com.rabie.tv2.data.sources.CatalogueReplySource.elements148(response)) { val item = org.json.JSONObject(element135.toString()); var ch: T = createEntry(); ch.n = item.optString(      "name"      ,       "Unknown"      ); ch.u = resolveUrl(item.optString(      "cmd"      ,       ""      ), basePath, item.optString(      "id"      ,       ""      )); ch.cmd = item.optString(      "cmd"      ,       ""      ); var genreId: String = item.optString(      "tv_genre_id"      ,       "0"      ); var genreName: String = (genres()[genreId] ?: item.optString(      "category_name"      ,       "عام"      )); ch.g = genreName; ch.l = item.optString(      "logo"      ,       ""      ); if (ch.l.isEmpty()) ch.l = item.optString(      "logo_url"      ,       ""      ); ch.id = item.optString(      "id"      ,       ""      ); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = nextOrder(); if (!allow(ch)) continue; emit(ch) } }
    }
}
