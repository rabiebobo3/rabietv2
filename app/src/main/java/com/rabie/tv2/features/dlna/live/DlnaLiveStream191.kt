package com.rabie.tv2.features.dlna.live

import com.rabie.tv2.presentation.adapters.*

import com.rabie.tv2.domain.dlna.DlnaHlsPlaylistPolicy191

/** Live protocol/piping independent of Activity. Existing timing/segment behavior is preserved. */
class DlnaLiveStream191(
    private val open: (String, String) -> java.net.HttpURLConnection,
    private val diagnostics: (Exception) -> Unit = {},
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val sleep: (Long) -> Unit = { Thread.sleep(it) }
) {
    fun serve(cl: java.net.Socket) {
        try {
            cl.setSoTimeout(8000)
            val ins = cl.getInputStream()
            val head = ByteArray(4096)
            var hl = 0
            while (hl < head.size) {
                val r = ins.read()
                if (r < 0) break
                head[hl] = r.toByte()
                hl++
                if (hl >= 4 && String(head, hl - 4, 4) == "\r\n\r\n") break
            }
            val req = String(head, 0, hl)
            var u = ""
            val gi = req.indexOf("GET /ts?u=")
            if (gi >= 0) {
                val sp = req.indexOf(' ', gi + 10)
                if (sp > gi) u = java.net.URLDecoder.decode(req.substring(gi + 10, sp), "UTF-8")
            }
            val out = cl.getOutputStream()
            if (u.isEmpty()) {
                out.write("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n".toByteArray())
                out.flush()
                return
            }
            out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n".toByteArray())
            out.flush()
            val low = u.lowercase()
            if (low.contains(".m3u8")) pipeHls(u, out) else pipeRaw(u, out)
            out.flush()
        } catch (e: Exception) {
            diagnostics(e)
        }
    }

    private fun pipeConnection(c: java.net.HttpURLConnection, out: java.io.OutputStream) {
        try {
            c.inputStream.use { input ->
                val buffer = ByteArray(16384)
                while (!DlnaProxyServer191.cancelled()) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    out.write(buffer, 0, count)
                    out.flush()
                }
            }
        } finally {
            DlnaProxyServer191.release(c)
        }
    }

    fun pipeRaw(u: String, out: java.io.OutputStream) {
        try {
            pipeConnection(DlnaProxyServer191.track(open(u, u)), out)
        } catch (e: Exception) {
            diagnostics(e)
        }
    }

    fun pipeHls(u: String, out: java.io.OutputStream) {
        try {
            var plUrl = u
            val seen = java.util.HashSet<String>()
            val t0 = clock()
            var fails = 0
            while (!DlnaProxyServer191.cancelled() && clock() - t0 < 6L * 3600000L) {
                try {
                    val c = DlnaProxyServer191.track(open(u, plUrl))
                    val txt = try {
                        plUrl = c.url.toString()
                        c.inputStream.bufferedReader().use { it.readText() }
                    } finally {
                        DlnaProxyServer191.release(c)
                    }
                    fails = 0
                    val variant = DlnaHlsPlaylistPolicy191.selectVariant(txt, plUrl)
                    if (variant != null) {
                        if (variant.isEmpty()) break
                        plUrl = variant
                        continue
                    }
                    val media = DlnaHlsPlaylistPolicy191.parseMediaSegments(txt, plUrl, seen) { eT -> diagnostics(eT) }
                    for (abs in media.segments) {
                        if (DlnaProxyServer191.cancelled()) break
                        pipeConnection(DlnaProxyServer191.track(open(u, abs)), out)
                    }
                    if (media.ended) break
                    sleep((media.targetDurationSeconds * 500).toLong())
                } catch (eF: Exception) {
                    if (DlnaProxyServer191.cancelled()) break
                    fails++
                    if (fails > 25) break
                    try {
                        sleep(1200)
                    } catch (eS: Exception) {
                        diagnostics(eS)
                    }
                }
            }
        } catch (e: Exception) {
            diagnostics(e)
        }
    }
}
