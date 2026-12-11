package com.rabie.tv2.domain.catalogue

import java.io.BufferedReader;
import java.util.regex.Pattern;

/**
 * Streaming playlist parser without Android, Activity, network or storage dependencies.
 * The caller owns the reader, catalogue mutations and order assignment.
 * Legacy177 semantics are retained, including partial results on malformed input.
 */
class M3uPlaylistParser {
    fun attribute(line: String, key: String): String {
        try {
            val quoted = Pattern.compile(key + "=\"([^\"]*)\"", Pattern.CASE_INSENSITIVE).matcher(line)
            if (quoted.find()) return quoted.group(1).trim()
            val unquoted = Pattern.compile(key + "=([^\\s]+)", Pattern.CASE_INSENSITIVE).matcher(line)
            if (unquoted.find()) return unquoted.group(1).trim()
        } catch (_: Exception) {
            // Match the legacy parser's empty-attribute fallback.
        }
        return ""
    }

    fun read(reader: BufferedReader, nextOrder: () -> Int, emit: (M3uRecord) -> Unit) {
        try {
            var pending: M3uRecord? = null
            while (true) {
                val raw = reader.readLine() ?: break
                val line = raw.trim().removePrefix("\uFEFF")
                if (line.contains("#EXTINF:")) {
                    pending = metadata(line, nextOrder)
                } else if (pending != null && line.trim().isNotEmpty() && !line.trim().startsWith("#")) {
                    val url = line.trim()
                    if (isLegacyUrl(url)) {
                        pending.u = url
                        emit(pending)
                        pending = null
                    }
                }
            }
        } catch (_: Exception) {
            // Existing behaviour: keep entries already emitted, then stop parsing.
        }
    }

    private fun metadata(line: String, nextOrder: () -> Int): M3uRecord {
        val item = M3uRecord()
        val lastComma = line.lastIndexOf(",")
        item.n = if (lastComma > 0) line.substring(lastComma + 1).trim() else "Unknown"
        item.g = attribute(line, "group-title").ifEmpty { "عام" }
        item.l = attribute(line, "tvg-logo")
        item.id = if (line.contains("tvg-id=\"")) line.split("tvg-id=\"")[1].split("\"")[0] else ""
        item.pid = if (line.contains("parent-id=\"")) line.split("parent-id=\"")[1].split("\"")[0] else "root"
        item.isF = if (line.contains("is-folder=\"")) line.split("is-folder=\"")[1].split("\"")[0] else "0"

        var type = attribute(line, "r-type")
        if (type.isEmpty()) type = attribute(line, "type")
        if (type.isEmpty()) type = attribute(line, "stream-type")
        if (type.isNotEmpty()) item.streamType = type.toLowerCase()

        val seriesId = attribute(line, "series-id")
        if (seriesId.isNotEmpty()) item.movieId = seriesId
        val season = attribute(line, "season-number")
        if (season.isNotEmpty()) {
            item.seasonId = season
            if (item.streamType.isEmpty()) item.streamType = "episode"
        }
        if (item.pid != "root" && item.streamType.isEmpty()) item.streamType = "episode"
        item.order = nextOrder()
        return item
    }

    private fun isLegacyUrl(url: String): Boolean =
        url.startsWith("http") || url.startsWith("rtmp") || url.startsWith("rtsp") ||
            url.startsWith("mms") || url.startsWith("magnet") || url.startsWith("file") || url.contains("://")
}
