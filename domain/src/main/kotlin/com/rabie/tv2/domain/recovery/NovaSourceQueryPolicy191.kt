package com.rabie.tv2.domain.recovery

/** Pure fallback candidate ordering for Nova live-source requests. */
object NovaSourceQueryPolicy191 {
    fun hiddenHostCandidate(origin: String, serverUrl: String, port: Int): String? {
        if (serverUrl.isEmpty() || port <= 0) return null
        val candidate = serverUrl + ":" + port
        return candidate.takeIf { it != origin && !it.startsWith("192.168") }
    }

    fun candidates(command: String, alternateFormat: String?, hiddenHost: String): List<String> {
        val result = arrayListOf(command)
        if (!alternateFormat.isNullOrEmpty() && alternateFormat != command) result.add(alternateFormat)

        try {
            if (command.startsWith("http://")) {
                val authorityAndPath = command.substring(7)
                val slash = authorityAndPath.indexOf('/')
                val hostAndPort = if (slash >= 0) authorityAndPath.substring(0, slash) else authorityAndPath
                val path = if (slash >= 0) authorityAndPath.substring(slash) else ""
                val port = hostAndPort.lastIndexOf(':')
                val bareHost = if (port > 0) hostAndPort.substring(0, port) else hostAndPort
                val https = "https://" + bareHost + path
                if (https != command && !result.contains(https)) result.add(https)
            }
        } catch (_: Exception) {
            // Retain earlier candidates if this optional variant cannot be constructed.
        }

        try {
            if (hiddenHost.isNotEmpty()) {
                val hidden = command.replaceFirst(Regex("^https?://[^/]+/"), "http://" + hiddenHost + "/")
                if (hidden != command && !result.contains(hidden)) result.add(hidden)
            }
        } catch (_: Exception) {
            // Hidden-host probing is optional and must not discard primary candidates.
        }
        return result
    }
}
