package com.rabie.tv2.features.cast.service

import com.rabie.tv2.domain.cast.CastProxySessionOwner191

import com.rabie.tv2.R

import android.app.*;
import android.content.*;
import android.net.wifi.WifiManager;
import android.os.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.castproxy.CastRelay143;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.util.concurrent.Executors;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.dlna.live.DlnaCastService
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.sources.*
/** Cast-only lifetime owner. No references to or commands for DlnaCastService. */
class CastProxyService143 : Service() {
    companion object {
        internal val sessionOwner191 = CastProxySessionOwner191()
        val active get() = sessionOwner191.active
        private val main = Handler(Looper.getMainLooper())
        fun start(context: Context, url: String, live: Boolean, title: String, headers: Map<String, String>, callback: (String?, String?) -> Unit) {
            val ticket = sessionOwner191.begin(callback)
            val intent = Intent(context, CastProxyService143::class.java).setAction("START")
                .putExtra("url", url).putExtra("live", live).putExtra("title", title).putExtra("generation", ticket)
                .putExtra("headers", org.json.JSONObject(headers).toString())
            try { if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent) else context.startService(intent) }
            catch (e: Exception) { sessionOwner191.cancelIfCurrent(ticket); callback(null, "تعذر بدء خدمة Cast في الخلفية") }
        }
        fun stop(context: Context) { sessionOwner191.cancel(); context.stopService(Intent(context, CastProxyService143::class.java)) }
        private fun lanIp(): String? {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
            var fallback: String? = null
            while (interfaces.hasMoreElements()) {
                val net = interfaces.nextElement()
                if (!net.isUp || net.isLoopback) continue
                val addresses = net.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (address is Inet4Address && !address.isLoopbackAddress && address.isSiteLocalAddress) {
                        if (net.name.startsWith("wlan") || net.name.startsWith("eth")) return address.hostAddress
                        fallback = address.hostAddress
                    }
                }
            }
            return fallback
        }
    }
    private val executor = Executors.newSingleThreadExecutor()
    private var ownedGeneration = -1
    @Volatile private var relay: CastRelay143? = null
    private var wake: PowerManager.WakeLock? = null
    private var wifi: WifiManager.WifiLock? = null
    private var diagnosticLive144 = false
    private var mediaClient144: com.google.android.gms.cast.framework.media.RemoteMediaClient? = null
    private val mediaCallback144 = object : com.google.android.gms.cast.framework.media.RemoteMediaClient.Callback() {
        override fun onMediaError(error: com.google.android.gms.cast.MediaError) {
            if (!diagnosticLive144) return
            val code = error.detailedErrorCode?.toString() ?: "غير محدد"
            val reason = error.reason?.takeIf { it.matches(Regex("[A-Z_]{1,64}")) } ?: "MEDIA_ERROR"
            val text = "Cast: " + code + " — " + reason
            val detail = text + " | مقاطع=" + (relay?.bufferedSegments() ?: 0) + " | إعادة اتصال=" + (relay?.reconnects() ?: 0)
            getSharedPreferences("cast_proxy_diagnostics", MODE_PRIVATE).edit().putString("last_error", detail).apply()
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(6150, notification(detail))
            android.widget.Toast.makeText(applicationContext, text, android.widget.Toast.LENGTH_LONG).show()
        }
    }
    private fun observeMedia144() {
        try {
            mediaClient144?.unregisterCallback(mediaCallback144)
            mediaClient144 = sessions?.currentCastSession?.remoteMediaClient
            mediaClient144?.registerCallback(mediaCallback144)
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }
    private var sessions: SessionManager? = null
    private val sessionListener = object : SessionManagerListener<CastSession> {
        override fun onSessionStarting(s: CastSession) {}
        override fun onSessionStarted(s: CastSession, id: String) { observeMedia144() }
        override fun onSessionStartFailed(s: CastSession, code: Int) {}
        override fun onSessionEnding(s: CastSession) {}
        override fun onSessionEnded(s: CastSession, code: Int) { sessionOwner191.cancel(); stopSelf() }
        override fun onSessionResuming(s: CastSession, id: String) {}
        override fun onSessionResumed(s: CastSession, suspended: Boolean) { observeMedia144() }
        override fun onSessionResumeFailed(s: CastSession, code: Int) {}
        override fun onSessionSuspended(s: CastSession, code: Int) {}
    }
    override fun onCreate() {
        super.onCreate()
        try { sessions = CastContext.getSharedInstance(this).sessionManager; sessions?.addSessionManagerListener(sessionListener, CastSession::class.java); observeMedia144() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") { sessionOwner191.cancel(); stopSelf(); return START_NOT_STICKY }
        val url = intent?.getStringExtra("url") ?: run { stopSelf(); return START_NOT_STICKY }
        diagnosticLive144 = intent.getBooleanExtra("live", false)
        val title = intent.getStringExtra("title") ?: "Rabie TV"
        val id = intent.getIntExtra("generation", -1)
        if (!sessionOwner191.isCurrent(id)) { stopSelf(startId); return START_NOT_STICKY }
        ownedGeneration = id
        try { startForeground(6150, notification(title)); sessionOwner191.markActive(id, true) }
        catch (e: Exception) { finishReady(id, null, "تعذر إظهار خدمة البث"); stopSelf(); return START_NOT_STICKY }
        try {
            if (wake == null) wake = (getSystemService(POWER_SERVICE) as PowerManager).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Rabie:cast-proxy").apply { setReferenceCounted(false) }
            if (wake?.isHeld != true) wake?.acquire(6 * 60 * 60 * 1000L)
            if (wifi == null) wifi = (applicationContext.getSystemService(WIFI_SERVICE) as WifiManager).createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Rabie:cast-proxy-wifi").apply { setReferenceCounted(false) }
            if (wifi?.isHeld != true) wifi?.acquire()
        } catch (e: Exception) { android.util.Log.w("RabieCastProxy", "Power lock unavailable") }
        relay?.close()
        executor.execute {
            if (!sessionOwner191.isCurrent(id)) return@execute
            val headers = HashMap<String, String>()
            val obj = org.json.JSONObject(intent.getStringExtra("headers") ?: "{}")
            val keys = obj.keys(); while (keys.hasNext()) { val key = keys.next(); headers[key] = obj.getString(key) }
            var engine: CastRelay143? = null
            try {
                val ip = lanIp() ?: throw java.io.IOException("No LAN address")
                engine = CastRelay143(url, intent.getBooleanExtra("live", false), headers)
                relay = engine
                if (!engine.start()) throw java.io.IOException(engine.error())
                if (!sessionOwner191.isCurrent(id)) { engine.close(); return@execute }
                finishReady(id, "http://$ip:${engine.port()}${engine.mediaPath()}", null)
            } catch (e: Exception) {
                engine?.close()
                if (sessionOwner191.isCurrent(id)) { finishReady(id, null, "تعذر تجهيز بروكسي Cast؛ تأكد من الشبكة وصلاحية البث"); stopSelf(startId) }
            }
        }
        return START_NOT_STICKY
    }
    private fun finishReady(id: Int, url: String?, error: String?) {
        main.post { sessionOwner191.complete(id, url, error) }
    }
    private fun notification(title: String): Notification {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel("cast_proxy_143", "بث Chromecast", NotificationManager.IMPORTANCE_LOW))
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        val stop = PendingIntent.getService(this, 6151, Intent(this, CastProxyService143::class.java).setAction("STOP"), flags)
        val open = PendingIntent.getActivity(this, 6152, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), flags)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "cast_proxy_143") else Notification.Builder(this)
        return builder.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("Chromecast — بروكسي الهاتف يعمل")
            .setContentText(title).setContentIntent(open).setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "إيقاف البروكسي", stop).build()
    }
    override fun onDestroy() {
        // Retire only this instance's callback generation; a replacement service may already own
        // a newer generation while Android finishes destroying this instance.
        if (ownedGeneration >= 0) sessionOwner191.retireIfCurrent(ownedGeneration)
        try { mediaClient144?.unregisterCallback(mediaCallback144); mediaClient144 = null } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        try { sessions?.removeSessionManagerListener(sessionListener, CastSession::class.java) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        relay?.close(); relay = null; executor.shutdownNow()
        try { wake?.let { if (it.isHeld) it.release() } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        try { wifi?.let { if (it.isHeld) it.release() } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        stopForeground(true)
        super.onDestroy()
    }
}
