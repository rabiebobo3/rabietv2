package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.sources.servers.SourceRequests191

import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.*
import com.rabie.tv2.features.sources.stalker.*
import org.json.JSONArray
import org.json.JSONObject
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

/** Series tree, season identity, and episode mapping for the Stalker protocol. */
internal class StalkerSeriesDataAdapter191 : StalkerSeriesDataPort191 {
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
