package com.rabie.tv2

import com.google.gson.JsonElement;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder

/** Frozen legacy body with explicit dependency seams; test-only. */
class LegacyStalkerLive<T: ChannelRecord>(val elements: (String)->Sequence<JsonElement>, val createEntry: ()->T) {
fun decode(response: String, basePath: String, genres: ()->Map<String,String>, nextOrder: ()->Int, allow:(T)->Boolean, emit:(T)->Unit) {
try { for (element135 in elements(response)) { val item = org.json.JSONObject(element135.toString()); val ch = createEntry(); ch.n = item.optString(      "name"      ,       "Unknown"      ); ch.u = com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder.extractStalkerUrl(item.optString(      "cmd"      ,       ""      ), basePath, item.optString(      "id"      ,       ""      )); ch.cmd = item.optString(      "cmd"      ,       ""      ); var genreId: String = item.optString(      "tv_genre_id"      ,       "0"      ); var genreName: String = genres().getOrDefault(genreId, item.optString(      "category_name"      ,       "عام"      )); ch.g = genreName; ch.l = item.optString(      "logo"      ,       ""      ); if (ch.l.isEmpty()) ch.l = item.optString(      "logo_url"      ,       ""      ); ch.id = item.optString(      "id"      ,       ""      ); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = nextOrder(); if (!allow(ch)) continue; emit(ch) } } catch (e: Exception) {}
}
}
