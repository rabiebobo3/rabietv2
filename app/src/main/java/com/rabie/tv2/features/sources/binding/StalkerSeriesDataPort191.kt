package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import org.json.JSONArray
import org.json.JSONObject

internal interface StalkerSeriesDataPort191 : StalkerTransportPort191 {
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
