package com.rabie.tv2.features.sources.servers

import com.android.volley.RequestQueue
import com.rabie.tv2.domain.sources.PlaylistRequestOwner191
import com.rabie.tv2.domain.sources.RequestGenerations191
import java.util.concurrent.atomic.AtomicInteger
import com.rabie.tv2.features.sources.stalker.Ultimate187Host

/** Per-screen owner of source request resources. Never retains an Activity or a View. */
internal class SourceRequests191 {
    lateinit var requestQueue: RequestQueue
    lateinit var portalRequestQueue: RequestQueue
    lateinit var stalkerPageRequestQueue: RequestQueue
    var requestTag: Any = Any()
    val stalkerSessionAttempts191 = com.rabie.tv2.domain.sources.StalkerSessionAttemptOwner191()
    val generations = RequestGenerations191()
    val stalkerLiveSnapshotRecovery191 = com.rabie.tv2.domain.sources.StalkerLiveSnapshotRecovery191()
    val playlist = PlaylistRequestOwner191()
    val m3uGeneration = AtomicInteger()
    val catalogueReady get() = this::requestQueue.isInitialized
    val portalReady get() = this::portalRequestQueue.isInitialized
    val pageReady get() = this::stalkerPageRequestQueue.isInitialized

    fun cancelTagged() {
        stalkerSessionAttempts191.invalidate()
        generations.invalidateStalkerContent()
        stalkerLiveSnapshotRecovery191.reset()
        if (catalogueReady) requestQueue.cancelAll(requestTag)
        if (portalReady) portalRequestQueue.cancelAll(requestTag)
        if (pageReady) stalkerPageRequestQueue.cancelAll(requestTag)
    }
    fun stopCatalogue() { if (catalogueReady) requestQueue.stop() }
    fun stopPortal() { if (portalReady) portalRequestQueue.stop() }
    fun stopPages() { if (pageReady) stalkerPageRequestQueue.stop() }
    var networkCallback169: android.net.ConnectivityManager.NetworkCallback? = null
    var ultimate187Host: Ultimate187Host? = null
}
