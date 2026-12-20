package com.rabie.tv2.data.sources.xtream

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rabie.tv2.domain.collections.valueOrDefaultCompat;
import com.rabie.tv2.domain.model.ChannelRecord;
/** Decode provider data only; callers own catalogue mutation, ordering and filtering. */
class XtreamCatalogueParser<T : ChannelRecord>(
    private val createEntry: () -> T,
    private val elements: (String?) -> Sequence<JsonElement>,
    private val encode: (String) -> String
) {
    fun categories(json: String?, map: MutableMap<String, String>) {
        try {
            for (element in elements(json)) {
                val item = element.asJsonObject
                val id = item.text("category_id", "")
                val name = item.text("category_name", "")
                if (id.isNotEmpty() && name.isNotEmpty()) map[id] = name
            }
        } catch (_: Exception) {
            // Legacy contract: keep the categories already mapped, then stop.
        }
    }

    fun live(
        json: String?, xtreamHost: String, xtreamUsername: String, xtreamPassword: String,
        categories: Map<String, String>, nextOrder: () -> Int,
        allow: (T) -> Boolean, emit: (T) -> Unit
    ) = streams(json, xtreamHost, xtreamUsername, xtreamPassword, categories,
        nextOrder, allow, emit, "live", "ts", null)

    fun movies(
        json: String?, xtreamHost: String, xtreamUsername: String, xtreamPassword: String,
        categories: Map<String, String>, nextOrder: () -> Int,
        allow: (T) -> Boolean, emit: (T) -> Unit, existingKeys: Set<String>
    ) = streams(json, xtreamHost, xtreamUsername, xtreamPassword, categories,
        nextOrder, allow, emit, "movie", "mp4", existingKeys)

    private fun streams(
        json: String?, host: String, username: String, password: String,
        categories: Map<String, String>, nextOrder: () -> Int,
        allow: (T) -> Boolean, emit: (T) -> Unit,
        kind: String, defaultExtension: String, existingKeys: Set<String>?
    ) {
        try {
            // Null means live's original append policy, not an empty duplicate set.
            val seen = existingKeys?.let { HashSet(it) }
            val input = elements(json)
            val encodedUser = encode(username)
            val encodedPassword = encode(password)
            for (element in input) {
                val item = element.asJsonObject
                if (!item.has("stream_id")) continue
                val channel = createEntry()
                channel.n = item.text("name", "Unknown")
                val categoryId = item.text("category_id", "")
                channel.g = categories.valueOrDefaultCompat(categoryId, "عام")
                channel.l = item.text("stream_icon", "")
                channel.id = item.get("stream_id").asString
                channel.pid = "root"
                channel.isF = "0"
                channel.order = nextOrder()
                // Preserve when the legacy kids predicate observes the record.
                if (!allow(channel)) continue
                val extension = item.text("container_extension", defaultExtension)
                channel.u = "$host/$kind/$encodedUser/$encodedPassword/${channel.id}.$extension"
                channel.streamType = kind
                if (seen == null || seen.add(channel.g + "\u0000" + channel.id)) emit(channel)
            }
        } catch (_: Exception) {
            // Keep partial results, including the legacy stop-on-invalid-item semantics.
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun series(
        json: String?, xtreamHost: String, xtreamUsername: String, xtreamPassword: String,
        categories: Map<String, String>, nextOrder: () -> Int,
        allow: (T) -> Boolean, emit: (T) -> Unit, existingKeys: Set<String>
    ) {
        try {
            val seen = HashSet(existingKeys)
            for (element in elements(json)) {
                val item = element.asJsonObject
                if (!item.has("series_id")) continue
                val channel = createEntry()
                channel.n = item.text("name", "Unknown")
                val categoryId = item.text("category_id", "")
                channel.g = categories.valueOrDefaultCompat(categoryId, "مسلسلات")
                channel.l = item.text("cover", "")
                channel.id = "xseries_" + item.get("series_id").asString
                channel.pid = "root"
                channel.isF = "1"
                channel.streamType = "series"
                channel.streamId = item.get("series_id").asString
                channel.order = nextOrder()
                if (!allow(channel)) continue
                if (seen.add(channel.g + "\u0000" + channel.id)) emit(channel)
            }
        } catch (_: Exception) {
            // Existing partial-result contract is intentional during this refactor.
        }
    }

    /** Missing-only default, not a JsonNull coercion: preserve legacy failure semantics. */
    private fun JsonObject.text(name: String, fallback: String): String =
        if (has(name)) get(name).asString else fallback
}
