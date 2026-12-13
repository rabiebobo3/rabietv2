package com.rabie.tv2.portal

import com.google.gson.JsonParser;
import com.rabie.tv2.domain.sources.*

/** TV$ec: preserve each row's cmd for every integer in its series[] array.
 * An episode number is NOT a replacement command, media ID or base64 recipe.
 * playerExo.D1 subsequently sends this command with type=vod and series=number. */
data class NativeSeriesSeason(val id: String, val name: String, val command: String,
                              val cover: String, val episodes: List<NativeSeriesEpisode>)
data class NativeSeriesEpisode(val number: String, val item: PortalItem)

object NativeSeriesDecoder {
    fun decode(records: List<String>): List<NativeSeriesSeason> {
        val result = ArrayList<NativeSeriesSeason>()
        val ids = HashSet<String>()
        for (text in records) {
            val row = JsonParser.parseString(text).asJsonObject
            fun field(name: String): String = row.get(name)?.let { if (it.isJsonNull) "" else it.asString }.orEmpty()
            val id = field("id"); require(id.isNotBlank())
            if (!ids.add(id)) continue
            val cmd = field("cmd")
            val series = row.getAsJsonArray("series") ?: error("Missing native series array")
            require(series.size() == 0 || cmd.isNotBlank()) { "Missing native episode command" }
            val numbers = HashSet<String>()
            val episodes = series.map { value ->
                require(value.isJsonPrimitive)
                val number = value.asString
                require(number.matches(Regex("[0-9]+")) && number.toLongOrNull() != null)
                require(numbers.add(number)) { "Duplicate episode number" }
                NativeSeriesEpisode(number, PortalItem(id + ":" + number, PortalMediaKind.EPISODE, cmd,
                    seasonId = id, episode = number, episodeRoute = EpisodeRoute.VOD_PLAYER_EPISODE))
            }
            result.add(NativeSeriesSeason(id, field("name"), cmd, field("screenshot_uri"), episodes))
        }
        return result
    }
}
