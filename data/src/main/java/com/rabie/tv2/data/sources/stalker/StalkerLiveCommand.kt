package com.rabie.tv2.data.sources.stalker

import org.json.JSONObject;

/** Ultimate o6.f.c's empty-command alternate-URL selection, without its exception hazards. */
object StalkerLiveCommand {
    fun read(item: JSONObject): String {
        val primary = if (item.isNull("cmd")) "" else item.optString("cmd", "")
        if (primary.isNotEmpty()) return primary
        val alternatives = item.optJSONArray("cmds") ?: return ""
        var command = ""
        for (i in 0 until alternatives.length()) {
            val next = alternatives.optJSONObject(i)?.optString("url", "").orEmpty()
            if (next.isNotBlank()) command = next
        }
        return command
    }
}
