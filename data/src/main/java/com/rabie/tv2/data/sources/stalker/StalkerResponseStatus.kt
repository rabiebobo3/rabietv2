package com.rabie.tv2.data.sources.stalker

import org.json.JSONObject;
/** An error field is a value, not a presence flag. Never accept a positive denial. */
object StalkerResponseStatus {
    fun hasError(js: JSONObject): Boolean {
        val value = js.opt("error")
        if (value == null || value == JSONObject.NULL || value == false) return false
        if (value is Number) return value.toDouble() != 0.0
        val text = value.toString().trim()
        return text.isNotEmpty() && text != "0" && !text.equals("false", true) && !text.equals("null", true)
    }
}
