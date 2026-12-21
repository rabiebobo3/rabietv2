package com.rabie.tv2.data.repositories

import android.net.Uri
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.search.CrossSourceSearchCancellation191
import com.rabie.tv2.domain.search.CrossSourceSearchPort191
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Synchronous fallback lookup. The caller owns the worker thread and generation admission;
 * this object owns the currently-open HTTP resource so invalidation can stop it immediately.
 */
class CrossSourceSearch191(
    private val normalize: (String) -> String,
    private val ratio: (String, String) -> Float,
    private val diagnostic: (Exception) -> Unit,
    private val encode: (String) -> String = { Uri.encode(it) }
) : CrossSourceSearchPort191 {
    class Cancellation : CrossSourceSearchCancellation191 {
        private class ActiveRequest(val sourceId: String, val connection: HttpURLConnection) {
            @Volatile var input: InputStream? = null
        }
        private val cancelled = AtomicBoolean(false)
        private val cancelledSources = java.util.Collections.newSetFromMap(
            java.util.concurrent.ConcurrentHashMap<String, Boolean>()
        )
        private val active = AtomicReference<ActiveRequest?>(null)

        override fun cancel() {
            if (cancelled.compareAndSet(false, true)) stop(active.getAndSet(null))
        }

        private fun closeAsync(input: InputStream) {
            // Closing a stream concurrently with a pending read can block on some URLConnection
            // implementations, so cancellation must never perform this close on its caller.
            Thread({ try { input.close() } catch (_: Exception) { } }, "search-cancel-close").apply {
                isDaemon = true
                start()
            }
        }

        private fun stop(request: ActiveRequest?) {
            if (request == null) return
            // Disconnect first: closing a stream on a thread blocked in readLine() may itself
            // wait for that read on some HttpURLConnection implementations.
            try { request.connection.disconnect() } catch (_: Exception) { }
            request.input?.let(::closeAsync)
        }

        /** Cancels one provider request without invalidating the other providers in this search. */
        override fun cancelSource(sourceId: String) {
            if (sourceId.isEmpty()) return
            cancelledSources.add(sourceId)
            val request = active.get()
            if (request != null && request.sourceId == sourceId && active.compareAndSet(request, null)) stop(request)
        }

        override fun isCancelled(): Boolean = cancelled.get()
        override fun isSourceCancelled(sourceId: String): Boolean = cancelledSources.contains(sourceId)

        internal fun attach(sourceId: String, connection: HttpURLConnection): Boolean {
            if (cancelled.get() || isSourceCancelled(sourceId)) return false
            val request = ActiveRequest(sourceId, connection)
            active.set(request)
            if (cancelled.get() || isSourceCancelled(sourceId)) {
                if (active.compareAndSet(request, null)) stop(request)
                return false
            }
            return true
        }

        internal fun attachInput(sourceId: String, connection: HttpURLConnection, input: InputStream): Boolean {
            val request = active.get()
            if (request == null || request.sourceId != sourceId || request.connection !== connection || cancelled.get() || isSourceCancelled(sourceId)) {
                closeAsync(input)
                return false
            }
            request.input = input
            if (cancelled.get() || isSourceCancelled(sourceId) || active.get() !== request) {
                stop(request)
                return false
            }
            return true
        }

        internal fun detach(sourceId: String, connection: HttpURLConnection) {
            val request = active.get()
            if (request != null && request.sourceId == sourceId && request.connection === connection) active.compareAndSet(request, null)
        }
    }

    override fun newCancellation(): CrossSourceSearchCancellation191 = Cancellation()

    override fun find(
        servers: List<ServerRecord>, activeId: String, xtreamType: String, name: String,
        remembered: String, capacity: Int, cancellation: CrossSourceSearchCancellation191,
        current: () -> Boolean
    ): List<ChannelRecord> = find(
        servers, activeId, xtreamType, name, remembered, capacity,
        cancellation as? Cancellation ?: error("Cancellation must be created by this Data adapter"), current
    )

    fun find(
        servers: List<ServerRecord>, activeId: String, xtreamType: String, name: String,
        remembered: String, capacity: Int, cancellation: Cancellation = Cancellation(),
        current: () -> Boolean
    ): List<ChannelRecord> {
        val result = arrayListOf<ChannelRecord>()
        if (name.isEmpty() || capacity <= 0 || !isCurrent(current, cancellation)) return result

        // With no remembered server there is only one pass; otherwise search the remembered
        // server first and then every other server exactly once.
        val passes = if (remembered.isNotEmpty()) 0..1 else 1..1
        for (pass in passes) for (server in servers) {
            if (!isCurrent(current, cancellation) || result.size >= capacity) return result
            if (cancellation.isSourceCancelled(server.id)) continue
            if (pass == 0 && remembered.isNotEmpty() && server.name != remembered) continue
            if (pass == 1 && remembered.isNotEmpty() && server.name == remembered) continue
            if (server.id == activeId || server.type != xtreamType) continue

            var base = server.url.trim()
            if (base.isEmpty() || server.username.isEmpty() || server.password.isEmpty()) continue
            if (!base.startsWith("http")) base = "http://$base"
            while (base.endsWith('/')) base = base.dropLast(1)

            var connection: HttpURLConnection? = null
            try {
                if (!isCurrent(current, cancellation)) return result
                val user = encode(server.username)
                val password = encode(server.password)
                val api = "$base/player_api.php?username=$user&password=$password&action=get_live_streams&search=${encode(name)}"
                connection = URL(api).openConnection() as HttpURLConnection
                connection.connectTimeout = 7000
                connection.readTimeout = 9000
                connection.setRequestProperty("User-Agent", "RabieTV2/1.0")
                if (!cancellation.attach(server.id, connection)) {
                    if (cancellation.isCancelled()) return result
                    continue
                }
                if (!isSourceCurrent(current, cancellation, server.id)) continue
                if (connection.responseCode != 200) continue

                val body = StringBuilder()
                val responseStream = connection.inputStream
                if (!cancellation.attachInput(server.id, connection, responseStream)) {
                    if (cancellation.isCancelled()) return result
                    continue
                }
                responseStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    var total = 0
                    while (isSourceCurrent(current, cancellation, server.id)) {
                        val line = reader.readLine() ?: break
                        body.append(line)
                        total += line.length
                        if (total > MAX_RESPONSE_CHARS) break
                    }
                }
                if (!isSourceCurrent(current, cancellation, server.id) || body.isEmpty() || body[0] != '[') continue

                // Decode one JSON object at a time. JSONArray(body) eagerly parses the entire
                // response and cannot observe cancellation between entries.
                val tokener = JSONTokener(body.toString())
                if (tokener.nextClean() != '[') continue
                var best = 0f
                var bestId = ""
                var count = 0
                var delimiter = tokener.nextClean()
                while (delimiter != ']' && count < MAX_ENTRIES && isSourceCurrent(current, cancellation, server.id)) {
                    if (delimiter == ',') delimiter = tokener.nextClean()
                    if (delimiter == ']') break
                    if (delimiter == '\u0000') break
                    // nextClean() consumed the first character; restore it for nextValue().
                    tokener.back()
                    val value = tokener.nextValue()
                    count++
                    if (!isSourceCurrent(current, cancellation, server.id)) break
                    if (value is JSONObject) {
                        val candidateId = value.optString("stream_id", "")
                        val candidateName = value.optString("name", "")
                        if (candidateId.isNotEmpty() && candidateName.isNotEmpty()) {
                            val a = normalize(candidateName).lowercase()
                            val b = normalize(name).lowercase()
                            val score = if (a == b) 1f else ratio(a, b)
                            if (score > best) { best = score; bestId = candidateId }
                        }
                    }
                    if (!isSourceCurrent(current, cancellation, server.id)) break
                    delimiter = tokener.nextClean()
                }

                if (isSourceCurrent(current, cancellation, server.id) && best >= MATCH_THRESHOLD && bestId.isNotEmpty()) {
                    val item = ChannelRecord().apply {
                        n = name
                        u = "$base/live/$user/$password/$bestId.m3u8"
                        cmd = u
                        g = server.name
                    }
                    // Final admission is adjacent to the shared result mutation.
                    if (isSourceCurrent(current, cancellation, server.id)) result.add(item)
                }
            } catch (error: Exception) {
                if (isCurrent(current, cancellation) && !cancellation.isSourceCancelled(server.id)) diagnostic(error)
            } finally {
                try {
                    connection?.let { cancellation.detach(server.id, it); it.disconnect() }
                } catch (error: Exception) {
                    if (isCurrent(current, cancellation)) diagnostic(error)
                }
            }
        }
        return result
    }

    private fun isCurrent(current: () -> Boolean, cancellation: Cancellation): Boolean =
        !cancellation.isCancelled() && try { current() } catch (_: Exception) { false }

    private fun isSourceCurrent(current: () -> Boolean, cancellation: Cancellation, sourceId: String): Boolean =
        isCurrent(current, cancellation) && !cancellation.isSourceCancelled(sourceId)

    private companion object {
        const val MAX_RESPONSE_CHARS = 3_000_000
        const val MAX_ENTRIES = 800
        const val MATCH_THRESHOLD = 0.72f
    }
}
