package com.rabie.tv2.di.composition.main

import com.rabie.tv2.data.repositories.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.*
import org.json.JSONArray
import org.json.JSONObject

/** Series tree, season identity, and episode mapping for the Stalker protocol. */
internal class StalkerSeriesDataAdapter191 : StalkerSeriesDataPort191 {
    override fun loadSeriesTree(transport: TextRequestTransport, urls: List<String>?, index: Int, process: (List<StalkerPayload191>, () -> Unit) -> Int, onLoaded: () -> Unit, onExhausted: () -> Unit) =
        StalkerSeriesTreeRepository(transport).load(urls, index, { items, done -> process(items.payloads191(), done) }, onLoaded, onExhausted)

    override fun processSeries(items: List<StalkerPayload191>, resolveFolder: (String, String, String, String, Int) -> ChannelRecord, addNested: (List<StalkerPayload191>, ChannelRecord) -> Int, addEpisode: (StalkerPayload191, String, Int) -> Boolean, fetchSeason: (ChannelRecord, () -> Unit) -> Unit, onDone: () -> Unit): Int =
        StalkerSeriesProcessor(
            resolveFolder,
            { nested, folder -> addNested(nested.payloads191(), folder) },
            { item, season, index -> addEpisode(StalkerPayload191(item.toString()), season, index) },
            fetchSeason
        ).process(items.jsonArray191(), onDone)

    override fun addEpisodes(items: List<StalkerPayload191>?, addEpisode: (StalkerPayload191, Int) -> Boolean): Int =
        StalkerSeriesProcessor.addEpisodes(items?.jsonArray191()) { item, index -> addEpisode(StalkerPayload191(item.toString()), index) }

    override fun resolveSeason(createEntry: () -> ChannelRecord, seriesId: String, parentId: String, genre: String, cover: String, itemId: String, name: String, seasonNumber: String, explicitSeasonId: String, index: Int, find: (String) -> ChannelRecord?, nextOrder: () -> Int, emit: (ChannelRecord) -> Unit): ChannelRecord =
        StalkerSeasonFolderMapper(createEntry).resolve(seriesId, parentId, genre, cover, itemId, name, seasonNumber, explicitSeasonId, index, find, nextOrder, emit)

    override fun addEpisode(createEntry: () -> ChannelRecord, item: StalkerPayload191, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String, index: Int, exists: (String) -> Boolean, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean =
        StalkerEpisodeMapper(createEntry).add(JSONObject(item.serialized), seriesId, parentFolderId, genre, cover, seasonId, index, exists, nextOrder, allow, emit)

    override fun loadEpisodeCandidates(urls: List<String>?, index: Int, transport: TextRequestTransport, process: (String) -> Boolean, onLoaded: () -> Unit, onExhausted: () -> Unit) =
        StalkerEpisodesRepository.loadCandidates191(urls, index, transport, process, onLoaded, onExhausted)

    override fun decodeSeasonRows(response: String): List<StalkerPayload191>? =
        StalkerEpisodesRepository.decodeSeasonRows191(response)?.payloads191()

    override fun mapSeasonRows(data: List<StalkerPayload191>, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, sameSeason: (String, String, String, String) -> Boolean, exists: (String) -> Boolean, createEntry: () -> ChannelRecord, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit): Boolean =
        StalkerEpisodesRepository.mapSeasonRows191(data.jsonArray191(), seriesId, seasonId, parentFolderId, genre, cover, sameSeason, exists, createEntry, allow, emit)

    override fun extractUrl(cmd: String, base: String, streamId: String): String = StalkerResponseDecoder.extractStalkerUrl(cmd, base, streamId)

    override fun episodeHeaders(baseHeaders: Map<String, String>, token: String, cookie: String, basePath: String): Map<String, String> = VolleyStalkerTransport.episodeHeaders191(baseHeaders, token, cookie, basePath)

    override fun episodeLinkHeaders(baseHeaders: Map<String, String>, requestToken: String, sessionToken: String, cookie: String, basePath: String): Map<String, String> = HashMap(baseHeaders).also { headers ->
        if (requestToken.isNotEmpty()) headers["Authorization"] = "Bearer $requestToken"
        if (sessionToken.isNotEmpty()) headers["Authorization"] = "Bearer $sessionToken"
        if (cookie.isNotEmpty()) headers["Cookie"] = cookie
        headers["Referer"] = "$basePath/c/"
        headers["X-User-Agent"] = "Model: MAG322; Link: Ethernet"
        headers["User-Agent"] = "Mozilla/5.0 (QtEmbedded; Linux; C)"
        headers["Accept"] = "*/*"
    }

    override fun encodeEpisodeCommand191(seriesId: String, seasonNumber: String): String =
        StalkerEpisodeCommandEncoder191.encode(seriesId, seasonNumber)
}

private fun JSONArray.payloads191(): List<StalkerPayload191> {
    val result = ArrayList<StalkerPayload191>(length())
    for (index in 0 until length()) optJSONObject(index)?.let { result.add(StalkerPayload191(it.toString())) }
    return result
}

private fun List<StalkerPayload191>.jsonArray191(): JSONArray = JSONArray().also { array ->
    for (payload in this) array.put(JSONObject(payload.serialized))
}
