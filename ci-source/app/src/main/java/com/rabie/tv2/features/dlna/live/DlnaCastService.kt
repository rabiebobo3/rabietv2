package com.rabie.tv2

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

class DlnaCastService : Service() {
    companion object {
        val proxy191 = com.rabie.tv2.features.dlna.live.DlnaProxyServer191 { error ->
            com.rabie.tv2.core.diagnostics.Diag.swallowed(error)
        }
        var lastCtrl: String = ""
        var lastSvc: String = "urn:schemas-upnp-org:service:AVTransport:1"
        var lastTitle: String = ""
        var wake: PowerManager.WakeLock? = null
        private var wifi: android.net.wifi.WifiManager.WifiLock? = null

        fun lanIp(): String { try { var e: java.util.Enumeration<java.net.NetworkInterface> = java.net.NetworkInterface.getNetworkInterfaces(); while (e.hasMoreElements()) { var nif: java.net.NetworkInterface = e.nextElement(); var ae: java.util.Enumeration<java.net.InetAddress> = nif.getInetAddresses(); while (ae.hasMoreElements()) { var ad: java.net.InetAddress = ae.nextElement(); if (!ad.isLoopbackAddress() && (ad is java.net.Inet4Address)) { var st: String = ad.getHostAddress(); if (st.startsWith("192.168.") || st.startsWith("10.") || st.startsWith("172.")) return st } } } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; return "" }

        fun ensureProxy(ctx: Context): Int = try {
            proxy191.start { client -> serve(client) }
        } catch (error: Exception) {
            com.rabie.tv2.core.diagnostics.Diag.swallowed(error)
            proxy191.port
        }

        fun proxyUrl(u: String): String = proxy191.url(u, lanIp())

        fun startCast(ctx: Context, title: String, ctrl: String, svc: String) { try { lastTitle = title; if (!ctrl.isEmpty()) lastCtrl = ctrl; if (!svc.isEmpty()) lastSvc = svc
var it2: Intent = Intent(ctx, DlnaCastService::class.java); it2.setAction("START")
if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(it2) else ctx.startService(it2) } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }

        fun stopCast(ctx: Context) { try { var lc: String = lastCtrl; var ls: String = lastSvc
Thread({ try { if (!lc.isEmpty()) { var H: String = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:Stop xmlns:u=\"" + ls + "\"><InstanceID>0</InstanceID></u:Stop></s:Body></s:Envelope>"; var c: java.net.HttpURLConnection = com.rabie.tv2.features.dlna.live.DlnaProxyServer191.track(java.net.URL(lc).openConnection() as java.net.HttpURLConnection); c.setRequestMethod("POST"); c.setConnectTimeout(2500); c.setReadTimeout(2500); c.setDoOutput(true); c.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\""); c.setRequestProperty("SOAPAction", "\"" + ls + "#Stop\""); var os: java.io.OutputStream = c.getOutputStream(); os.write(H.toByteArray()); os.close(); try { c.getInputStream().close() } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }; com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(c) } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }).start()
var it3: Intent = Intent(ctx, DlnaCastService::class.java); it3.setAction("STOP"); try { ctx.startService(it3) } catch (e3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e3) } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }

        private fun openFollow(u: String): java.net.HttpURLConnection {
            var current = u
            for (hop in 0..4) {
                val connection = com.rabie.tv2.features.dlna.live.DlnaProxyServer191.track(
                    java.net.URL(current).openConnection() as java.net.HttpURLConnection
                )
                connection.setConnectTimeout(8000); connection.setReadTimeout(12000)
                connection.setInstanceFollowRedirects(false)
                connection.setRequestProperty("User-Agent", "Lavf/58.29.100")
                connection.setRequestProperty("Accept", "*/*")
                val code = try { connection.getResponseCode() } catch (error: Exception) {
                    com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(connection)
                    throw error
                }
                if (code !in listOf(301, 302, 303, 307, 308)) return connection
                val location = connection.getHeaderField("Location")
                com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(connection)
                if (location.isNullOrEmpty()) throw java.io.IOException("Redirect without location")
                val redirected = java.net.URL(java.net.URL(current), location)
                if (java.net.URL(current).protocol.equals("https", true) && redirected.protocol.equals("http", true))
                    throw java.io.IOException("TLS downgrade blocked")
                current = redirected.toString()
            }
            throw java.io.IOException("Too many redirects")
        }
        private fun mime(u: String): String { try { var t: String = u.toLowerCase(); if (t.contains(".m3u8")) return "application/vnd.apple.mpegurl"; return "video/mp2t" } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; return "video/mp2t" }

        private fun serve(cl: java.net.Socket) { try { cl.setSoTimeout(8000); var ins: java.io.InputStream = cl.getInputStream(); var head: ByteArray = ByteArray(4096); var hl: Int = 0
while (hl < head.size) { var r: Int = ins.read(); if (r < 0) break; head[hl] = r.toByte(); hl++; if (hl >= 4 && String(head, hl - 4, 4).equals("\r\n\r\n")) break }
var req: String = String(head, 0, hl); var u: String = ""
var gi: Int = req.indexOf("GET /ts?u=")
if (gi >= 0) { var sp: Int = req.indexOf(' ', gi + 10); if (sp > gi) u = java.net.URLDecoder.decode(req.substring(gi + 10, sp), "UTF-8") }
var out: java.io.OutputStream = cl.getOutputStream()
if (u.isEmpty()) { out.write("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n".toByteArray()); out.flush(); return }
out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n".toByteArray()); out.flush()
if (req.startsWith("HEAD")) { out.flush(); return }
var low: String = u.toLowerCase()
if (low.contains(".m3u8")) pipeHls(u, out) else pipeRaw(u, out)
out.flush() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }

        private fun copyStream191(c: java.net.HttpURLConnection, out: java.io.OutputStream): Boolean {
            var got = false
            try {
                c.inputStream.use { input ->
                    val buffer = ByteArray(32768)
                    while (!com.rabie.tv2.features.dlna.live.DlnaProxyServer191.cancelled()) {
                        val n = input.read(buffer); if (n < 0) break
                        out.write(buffer, 0, n); out.flush(); got = true
                    }
                }
                return got
            } finally { com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(c) }
        }
        private fun pipeRaw(u: String, out: java.io.OutputStream) {
            val t0 = System.currentTimeMillis(); var retries = 0
            while (!com.rabie.tv2.features.dlna.live.DlnaProxyServer191.cancelled() && System.currentTimeMillis() - t0 < 6L * 3600000L) {
                try { if (copyStream191(openFollow(u), out)) retries = 0 } catch (e: Exception) { retries++ }
                if (retries > 60 || com.rabie.tv2.features.dlna.live.DlnaProxyServer191.cancelled()) break
                try { Thread.sleep(700) } catch (e: InterruptedException) { Thread.currentThread().interrupt(); break }
            }
        }

        private fun pipeHls(u: String, out: java.io.OutputStream) { try { var plUrl: String = u; var seen: java.util.HashSet<String> = java.util.HashSet(); var t0: Long = System.currentTimeMillis(); var fails: Int = 0
while (!com.rabie.tv2.features.dlna.live.DlnaProxyServer191.cancelled() && System.currentTimeMillis() - t0 < 6L * 3600000L) { try { val c = openFollow(plUrl); val txt = try { c.inputStream.bufferedReader().use { it.readText() } } finally { com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(c) }; fails = 0
if (txt.contains("#EXT-X-STREAM-INF")) { var pick: String = ""; var pending: Boolean = false; var ls2: Array<String> = txt.split("\n").toTypedArray()
for (ln2 in ls2) { var t2: String = ln2.trim(); if (t2.startsWith("#EXT-X-STREAM-INF")) { pending = true } else if (!t2.isEmpty() && !t2.startsWith("#") && pending) { pick = t2; break } }
if (pick.isEmpty()) break
if (!pick.startsWith("http")) { var ui2: java.net.URI = java.net.URI(plUrl); var bs2: String = ui2.getScheme() + "://" + ui2.getHost() + (if (ui2.getPort() > 0) ":" + ui2.getPort() else ""); pick = (if (pick.startsWith("/")) bs2 + pick else bs2 + ui2.getPath().substring(0, ui2.getPath().lastIndexOf('/') + 1) + pick) }
plUrl = pick; continue }
var target: Int = 6; var segs: MutableList<String> = ArrayList()
var ls: Array<String> = txt.split("\n").toTypedArray()
for (ln in ls) { var t: String = ln.trim(); if (t.isEmpty() || t.startsWith("#")) { if (t.startsWith("#EXT-X-TARGETDURATION:")) { try { target = t.substring(22).trim().toIntOrNull() ?: 6 } catch (eT: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eT) } }; continue }
if (seen.contains(t)) continue; seen.add(t); segs.add(t) }
if (segs.size > 1) { for (pp in 1..2) { if (com.rabie.tv2.features.dlna.live.DlnaProxyServer191.cancelled()) break; try { var sgP: String = segs.get(pp); var absP: String = sgP; if (!absP.startsWith("http")) { var uiP: java.net.URI = java.net.URI(plUrl); var bsP: String = uiP.getScheme() + "://" + uiP.getHost() + (if (uiP.getPort() > 0) ":" + uiP.getPort() else ""); absP = (if (absP.startsWith("/")) bsP + absP else bsP + uiP.getPath().substring(0, uiP.getPath().lastIndexOf('/') + 1) + absP) }; var cP: java.net.HttpURLConnection = com.rabie.tv2.features.dlna.live.DlnaProxyServer191.track(java.net.URL(absP).openConnection() as java.net.HttpURLConnection); cP.setConnectTimeout(6000); cP.setReadTimeout(8000); cP.setRequestProperty("User-Agent", "Lavf/58.29.100"); copyStream191(cP, out) } catch (eP2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eP2) } } }
for (sg in segs) { if (com.rabie.tv2.features.dlna.live.DlnaProxyServer191.cancelled()) break; var abs: String = sg
if (!abs.startsWith("http")) { var ui: java.net.URI = java.net.URI(plUrl); var bs: String = ui.getScheme() + "://" + ui.getHost() + (if (ui.getPort() > 0) ":" + ui.getPort() else ""); abs = (if (abs.startsWith("/")) bs + abs else bs + ui.getPath().substring(0, ui.getPath().lastIndexOf('/') + 1) + abs) }
copyStream191(openFollow(abs), out) }
if (txt.contains("#EXT-X-ENDLIST")) break
var wT: Int = (if (target > 2) target / 2 else 1); Thread.sleep((wT * 1000).toLong()) } catch (eF: Exception) { if (com.rabie.tv2.features.dlna.live.DlnaProxyServer191.cancelled()) break; fails++; if (fails > 60) break; try { Thread.sleep(800) } catch (eS: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eS) } } } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }
    }

    override fun onBind(intent: Intent?): IBinder? { return null }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        var act: String = intent?.getAction() ?: "START"
        if (act.equals("STOP")) {
            val ctrl = lastCtrl; val svc = lastSvc
            if (ctrl.isNotEmpty()) Thread { try {
                val body = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body><u:Stop xmlns:u=\"$svc\"><InstanceID>0</InstanceID></u:Stop></s:Body></s:Envelope>"
                val c = java.net.URL(ctrl).openConnection() as java.net.HttpURLConnection
                try { c.requestMethod = "POST"; c.connectTimeout = 2500; c.readTimeout = 2500; c.doOutput = true; c.setRequestProperty("Content-Type", "text/xml; charset=utf-8"); c.setRequestProperty("SOAPAction", "\"$svc#Stop\""); c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }; c.responseCode } finally { com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(c) }
            } catch (e: Exception) { android.util.Log.w("RabieDLNA", "Stop command failed", e) } }.start()
            try { wifi?.let { if (it.isHeld) it.release() } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
 proxy191.stop(); try { com.rabie.tv2.MovieRelay172.shutdown() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; try { com.rabie.tv2.MovieRelay174.shutdown() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; try { if (wake != null && wake!!.isHeld) wake!!.release() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; stopForeground(true); stopSelf(); return android.app.Service.START_NOT_STICKY }
        try { var pm: PowerManager = getSystemService(Context.POWER_SERVICE) as PowerManager; if (wake == null) wake = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Rabie:dlnacast"); wake!!.setReferenceCounted(false); wake!!.acquire(6L * 3600000L) } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
        try { startForeground(5150, buildNotif()) } catch (e: Exception) { android.util.Log.e("RabieDLNA", "Foreground notification failed", e); stopSelf(); return START_NOT_STICKY }
        try {
            val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as android.net.wifi.WifiManager
            if (wifi == null) wifi = wm.createWifiLock(android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Rabie:dlna-wifi").apply { setReferenceCounted(false) }
            if (wifi?.isHeld != true) wifi?.acquire()
        } catch (e: Exception) { android.util.Log.w("RabieDLNA", "Wi-Fi lock unavailable", e) }
        return android.app.Service.START_NOT_STICKY }
    override fun onDestroy() {
        proxy191.stop()
        try { com.rabie.tv2.MovieRelay172.shutdown() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
        try { com.rabie.tv2.MovieRelay174.shutdown() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
        try { wifi?.let { if (it.isHeld) it.release() }; wifi = null } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
        try { wake?.let { if (it.isHeld) it.release() }; wake = null } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
        super.onDestroy()
    }
    private fun buildNotif(): Notification { try { var nm: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
if (Build.VERSION.SDK_INT >= 26) { var ch: NotificationChannel = NotificationChannel("dlna_cast", "بث الشاشة", NotificationManager.IMPORTANCE_LOW); nm.createNotificationChannel(ch) }
var bldr: Notification.Builder = (if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "dlna_cast") else Notification.Builder(this))
val open = PendingIntent.getActivity(this, 5152, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0))
bldr.setContentIntent(open)
bldr.setContentTitle("📡 البث يعمل إلى الشاشة").setContentText(if (lastTitle.isEmpty()) "القناة تُبث الآن — الهاتف هو المصدر" else lastTitle).setSmallIcon(android.R.drawable.ic_media_play).setOngoing(true)
try { var si: PendingIntent = PendingIntent.getService(this, 5151, Intent(this, DlnaCastService::class.java).setAction("STOP"), (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)); bldr.addAction(android.R.drawable.ic_delete, "⏹ إيقاف البث", si) } catch (eA: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eA) }
return bldr.build() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; return Notification() }
}
