package com.rabie.tv2.features.sources.servers

import com.android.volley.RequestQueue
import com.rabie.tv2.domain.sources.SourceRequestCoordinator191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host

/** Per-screen owner of source request resources. Never retains an Activity or a View. */
internal class SourceRequests191 : com.rabie.tv2.application.SourceRequestAccess191 {
    override lateinit var requestQueue: RequestQueue
    lateinit var portalRequestQueue: RequestQueue
    lateinit var stalkerPageRequestQueue: RequestQueue
    override var requestTag: Any = Any()
    /** Domain-owned request identity; Android queues remain resource adapters here. */
    val coordinator = SourceRequestCoordinator191()
    /** Owns bootstrap/reconnect retries independently from the active-server generation. */
    val stalkerSessionAttempts191 = com.rabie.tv2.domain.sources.StalkerSessionAttemptOwner191()
    override val generations get() = coordinator.generations()
    override fun handoffKnown191(url: String, destination: com.rabie.tv2.portal.PlaybackDestination, control: String): Boolean =
        ultimate187Host?.handoffKnown(url, destination, control) == true
    override fun headersFor191(url: String): Map<String, String>? = ultimate187Host?.headersFor(url)
    val playlist get() = coordinator.playlists()
    val catalogueReady get() = this::requestQueue.isInitialized
    val portalReady get() = this::portalRequestQueue.isInitialized
    val pageReady get() = this::stalkerPageRequestQueue.isInitialized

    fun cancelTagged() {
        // SourceCancellation191 has already advanced the generations. Retire each active
        // protocol request and disconnect its exact Volley Request before queue-wide fallback.
        stalkerSessionAttempts191.invalidate()
        coordinator.invalidateProtocolRequests()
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
