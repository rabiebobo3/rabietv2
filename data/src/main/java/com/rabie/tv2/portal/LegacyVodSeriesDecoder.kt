package com.rabie.tv2.portal

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** TV$fc: VOD seasons and explicit per-season episode rows are independent requests.
 * Episode tuple is id + season_id + original movie_id. series_number is a label only. */
data class LegacyVodSeason(val id: String, val name: String, val number: String)
data class LegacyVodEpisode(val id: String, val name: String, val number: String, val item: PortalItem)

object LegacyVodSeriesDecoder {
    private fun field(row: JsonObject, name: String): String = row.get(name)?.let {
        if (it.isJsonNull) "" else it.asString
    }.orEmpty()
    fun seasons(records: List<String>): List<LegacyVodSeason> {
        val ids=HashSet<String>()
        return records.mapNotNull { text ->
            val row=JsonParser.parseString(text).asJsonObject
            val id=field(row,"id"); require(id.isNotBlank())
            if (!ids.add(id)) null else LegacyVodSeason(id,field(row,"name"),field(row,"season_number"))
        }
    }
    fun episodes(records: List<String>, movie: String, requestedSeason: String): List<LegacyVodEpisode> {
        require(movie.isNotBlank() && requestedSeason.isNotBlank())
        val ids=HashSet<String>()
        return records.mapNotNull { text ->
            val row=JsonParser.parseString(text).asJsonObject
            val id=field(row,"id"); require(id.isNotBlank())
            val season=field(row,"season_id").ifBlank { requestedSeason }
            require(season==requestedSeason) { "Episode belongs to a different season" }
            if (!ids.add(id)) null else LegacyVodEpisode(id,field(row,"name"),field(row,"series_number"),
                PortalItem(id,PortalMediaKind.EPISODE,id,movieId=movie,seasonId=season,
                    episode=id,episodeRoute=EpisodeRoute.LEGACY_VOD_EPISODE))
        }
    }
}
