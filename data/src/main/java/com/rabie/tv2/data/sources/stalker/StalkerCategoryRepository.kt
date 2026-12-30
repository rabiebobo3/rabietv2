package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONArray;
import org.json.JSONObject;
import com.rabie.tv2.domain.sources.StalkerApiUrl

/** Existing Stalker category requests and mapping, separated from screen state and Volley. */
class StalkerCategoryRepository(
    private val transport: TextRequestTransport,
    private val valid: () -> Boolean = { true }
) {
    enum class Kind(val type: String) { LIVE("itv"), MOVIE("vod"), SERIES("series") }

    fun load(basePath: String?, kind: Kind, target: () -> MutableMap<String, String>, onComplete: () -> Unit) {
        if (!valid()) return
        val action = if (kind == Kind.LIVE) "get_genres" else "get_categories"
        val url = com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(basePath) + "?type=" + kind.type + "&action=" + action + "&JsHttpRequest=1-xml"
        transport.get(url, { response ->
            if (valid()) {
                decode(response, kind, target)
                if (valid()) onComplete()
            }
        }, { if (valid()) onComplete() })
    }

    /** Keep repository activation checks while sharing the pure response decoder. */
    fun decode(response: String, kind: Kind, target: () -> MutableMap<String, String>) =
        decodeResponse(response, kind, valid, target)

    companion object {
        /** Decode only. No transport, screen, session renewal or callback completion ownership.
         * Target remains lazy; partial results and validity checkpoints retain their order. */
        fun decodeResponse(response: String, kind: Kind, valid: () -> Boolean = { true },
                           target: () -> MutableMap<String, String>) {
        if (!valid()) return
        try {
            val js = JSONObject(response).get("js")
            var array: JSONArray? = null
            if (js is JSONArray) array = js
            else if (js is JSONObject) {
                if (js.has("data")) array = js.getJSONArray("data")
                else if (kind != Kind.LIVE && js.has("categories")) array = js.getJSONArray("categories")
            }
            if (array != null) for (index in 0 until array.length()) {
                if (!valid()) return
                val item = array.getJSONObject(index)
                val id: String? = if (kind == Kind.LIVE) item.optString("id", "") else item.getString("id")
                val title: String = when (kind) {
                    Kind.LIVE -> item.optString("title", item.optString("category_name", "عام"))
                    Kind.MOVIE -> item.optString("title", item.optString("category_name", "قسم"))
                    Kind.SERIES -> item.optString("category_name", item.optString("title", "مسلسلات"))
                }
                if (kind != Kind.LIVE || !id.isNullOrEmpty()) {
                    val destination = target()
                    if (!valid()) return
                    destination[id ?: ""] = title
                }
            }
        } catch (_: Exception) {
            // Same partial-result policy as the original response listeners.
        }
    }
    }
}
