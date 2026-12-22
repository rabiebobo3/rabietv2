package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport

internal interface StalkerSeriesDataPort191 {
    fun loadSeriesTree(transport: TextRequestTransport, urls: List<String>?, index: Int, process: (List<StalkerPayload191>, () -> Unit) -> Int, onLoaded: () -> Unit, onExhausted: () -> Unit)
    fun processSeries(items: List<StalkerPayload191>, resolveFolder: (String, String, String, String, Int) -> ChannelRecord, addNested: (List<StalkerPayload191>, ChannelRecord) -> Int, addEpisode: (StalkerPayload191, String, Int) -> Boolean, fetchSeason: (ChannelRecord, () -> Unit) -> Unit, onDone: () -> Unit): Int
    fun addEpisodes(items: List<StalkerPayload191>?, addEpisode: (StalkerPayload191, Int) -> Boolean): Int
    fun resolveSeason(createEntry: () -> ChannelRecord, seriesId: String, parentId: String, genre: String, cover: String, itemId: String, name: String, seasonNumber: String, explicitSeasonId: String, index: Int, find: (String) -> ChannelRecord?, nextOrder: () -> Int, emit: (ChannelRecord) -> Unit): ChannelRecord
    fun addEpisode(createEntry: () -> ChannelRecord, item: StalkerPayload191, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String, index: Int, exists: (String) -> Boolean, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean
    fun loadEpisodeCandidates(urls: List<String>?, index: Int, transport: TextRequestTransport, process: (String) -> Boolean, onLoaded: () -> Unit, onExhausted: () -> Unit)
    fun decodeSeasonRows(response: String): List<StalkerPayload191>?
    fun mapSeasonRows(data: List<StalkerPayload191>, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, sameSeason: (String, String, String, String) -> Boolean, exists: (String) -> Boolean, createEntry: () -> ChannelRecord, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean
    fun extractUrl(cmd: String, base: String, streamId: String): String
    fun episodeHeaders(baseHeaders: Map<String, String>, token: String, cookie: String, basePath: String): Map<String, String>
    fun episodeLinkHeaders(baseHeaders: Map<String, String>, requestToken: String, sessionToken: String, cookie: String, basePath: String): Map<String, String>
    fun encodeEpisodeCommand191(seriesId: String, seasonNumber: String): String
}
