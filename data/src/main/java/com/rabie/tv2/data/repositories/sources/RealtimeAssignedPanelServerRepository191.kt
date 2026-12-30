package com.rabie.tv2.data.repositories.sources

import com.rabie.tv2.domain.sources.AssignedPanelServer191
import com.rabie.tv2.domain.sources.AssignedPanelServerRepository191
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import org.json.JSONObject

/** Resolves the account's current Firebase assignment without depending on screen/UI classes. */
class RealtimeAssignedPanelServerRepository191(
    private val baseUrl: String = DEFAULT_BASE_URL
) : AssignedPanelServerRepository191 {
    override fun fetchAssigned(username: String, fallbackName: String): AssignedPanelServer191 {
        val accountName = username.trim()
        if (accountName.isBlank()) throw IOException("Missing panel account")

        val account = fetchNode("users", accountName) ?: throw IOException("Panel account missing")
        val blocked = account.optString("blocked", "").lowercase(Locale.ROOT)
        if (blocked in setOf("true", "1")) throw IOException("Panel account blocked")

        val remoteId = account.optString("server_id", "").trim()
        if (remoteId.isBlank()) throw IOException("Panel assignment missing")
        val server = fetchNode("servers", remoteId)
            ?: (if (remoteId.matches(Regex("\\d+"))) fetchNode("servers", "server$remoteId") else null)
            ?: throw IOException("Panel server missing")

        val protocol = when (server.optString("type", "xtream").lowercase(Locale.ROOT)) {
            "xtream" -> AssignedPanelServer191.Protocol.XTREAM
            "mac" -> AssignedPanelServer191.Protocol.MAC
            "m3u" -> AssignedPanelServer191.Protocol.M3U
            else -> throw IOException("Unsupported panel server")
        }
        val url = server.optString("url", "").ifBlank { server.optString("portal", "") }
        if (url.isBlank()) throw IOException("Empty panel server")

        return AssignedPanelServer191(
            remoteId = remoteId,
            name = server.optString("name", fallbackName),
            url = url,
            username = server.optString("username", ""),
            password = server.optString("password", ""),
            mac = server.optString("mac", ""),
            protocol = protocol
        )
    }

    private fun fetchNode(node: String, id: String): JSONObject? {
        val encodedId = URLEncoder.encode(id, "UTF-8")
        val endpoint = baseUrl.trimEnd('/') + "/$node/$encodedId.json"
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.useCaches = false
            connection.setRequestProperty("Cache-Control", "no-cache")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("Panel HTTP error")
            val text = connection.inputStream.bufferedReader().use { reader ->
                val buffer = CharArray(MAX_RESPONSE_CHARS + 1)
                var size = 0
                while (size < buffer.size) {
                    val count = reader.read(buffer, size, buffer.size - size)
                    if (count < 0) break
                    size += count
                }
                if (size > MAX_RESPONSE_CHARS) throw IOException("Panel response too large")
                String(buffer, 0, size)
            }
            return if (text.trim() == "null") null else JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val DEFAULT_BASE_URL = "https://rabiepro-bb7e9-default-rtdb.firebaseio.com"
        const val CONNECT_TIMEOUT_MS = 10_000
        const val READ_TIMEOUT_MS = 12_000
        const val MAX_RESPONSE_CHARS = 65_536
    }
}
