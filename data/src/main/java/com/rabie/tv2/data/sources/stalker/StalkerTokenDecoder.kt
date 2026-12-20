package com.rabie.tv2.data.sources.stalker

import org.json.JSONObject;

/** Existing token/random/string shapes; caller owns retry/error policy. */
object StalkerTokenDecoder {
    fun read(response: String): String? {
        val root = JSONObject(response)
        if (!root.has("js")) return null
        val js = root.get("js")
        return when (js) {
            is JSONObject -> when {
                js.has("token") -> js.getString("token")
                js.has("random") -> js.getString("random")
                else -> null
            }
            is String -> js
            else -> null
        }
    }
}
