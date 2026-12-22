package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.sources.servers.SourceRequests191
import org.json.JSONArray

import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.*
import com.rabie.tv2.features.sources.stalker.*
import org.json.JSONObject
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

/** Category and live/VOD catalogue mapping for the Stalker protocol. */
internal class StalkerCatalogueDataAdapter191 : StalkerCatalogueDataPort191 {
    override fun decodeCategories(response: String, kind: String, valid: () -> Boolean, target: () -> MutableMap<String, String>) {
        val type = when (kind) { "live" -> StalkerCategoryRepository.Kind.LIVE; "movie" -> StalkerCategoryRepository.Kind.MOVIE; else -> StalkerCategoryRepository.Kind.SERIES }
        StalkerCategoryRepository.decodeResponse(response, type, valid, target)
    }

    override fun decodeLive(response: String, basePath: String, genres: () -> Map<String, String>, resolveUrl: (String, String, String) -> String, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit) =
        StalkerLiveRepository.decode191(response, basePath, genres, { ChannelRecord() }, resolveUrl, nextOrder, allow, emit)

    override fun loadPage191(url: String, transport: TextRequestTransport, accept: (StalkerPayload191) -> Boolean, progress: () -> Unit, finish: (Boolean) -> Unit) =
        StalkerPageRepository.loadPage191(url, transport, { item -> accept(StalkerPayload191(item.toString())) }, progress, finish)

    override fun mapMovie191(item: StalkerPayload191, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord = StalkerPageRepository.mapMovie191(JSONObject(item.serialized), categoryName, createEntry)

    override fun mapSeries191(item: StalkerPayload191, categoryId: String, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord = StalkerPageRepository.mapSeries191(JSONObject(item.serialized), categoryId, categoryName, createEntry)

    override fun accept191(entry: ChannelRecord, database: () -> MutableList<ChannelRecord>, groups: () -> MutableMap<String, MutableList<ChannelRecord>>, allow: (ChannelRecord) -> Boolean): Boolean =
        StalkerPageRepository.accept191(entry, database, groups, allow)
}
