package com.rabie.tv2.data.sources.xtream

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.rabie.tv2.domain.model.ChannelRecord

/** Provider episode mapping; caller owns folders, duplicate checks, ordering and mutation. */
class XtreamEpisodeParser<T : ChannelRecord>(
    private val createEntry: () -> T,
    private val encode: (String) -> String
) {
    private data class ParsedEpisode(
        val id: String,
        val title: String,
        val extension: String
    )

    /**
     * Parses one response without hiding response-level failures from the request owner.
     * A malformed individual episode is isolated so later valid episodes can still load.
     */
    fun read(
        response: String?,
        xtreamHost: String,
        xtreamUsername: String,
        xtreamPassword: String,
        seriesId: String,
        genreName: String,
        coverImage: String,
        seasonFolderId: (String) -> String,
        exists: (String) -> Boolean,
        nextOrder: () -> Int,
        allow: (T) -> Boolean,
        emit: (T) -> Unit
    ) {
        if (response.isNullOrBlank()) return
        val root = Gson().fromJson(response, JsonObject::class.java) ?: return
        if (!root.has("episodes") || !root.get("episodes").isJsonObject) return

        val episodes = root.getAsJsonObject("episodes")
        val encodedUser = encode(xtreamUsername)
        val encodedPassword = encode(xtreamPassword)
        for (seasonKey in episodes.keySet()) {
            val seasonElement = episodes.get(seasonKey) ?: continue
            if (!seasonElement.isJsonArray) continue
            val seasonEpisodes: JsonArray = seasonElement.asJsonArray
            // Preserve legacy behavior: every array season gets its folder, even when empty
            // or when all episodes are duplicates/filtered out.
            val folderId = seasonFolderId(seasonKey)
            for (index in 0 until seasonEpisodes.size()) {
                // Keep provider-shape conversion separate from catalogue/storage callbacks.
                val parsed = try {
                    val element: JsonElement = seasonEpisodes.get(index)
                    if (!element.isJsonObject) continue
                    val episode = element.asJsonObject
                    val episodeId = when {
                        episode.has("id") && !episode.get("id").isJsonNull -> episode.get("id").asString
                        episode.has("episode_id") && !episode.get("episode_id").isJsonNull -> episode.get("episode_id").asString
                        else -> ""
                    }
                    if (episodeId.isEmpty()) continue
                    val title = if (episode.has("title") && !episode.get("title").isJsonNull)
                        episode.get("title").asString else "الحلقة ${index + 1}"
                    val extension = if (episode.has("container_extension") && !episode.get("container_extension").isJsonNull)
                        episode.get("container_extension").asString else "mp4"
                    ParsedEpisode(episodeId, title, extension)
                } catch (_: RuntimeException) {
                    // Gson may signal malformed provider values with several runtime subtypes.
                    continue
                }

                val itemId = "ep_${seriesId}_${seasonKey}_${parsed.id}"
                if (exists(itemId)) continue
                val entry = createEntry()
                entry.n = parsed.title
                entry.u = "$xtreamHost/series/$encodedUser/$encodedPassword/${parsed.id}.${parsed.extension}"
                entry.g = genreName
                entry.l = coverImage
                entry.id = itemId
                entry.pid = folderId
                entry.isF = "0"
                entry.streamType = "episode"
                entry.movieId = seriesId
                entry.seasonId = seasonKey
                if (!allow(entry)) continue
                entry.order = nextOrder()
                emit(entry)
            }
        }
    }
}
