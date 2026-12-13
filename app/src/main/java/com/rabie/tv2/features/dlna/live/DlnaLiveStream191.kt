package com.rabie.tv2.features.dlna.live
import com.rabie.tv2.presentation.adapters.*

/** Live protocol/piping independent of Activity. Existing timing/segment behavior is preserved. */
class DlnaLiveStream191(
    private val open: (String, String) -> java.net.HttpURLConnection,
    private val diagnostics: (Exception) -> Unit = {},
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val sleep: (Long) -> Unit = { Thread.sleep(it) }
) {
fun serve(cl: java.net.Socket) { try { cl.setSoTimeout(8000); var ins: java.io.InputStream = cl.getInputStream(); var head: ByteArray = ByteArray(4096); var hl: Int = 0; var b: Int = 0
while (hl < head.size) { var r: Int = ins.read(); if (r < 0) break; head[hl] = r.toByte(); hl++; if (hl >= 4 && String(head, hl - 4, 4).equals("\r\n\r\n")) break }
var req: String = String(head, 0, hl); var u: String = ""
var gi: Int = req.indexOf("GET /ts?u=")
if (gi >= 0) { var sp: Int = req.indexOf(' ', gi + 10); if (sp > gi) u = java.net.URLDecoder.decode(req.substring(gi + 10, sp), "UTF-8") }
var out: java.io.OutputStream = cl.getOutputStream()
if (u.isEmpty()) { out.write("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n".toByteArray()); out.flush(); return }
out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n".toByteArray()); out.flush()
var low: String = u.toLowerCase()
if (low.contains(".m3u8")) pipeHls(u, out) else pipeRaw(u, out)
out.flush() } catch (e: Exception) { diagnostics(e) } }
private fun pipeConnection(c: java.net.HttpURLConnection, out: java.io.OutputStream) {
    try {
        c.inputStream.use { input ->
            val buffer = ByteArray(16384)
            while (!DlnaProxyServer191.cancelled()) {
                val count = input.read(buffer)
                if (count < 0) break
                out.write(buffer, 0, count); out.flush()
            }
        }
    } finally { DlnaProxyServer191.release(c) }
}
fun pipeRaw(u: String, out: java.io.OutputStream) {
    try { pipeConnection(DlnaProxyServer191.track(open(u, u)), out) }
    catch (e: Exception) { diagnostics(e) }
}
fun pipeHls(u: String, out: java.io.OutputStream) { try { var plUrl: String = u; var seen: java.util.HashSet<String> = java.util.HashSet(); var t0: Long = clock(); var fails: Int = 0
while (!DlnaProxyServer191.cancelled() && clock() - t0 < 6L * 3600000L) { try { val c = DlnaProxyServer191.track(open(u, plUrl)); val txt = try { plUrl = c.url.toString(); c.inputStream.bufferedReader().use { it.readText() } } finally { DlnaProxyServer191.release(c) }; fails = 0
if (txt.contains("#EXT-X-STREAM-INF")) { var pick: String = ""; var pending: Boolean = false; var ls2: Array<String> = txt.split("\n").toTypedArray()
for (ln2 in ls2) { var t2: String = ln2.trim(); if (t2.startsWith("#EXT-X-STREAM-INF")) { pending = true } else if (!t2.isEmpty() && !t2.startsWith("#") && pending) { pick = t2; break } }
if (pick.isEmpty()) break
if (!pick.startsWith("http")) { var ui2: java.net.URI = java.net.URI(plUrl); var bs2: String = ui2.getScheme() + "://" + ui2.getHost() + (if (ui2.getPort() > 0) ":" + ui2.getPort() else ""); pick = (if (pick.startsWith("/")) bs2 + pick else bs2 + ui2.getPath().substring(0, ui2.getPath().lastIndexOf('/') + 1) + pick) }
plUrl = pick; continue }
var target: Int = 6; var segs: MutableList<String> = ArrayList()
var ls: Array<String> = txt.split("\n").toTypedArray()
for (ln in ls) { var t: String = ln.trim(); if (t.isEmpty() || t.startsWith("#")) { if (t.startsWith("#EXT-X-TARGETDURATION:")) { try { target = t.substring(22).trim().toIntOrNull() ?: 6 } catch (eT: Exception) { diagnostics(eT) } }; continue }
if (seen.contains(t)) continue; seen.add(t); segs.add(t) }
for (sg in segs) { if (DlnaProxyServer191.cancelled()) break; var abs: String = sg
if (!abs.startsWith("http")) { var ui: java.net.URI = java.net.URI(plUrl); var bs: String = ui.getScheme() + "://" + ui.getHost() + (if (ui.getPort() > 0) ":" + ui.getPort() else ""); abs = (if (abs.startsWith("/")) bs + abs else bs + ui.getPath().substring(0, ui.getPath().lastIndexOf('/') + 1) + abs) }
pipeConnection(DlnaProxyServer191.track(open(u, abs)), out) }
if (txt.contains("#EXT-X-ENDLIST")) break
sleep((target * 500).toLong()) } catch (eF: Exception) { if (DlnaProxyServer191.cancelled()) break; fails++; if (fails > 25) break; try { sleep(1200) } catch (eS: Exception) { diagnostics(eS) } } } } catch (e: Exception) { diagnostics(e) } }

}
