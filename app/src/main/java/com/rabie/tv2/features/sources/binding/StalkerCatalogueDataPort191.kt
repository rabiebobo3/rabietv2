package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import org.json.JSONObject

internal interface StalkerCatalogueDataPort191 : StalkerTransportPort191 {
    fun decodeCategories(response: String, kind: String, valid: () -> Boolean, target: () -> MutableMap<String, String>)
    fun decodeLive(response: String, basePath: String, genres: () -> Map<String, String>, resolveUrl: (String, String, String) -> String, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit)
    fun loadPage191(url: String, transport: TextRequestTransport, accept: (JSONObject) -> Boolean, progress: () -> Unit, finish: (Boolean) -> Unit)
    fun mapMovie191(item: JSONObject, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord
    fun mapSeries191(item: JSONObject, categoryId: String, categoryName: String, createEntry: () -> ChannelRecord): ChannelRecord
    fun accept191(entry: ChannelRecord, database: () -> MutableList<ChannelRecord>, groups: () -> MutableMap<String, MutableList<ChannelRecord>>, allow: (ChannelRecord) -> Boolean): Boolean
}
