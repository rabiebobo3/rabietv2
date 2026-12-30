package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.StalkerSeasonIdentity;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONArray;
import org.json.JSONObject;
import com.rabie.tv2.domain.sources.*

/** Existing season-response episode mapping and ordered request fallback, without Activity access. */
class StalkerEpisodesRepository<T : ChannelRecord>(
    private val transport: TextRequestTransport,
    private val createEntry: () -> T
) {
    private val pages = StalkerOrderedPagesTransport(transport)

    fun load(urls: List<String>?, index: Int, seriesId: String, seasonId: String,
             parentFolderId: String, genre: String, cover: String,
             exists: (String) -> Boolean, allow: (T) -> Boolean, emit: (T) -> Unit,
             hasEpisodes: () -> Boolean, onDone: () -> Unit) {
        if (urls == null || index >= urls.size) { onDone(); return }
        fun next() = load(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover,
            exists, allow, emit, hasEpisodes, onDone)
        pages.get(urls[index], response@{ response ->
            try {
                if (response.trim().isEmpty()) { next(); return@response }
                val js = JSONObject(response).opt("js")
                var data: JSONArray? = null
                if (js is JSONObject) {
                    val value = js.opt("data")
                    if (value is JSONArray) data = value
                } else if (js is JSONArray) data = js
                if (data == null) { next(); return@response }
                var foundSeason = false
                for (position in 0 until data.length()) {
                    val season = data.optJSONObject(position) ?: continue
                    val returnedId = season.optString("id", "").trim()
                    val returnedSeasonId = season.optString("season_id", "").trim()
                    val returnedNumber = season.optString("season_number", "").trim()
                    val nested = season.optJSONArray("series")
                    val explicitEpisodes = urls[index].contains("season_id=") && nested == null
                    val episodes = nested ?: if (explicitEpisodes) JSONArray().put(season) else null
                    if (!explicitEpisodes && !StalkerSeasonIdentity.matches(seasonId, returnedId, returnedSeasonId, returnedNumber)) continue
                    foundSeason = true
                    if (episodes == null || episodes.length() == 0) continue
                    for (episodeIndex in 0 until episodes.length()) {
                        val value = episodes.opt(episodeIndex)
                        if (value == null || value == JSONObject.NULL) continue
                        var id = ""
                        var command = ""
                        var name = ""
                        if (value is JSONObject) {
                            id = value.optString("id", "")
                            command = value.optString("cmd", "")
                            name = value.optString("name", value.optString("title", ""))
                        } else {
                            id = java.util.Objects.toString(value).trim()
                            name = "الحلقة " + id
                        }
                        if (id.isEmpty()) continue
                        val fullId = "ep_" + seriesId + "_" + parentFolderId + "_" + id
                        if (exists(fullId)) continue
                        val episode = createEntry()
                        episode.n = if (name.isEmpty()) "الحلقة " + id else name
                        episode.u = ""
                        episode.cmd = if (command.isEmpty()) id else command
                        episode.g = genre
                        episode.l = cover
                        episode.id = fullId
                        episode.pid = parentFolderId
                        episode.isF = "0"
                        episode.streamType = "episode"
                        episode.movieId = seriesId
                        episode.seasonId = if (explicitEpisodes) seasonId else if (returnedId.isNotEmpty()) returnedId else seasonId
                        episode.streamId = id
                        if (!allow(episode)) continue
                        // Adapter assigns order while holding its existing database lock.
                        emit(episode)
                    }
                }
                val haveEpisodes = hasEpisodes()
                if (foundSeason && haveEpisodes) onDone() else next()
            } catch (_: Exception) { next() }
        }, { next() })
    }
    companion object {
        /**191 single-response candidate traversal; callbacks keep their original catch boundary. */
        fun loadCandidates191(
            urls: List<String>?, index: Int, transport: TextRequestTransport,
            process: (String) -> Boolean, onLoaded: () -> Unit, onExhausted: () -> Unit
        ) {
            com.rabie.tv2.domain.sources.StalkerCandidateTraversal191().traverse(
                candidates = urls,
                startIndex = index,
                request = { url, success, error -> transport.get(url, success, error) },
                accept = { response -> try { process(response) } catch (_: Exception) { false } },
                onAccepted = onLoaded,
                onExhausted = onExhausted,
                // The frozen episode handler catches both parse/mapping and immediate UI
                // completion exceptions, then advances to the next candidate.
                onAcceptedFailure = { true }
            )
        }

        /** Exact191 response envelope only; no pagination or explicit-episode reinterpretation. */
        fun decodeSeasonRows191(response: String): JSONArray? { var root: JSONObject = JSONObject(response); var jsObject: Any = root.opt(      "js"      ); if (jsObject == null) { return null; }; var data: JSONArray? = null; if (jsObject is JSONObject) { var js: JSONObject = jsObject as JSONObject; var dataObject: Any = js.opt(      "data"      ); if (dataObject is JSONArray) data = dataObject as JSONArray; } else if (jsObject is JSONArray) data = jsObject as JSONArray; if (data == null) { return null; }; return data; }
        /** Actual191 nested-season mapping; storage/state ports stay owned by the caller. */
        fun <T : ChannelRecord> mapSeasonRows191(
            data: JSONArray, seriesId: String, seasonId: String, parentFolderId: String,
            genre: String, cover: String,
            sameSeason: (String, String, String, String) -> Boolean,
            exists: (String) -> Boolean, createEntry: () -> T,
            allow: (T) -> Boolean, emit: (T) -> Unit
        ): Boolean { var foundSeason: Boolean = false; for (i in 0 until data!!.length()) { var season: JSONObject = data!!.optJSONObject(i); if (season == null) continue; var returnedId: String = season.optString(      "id"      ,       ""      ).trim(); var returnedSeasonId: String = season.optString(      "season_id"      ,       ""      ).trim(); var returnedSeasonNumber: String = season.optString(      "season_number"      ,       ""      ).trim(); var series: JSONArray = season.optJSONArray(      "series"      ); var sameSeason: Boolean = sameSeason(seasonId, returnedId, returnedSeasonId, returnedSeasonNumber); if (!sameSeason) continue; foundSeason = true; if (series == null || series.length() == 0) continue; for (e in 0 until series.length()) { var value: Any = series.opt(e); if (value == null || value == JSONObject.NULL) continue; var episodeId: String =  ""      ; var episodeCmd: String =  ""      ; var episodeName: String =  ""      ; if (value is JSONObject) { var epObj: JSONObject = value as JSONObject; episodeId = epObj.optString(      "id"      ,       ""      ); episodeCmd = epObj.optString(      "cmd"      ,       ""      ); episodeName = epObj.optString(      "name"      , epObj.optString(      "title"      ,       ""      )); } else { episodeId = java.util.Objects.toString(value).trim(); episodeName =       "الحلقة "       + episodeId; }; if (episodeId.isEmpty()) continue; var fullEpId: String =  "ep_"       + seriesId +       "_"       + parentFolderId +       "_"       + episodeId; if (exists(fullEpId)) continue; var episode: T = createEntry(); episode.n =(if (episodeName.isEmpty())     "الحلقة "       + episodeId else episodeName); episode.u =       ""      ; episode.cmd =(if (episodeCmd.isEmpty()) episodeId else episodeCmd); episode.g =(if (genre == null)     ""     else genre); episode.l =(if (cover == null)     ""     else cover); episode.id = fullEpId; episode.pid = parentFolderId; episode.isF =       "0"      ; episode.streamType =       "episode"      ; episode.movieId = seriesId; episode.seasonId =(if (!returnedId.isEmpty()) returnedId else seasonId); episode.streamId = episodeId; if (!allow(episode)) continue; emit(episode) } }; return foundSeason; }
    }
}
