package com.rabie.tv2.data.sources

import android.net.Uri;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.model.ServerRecord;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;

/** Synchronous fallback lookup. Caller owns scheduling and stale-result admission, not HTTP/JSON. */
class CrossSourceSearch191(private val normalize: (String) -> String,
                           private val ratio: (String, String) -> Float,
                           private val diagnostic: (Exception) -> Unit,
                           private val encode: (String) -> String = { Uri.encode(it) }) {
    fun find(servers: List<ServerRecord>, activeId: String, xtreamType: String, name: String,
             remembered: String, capacity: Int, current: () -> Boolean): List<ChannelRecord> {
        val result = arrayListOf<ChannelRecord>()
        if (name.isEmpty()) return result
        for (pass in 0..1) for (server in servers) {
            if (!current() || result.size >= capacity) return result
            if (pass == 0 && remembered.isNotEmpty() && server.name != remembered) continue
            if (pass == 1 && remembered.isNotEmpty() && server.name == remembered) continue
            if (server.id == activeId || server.type != xtreamType) continue
            var base = server.url.trim()
            if (base.isEmpty() || server.username.isEmpty() || server.password.isEmpty()) continue
            if (!base.startsWith("http")) base = "http://$base"
            while (base.endsWith('/')) base = base.dropLast(1)
            var connection: HttpURLConnection? = null
            try {
                val user = encode(server.username); val password = encode(server.password)
                val api = "$base/player_api.php?username=$user&password=$password&action=get_live_streams&search=${encode(name)}"
                connection = URL(api).openConnection() as HttpURLConnection
                connection.connectTimeout = 7000; connection.readTimeout = 9000
                connection.setRequestProperty("User-Agent", "RabieTV2/1.0")
                if (connection.responseCode != 200) continue
                val body = StringBuilder()
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    var total = 0
                    while (true) {
                        val line = reader.readLine() ?: break
                        body.append(line); total += line.length
                        if (total > 3000000) break
                    }
                }
                if (!body.startsWith("[")) continue
                val entries = JSONArray(body.toString())
                var best = 0f; var id = ""
                for (index in 0 until minOf(entries.length(), 800)) try {
                    val entry = entries.getJSONObject(index)
                    val candidateId = entry.optString("stream_id", "")
                    val candidateName = entry.optString("name", "")
                    if (candidateId.isEmpty() || candidateName.isEmpty()) continue
                    val a = normalize(candidateName).lowercase(); val b = normalize(name).lowercase()
                    val score = if (a == b) 1f else ratio(a, b)
                    if (score > best) { best = score; id = candidateId }
                } catch (error: Exception) { diagnostic(error) }
                if (best >= 0.72f && id.isNotEmpty() && current()) result.add(ChannelRecord().apply {
                    n = name; u = "$base/live/$user/$password/$id.m3u8"; cmd = u; g = server.name
                })
            } catch (error: Exception) { diagnostic(error) }
            finally { try { connection?.disconnect() } catch (error: Exception) { diagnostic(error) } }
        }
        return result
    }
}
