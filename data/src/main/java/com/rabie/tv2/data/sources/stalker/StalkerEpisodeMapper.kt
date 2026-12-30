package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.model.ChannelRecord;
import org.json.JSONObject;

/** Maps one provider episode, preserving duplicate/filter checks and delayed URL resolution. */
class StalkerEpisodeMapper<T : ChannelRecord>(private val createEntry: () -> T) {
 fun add(item: JSONObject, seriesId: String, parentFolderId: String, genre: String, cover: String,
         seasonId: String, index: Int, exists: (String) -> Boolean, nextOrder: () -> Int,
         allow: (T) -> Boolean, emit: (T) -> Unit): Boolean { var genre: String = genre; var cover: String = cover; if (genre == null || genre.isEmpty()) genre =       "عام"      ; if (cover == null) cover =       ""      ; var id: String = item.optString(      "id"      , java.util.Objects.toString(index)); var name: String = item.optString(      "name"      ,       ""      ); if (name!!.isEmpty()) name = item.optString(      "title"      ,       "حلقة "       + (index + 1)); var cmd: String = item.optString(      "cmd"      ,       ""      ); if (cmd.isEmpty()) cmd = item.optString(      "url"      ,       ""      ); if (cmd.isEmpty()) cmd = item.optString(      "link"      ,       ""      ); if (cmd.isEmpty()) cmd = id; if (cmd.isEmpty()) return false; var epId: String =  "ep_"       + seriesId +       "_"       + parentFolderId +       "_"       + id; if (exists(epId)) return false; var logo: String = item.optString(      "screenshot_uri"      ,       ""      ); if (logo.isEmpty()) logo = cover; val e = createEntry(); e.n = name; e.u =       ""      ; e.cmd =       ""      ; e.g = genre; e.l = logo; e.id = epId; e.pid = parentFolderId; e.isF =       "0"      ; e.streamType =       "episode"      ; e.movieId = seriesId; e.seasonId = seasonId; e.streamId = id; e.order = nextOrder(); if (!allow(e)) return false; emit(e); return true; }
}
