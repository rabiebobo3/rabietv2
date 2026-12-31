package com.rabie.tv2.features.dlna.live

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import com.rabie.tv2.features.dlna.movie.MovieRelay172
import com.rabie.tv2.features.dlna.movie.MovieRelay174
import com.rabie.tv2.application.composition.main.MainActivityEntryPoint191
import com.rabie.tv2.domain.dlna.DlnaSendPolicy191
import com.rabie.tv2.domain.dlna.DlnaControlPolicy191

class DlnaCastService : Service() {
    companion object {
        internal val sessionOwner191 = DlnaServiceSessionOwner191()
        val proxy191 get() = sessionOwner191.proxy

        fun startCast(ctx: Context, title: String, ctrl: String, svc: String) { try { sessionOwner191.lastTitle = title; if (!ctrl.isEmpty()) sessionOwner191.lastControlUrl = ctrl; if (!svc.isEmpty()) sessionOwner191.lastServiceType = svc
var it2: Intent = Intent(ctx, DlnaCastService::class.java); it2.setAction("START")
if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(it2) else ctx.startService(it2) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }


    }

    override fun onBind(intent: Intent?): IBinder? { return null }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        var act: String = intent?.getAction() ?: "START"
        if (act.equals("STOP")) {
            val ctrl = sessionOwner191.lastControlUrl; val svc = sessionOwner191.lastServiceType
            if (ctrl.isNotEmpty()) Thread { try {
                val body = DlnaSendPolicy191.serviceStopEnvelope(svc)
                val c = java.net.URL(ctrl).openConnection() as java.net.HttpURLConnection
                try { c.requestMethod = "POST"; c.connectTimeout = 2500; c.readTimeout = 2500; c.doOutput = true; c.setRequestProperty("Content-Type", "text/xml; charset=utf-8"); c.setRequestProperty("SOAPAction", DlnaControlPolicy191.soapAction(svc, "Stop")); c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }; c.responseCode } finally { com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(c) }
            } catch (e: Exception) { android.util.Log.w("RabieDLNA", "Stop command failed", e) } }.start()
            sessionOwner191.releaseWifiLock()
 proxy191.stop(); try { com.rabie.tv2.features.dlna.movie.MovieRelay172.shutdown() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; try { com.rabie.tv2.features.dlna.movie.MovieRelay174.shutdown() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; sessionOwner191.releaseWakeLock(); stopForeground(true); stopSelf(); return android.app.Service.START_NOT_STICKY }
        sessionOwner191.acquireWakeLock(this)
        try { startForeground(5150, buildNotif()) } catch (e: Exception) { android.util.Log.e("RabieDLNA", "Foreground notification failed", e); stopSelf(); return START_NOT_STICKY }
        sessionOwner191.acquireWifiLock(this)
        return android.app.Service.START_NOT_STICKY }
    override fun onDestroy() {
        proxy191.stop()
        try { com.rabie.tv2.features.dlna.movie.MovieRelay172.shutdown() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        try { com.rabie.tv2.features.dlna.movie.MovieRelay174.shutdown() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        sessionOwner191.destroyLocks()
        super.onDestroy()
    }
    private fun buildNotif(): Notification { try { var nm: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
if (Build.VERSION.SDK_INT >= 26) { var ch: NotificationChannel = NotificationChannel("dlna_cast", "بث الشاشة", NotificationManager.IMPORTANCE_LOW); nm.createNotificationChannel(ch) }
var bldr: Notification.Builder = (if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "dlna_cast") else Notification.Builder(this))
val open = MainActivityEntryPoint191.contentIntent(this, 5152, PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0))
bldr.setContentIntent(open)
bldr.setContentTitle("📡 البث يعمل إلى الشاشة").setContentText(if (sessionOwner191.lastTitle.isEmpty()) "القناة تُبث الآن — الهاتف هو المصدر" else sessionOwner191.lastTitle).setSmallIcon(android.R.drawable.ic_media_play).setOngoing(true)
try { var si: PendingIntent = PendingIntent.getService(this, 5151, Intent(this, DlnaCastService::class.java).setAction("STOP"), (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)); bldr.addAction(android.R.drawable.ic_delete, "⏹ إيقاف البث", si) } catch (eA: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA) }
return bldr.build() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return Notification() }
}
