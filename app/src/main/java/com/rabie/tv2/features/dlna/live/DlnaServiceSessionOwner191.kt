package com.rabie.tv2.features.dlna.live

import android.content.Context
import android.net.wifi.WifiManager
import android.os.PowerManager
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.dlna.live.DlnaProxyServer191

/**
 * Owns the long-lived resources and metadata of the phone-as-DLNA-source service.
 * The Android Service remains responsible for foreground notifications and command delivery;
 * this owner centralizes the proxy and the two power resources without changing their policies.
 */
internal class DlnaServiceSessionOwner191 {
    val proxy = DlnaProxyServer191 { error -> Diag.swallowed(error) }

    var lastControlUrl: String = ""
    var lastServiceType: String = "urn:schemas-upnp-org:service:AVTransport:1"
    var lastTitle: String = ""

    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    internal val wakeLockHeld: Boolean get() = wakeLock?.isHeld == true
    internal val wifiLockHeld: Boolean get() = wifiLock?.isHeld == true

    fun acquireWakeLock(context: Context) {
        try {
            val manager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (wakeLock == null) wakeLock = manager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Rabie:dlnacast")
            wakeLock!!.setReferenceCounted(false)
            wakeLock!!.acquire(6L * 3600000L)
        } catch (error: Exception) {
            Diag.swallowed(error)
        }
    }

    fun acquireWifiLock(context: Context) {
        try {
            val manager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            if (wifiLock == null) wifiLock = manager.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Rabie:dlna-wifi").apply {
                setReferenceCounted(false)
            }
            if (wifiLock?.isHeld != true) wifiLock?.acquire()
        } catch (error: Exception) {
            Diag.swallowed(error)
        }
    }

    /** Kept separate so STOP retains the original wifi -> proxy/relay -> wake release order. */
    fun releaseWifiLock() {
        try { wifiLock?.let { if (it.isHeld) it.release() } }
        catch (error: Exception) { Diag.swallowed(error) }
    }

    fun releaseWakeLock() {
        try { wakeLock?.let { if (it.isHeld) it.release() } }
        catch (error: Exception) { Diag.swallowed(error) }
    }

    /** onDestroy retains the original release-and-clear semantics. */
    fun destroyLocks() {
        try { wifiLock?.let { if (it.isHeld) it.release() }; wifiLock = null }
        catch (error: Exception) { Diag.swallowed(error) }
        try { wakeLock?.let { if (it.isHeld) it.release() }; wakeLock = null }
        catch (error: Exception) { Diag.swallowed(error) }
    }
}
