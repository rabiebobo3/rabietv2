package com.rabie.tv2.features.sources.servers

import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.recovery.LiveFailoverProbePolicy191

/** Android/App effects required to run Sources-owned background failover probes. */
interface LiveFailoverProbeHost191 {
    val servers: List<ServerRecord>
    val activeServerId: String
    val failoverIndex: Int
    val failoverBusy: Boolean
    var mirrorIndex: Int

    /** A lease is captured before the request and checked again when its callback is delivered. */
    fun sourceLease(): () -> Boolean
    fun probe(url: String, method: String, connectTimeoutMillis: Int, readTimeoutMillis: Int, result: (Int?) -> Unit)
    fun postToUi(action: Runnable)
    fun screenOpen(): Boolean
    fun addDebug(message: String)
    fun activatePrimary(reason: String)
}

/** Owns Sources' background mirror race and automatic return-to-primary workflows. */
class LiveFailoverProbeCoordinator191(private val host: LiveFailoverProbeHost191) {
    fun startMirrorRace() {
        try {
            val selection = LiveFailoverProbePolicy191.nextMirror(
                host.servers,
                host.activeServerId,
                host.mirrorIndex,
                System.currentTimeMillis()
            ) ?: return
            host.mirrorIndex = selection.nextIndex
            val candidate = selection.server ?: return
            val url = selection.probeUrl ?: return
            val isCurrent = host.sourceLease()
            host.probe(url, "HEAD", 5000, 5000) { code ->
                host.postToUi(Runnable {
                    if (!isCurrent()) return@Runnable
                    host.addDebug("سباق المرايا: ${candidate.name} → ${code?.toString() ?: "فشل"}")
                })
            }
        } catch (error: Exception) {
            Diag.swallowed(error)
        }
    }

    fun tryReturnToPrimary() {
        try {
            if (host.failoverIndex <= 0 || host.failoverBusy || host.servers.isEmpty()) return
            val primary = host.servers[0]
            if (primary.id == host.activeServerId) return
            val url = LiveFailoverProbePolicy191.primaryProbeUrl(primary) ?: return
            val isCurrent = host.sourceLease()
            host.probe(url, "GET", 4000, 4000) { code ->
                if (code == null || code <= 0) return@probe
                host.postToUi(Runnable {
                    if (isCurrent() && host.screenOpen()) {
                        host.activatePrimary("رجوع تلقائي للسيرفر الأساسي")
                    }
                })
            }
        } catch (error: Exception) {
            Diag.swallowed(error)
        }
    }
}
