package com.rabie.tv2.data.sources

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rabie.tv2.domain.model.ChannelRecord;

/** Provider episode mapping; caller owns folders, duplicate checks, ordering and mutation. */
class XtreamEpisodeParser<T : ChannelRecord>(
    private val createEntry: () -> T,
    private val encode: (String) -> String
) {
 fun read(response: String?, xtreamHost: String, xtreamUsername: String, xtreamPassword: String,
          seriesId: String, genreName: String, coverImage: String,
          seasonFolderId: (String) -> String, exists: (String) -> Boolean,
          nextOrder: () -> Int, allow: (T) -> Boolean, emit: (T) -> Unit) {
try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); if (obj.has(      "episodes"      )) { var episodesObj: JsonObject = obj.getAsJsonObject(      "episodes"      ); var encUser: String = encode(xtreamUsername); var encPass: String = encode(xtreamPassword); for (seasonKey in episodesObj.keySet()) { var seasonEl: JsonElement = episodesObj.get(seasonKey); if (!seasonEl.isJsonArray()) continue; val folderId = seasonFolderId(seasonKey); var eps: JsonArray = seasonEl.getAsJsonArray(); for (i in 0 until eps.size()) { var ep: JsonObject = eps.get(i).getAsJsonObject(); var epId: String = (if (ep.has(      "id"      )) ep.get(      "id"      ).getAsString() else ((if (ep.has(      "episode_id"      )) ep.get(      "episode_id"      ).getAsString() else     ""    ))); if (epId.isEmpty()) continue; var title: String = (if (ep.has(      "title"      )) ep.get(      "title"      ).getAsString() else     "الحلقة "       + (i + 1)); var ext: String = (if (ep.has(      "container_extension"      )) ep.get(      "container_extension"      ).getAsString() else     "mp4"    ); var itemId: String =  "ep_"       + seriesId +       "_"       + seasonKey +       "_"       + epId; if (exists(itemId)) continue; val e = createEntry(); e.n = title; e.u = xtreamHost +       "/series/"       + encUser +       "/"       + encPass +       "/"       + epId +       "."       + ext; e.g = genreName; e.l = coverImage; e.id = itemId; e.pid = folderId; e.isF =       "0"      ; e.streamType =       "episode"      ; e.movieId = seriesId; e.seasonId = seasonKey; e.order = nextOrder(); if (!allow(e)) continue; emit(e) } } } } catch (e: Exception) {}
 }
}
