package com.rabie.tv2.application.composition.main

import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerDataPort191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import org.json.JSONArray
import org.json.JSONObject
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*

/** All concrete Stalker Data implementations are bound here, at the application composition edge. */
internal class StalkerDataPortAdapter191(private val requests: SourceRequests191) : StalkerDataPort191 {
    override fun transport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport =
        VolleyStalkerTransport(requests.requestQueue, tag, timeoutMillis, headers)
    override fun catalogueTransport(tag: Any, timeoutMillis: Int, retries: Int, headers: () -> Map<String, String>): TextRequestTransport =
        VolleyCatalogueTransport(requests.requestQueue, tag, timeoutMillis, retries, headers)
    override fun portalTransport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport =
        VolleyStalkerTransport(requests.portalRequestQueue, tag, timeoutMillis, headers)
    override fun token(response: String): String? = StalkerTokenDecoder.read(response)
    override fun decodeCategories(response: String, kind: String, valid: () -> Boolean, target: () -> MutableMap<String, String>) {
        val type = when (kind) { "live" -> StalkerCategoryRepository.Kind.LIVE; "movie" -> StalkerCategoryRepository.Kind.MOVIE; else -> StalkerCategoryRepository.Kind.SERIES }
        StalkerCategoryRepository.decodeResponse(response, type, valid, target)
    }
    override fun decodeLive(response: String, basePath: String, genres: () -> Map<String, String>, resolveUrl: (String, String, String) -> String, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit) =
        StalkerLiveRepository.decode191(response, basePath, genres, { ChannelRecord() }, resolveUrl, nextOrder, allow, emit)
    override fun loadPage191(url: String, transport: TextRequestTransport, accept: (JSONObject) -> Boolean, progress: () -> Unit, finish: (Boolean) -> Unit) =
        StalkerPageRepository.loadPage191(url, transport, accept, progress, finish)
    override fun mapMovie191(item: JSONObject, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord = StalkerPageRepository.mapMovie191(item, categoryName, createEntry)
    override fun mapSeries191(item: JSONObject, categoryId: String, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord = StalkerPageRepository.mapSeries191(item, categoryId, categoryName, createEntry)
    override fun accept191(entry: ChannelRecord, database: () -> MutableList<ChannelRecord>, groups: () -> MutableMap<String, MutableList<ChannelRecord>>, allow: (ChannelRecord) -> Boolean): Boolean =
        StalkerPageRepository.accept191(entry, database, groups, allow)
    override fun loadSeriesTree(transport: TextRequestTransport, urls: List<String>?, index: Int, process: (JSONArray, () -> Unit) -> Int, onLoaded: () -> Unit, onExhausted: () -> Unit) =
        StalkerSeriesTreeRepository(transport).load(urls, index, process, onLoaded, onExhausted)
    override fun processSeries(items: JSONArray, resolveFolder: (String, String, String, String, Int) -> ChannelRecord, addNested: (JSONArray, ChannelRecord) -> Int, addEpisode: (JSONObject, String, Int) -> Boolean, fetchSeason: (ChannelRecord, () -> Unit) -> Unit, onDone: () -> Unit): Int =
        StalkerSeriesProcessor(resolveFolder, addNested, addEpisode, fetchSeason).process(items, onDone)
    override fun addEpisodes(items: JSONArray?, addEpisode: (JSONObject, Int) -> Boolean): Int = StalkerSeriesProcessor.addEpisodes(items, addEpisode)
    override fun resolveSeason(createEntry: () -> ChannelRecord, seriesId: String, parentId: String, genre: String, cover: String, itemId: String, name: String, seasonNumber: String, explicitSeasonId: String, index: Int, find: (String) -> ChannelRecord?, nextOrder: () -> Int, emit: (ChannelRecord) -> Unit): ChannelRecord =
        StalkerSeasonFolderMapper(createEntry).resolve(seriesId, parentId, genre, cover, itemId, name, seasonNumber, explicitSeasonId, index, find, nextOrder, emit)
    override fun addEpisode(createEntry: () -> ChannelRecord, item: JSONObject, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String, index: Int, exists: (String) -> Boolean, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean =
        StalkerEpisodeMapper(createEntry).add(item, seriesId, parentFolderId, genre, cover, seasonId, index, exists, nextOrder, allow, emit)
    override fun loadEpisodeCandidates(urls: List<String>?, index: Int, transport: TextRequestTransport, process: (String) -> Boolean, onLoaded: () -> Unit, onExhausted: () -> Unit) =
        StalkerEpisodesRepository.loadCandidates191(urls, index, transport, process, onLoaded, onExhausted)
    override fun decodeSeasonRows(response: String): JSONArray? = StalkerEpisodesRepository.decodeSeasonRows191(response)
    override fun mapSeasonRows(data: JSONArray, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, sameSeason: (String, String, String, String) -> Boolean, exists: (String) -> Boolean, createEntry: () -> ChannelRecord, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean =
        StalkerEpisodesRepository.mapSeasonRows191(data, seriesId, seasonId, parentFolderId, genre, cover, sameSeason, exists, createEntry, allow, emit)
    override fun extractArray(response: String): JSONArray? = StalkerResponseDecoder.extractStalkerArray(response)
    override fun extractUrl(cmd: String, base: String, streamId: String): String = StalkerResponseDecoder.extractStalkerUrl(cmd, base, streamId)
    override fun episodeHeaders(baseHeaders: Map<String, String>, token: String, cookie: String, basePath: String): Map<String, String> = VolleyStalkerTransport.episodeHeaders191(baseHeaders, token, cookie, basePath)
}
