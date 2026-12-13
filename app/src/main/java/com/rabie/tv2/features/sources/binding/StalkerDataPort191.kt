package com.rabie.tv2.features.sources.binding

import com.android.volley.RequestQueue
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import org.json.JSONArray
import org.json.JSONObject
import com.rabie.tv2.features.main.runtime.*

/** Stalker feature boundary. Provider decoding, mapping and HTTP adapters stay behind this port. */
internal interface StalkerDataPort191 {
    fun transport(queue: RequestQueue, tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport
    fun catalogueTransport(queue: RequestQueue, tag: Any, timeoutMillis: Int, retries: Int, headers: () -> Map<String, String>): TextRequestTransport
    fun token(response: String): String?
    fun decodeCategories(response: String, kind: String, valid: () -> Boolean, target: () -> MutableMap<String, String>)
    fun decodeLive(response: String, basePath: String, genres: () -> Map<String, String>, resolveUrl: (String, String, String) -> String, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit)
    fun loadPage191(url: String, transport: TextRequestTransport, accept: (JSONObject) -> Boolean, progress: () -> Unit, finish: (Boolean) -> Unit)
    fun mapMovie191(item: JSONObject, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord
    fun mapSeries191(item: JSONObject, categoryId: String, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord
    fun accept191(entry: ChannelRecord, database: () -> MutableList<ChannelRecord>, groups: () -> MutableMap<String, MutableList<ChannelRecord>>, allow: (ChannelRecord) -> Boolean): Boolean
    fun loadSeriesTree(transport: TextRequestTransport, urls: List<String>?, index: Int, process: (JSONArray, () -> Unit) -> Int, onLoaded: () -> Unit, onExhausted: () -> Unit)
    fun processSeries(items: JSONArray, resolveFolder: (String, String, String, String, Int) -> ChannelRecord, addNested: (JSONArray, ChannelRecord) -> Int, addEpisode: (JSONObject, String, Int) -> Boolean, fetchSeason: (ChannelRecord, () -> Unit) -> Unit, onDone: () -> Unit): Int
    fun addEpisodes(items: JSONArray?, addEpisode: (JSONObject, Int) -> Boolean): Int
    fun resolveSeason(createEntry: () -> ChannelRecord, seriesId: String, parentId: String, genre: String, cover: String, itemId: String, name: String, seasonNumber: String, explicitSeasonId: String, index: Int, find: (String) -> ChannelRecord?, nextOrder: () -> Int, emit: (ChannelRecord) -> Unit): ChannelRecord
    fun addEpisode(createEntry: () -> ChannelRecord, item: JSONObject, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String, index: Int, exists: (String) -> Boolean, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean
    fun loadEpisodeCandidates(urls: List<String>?, index: Int, transport: TextRequestTransport, process: (String) -> Boolean, onLoaded: () -> Unit, onExhausted: () -> Unit)
    fun decodeSeasonRows(response: String): JSONArray?
    fun mapSeasonRows(data: JSONArray, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, sameSeason: (String, String, String, String) -> Boolean, exists: (String) -> Boolean, createEntry: () -> ChannelRecord, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean
    fun extractArray(response: String): JSONArray?
    fun extractUrl(cmd: String, base: String, streamId: String): String
    fun episodeHeaders(baseHeaders: Map<String, String>, token: String, cookie: String, basePath: String): Map<String, String>
}
