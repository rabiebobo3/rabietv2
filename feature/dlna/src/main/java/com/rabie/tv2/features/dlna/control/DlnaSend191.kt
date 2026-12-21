package com.rabie.tv2.features.dlna.control

import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.dlna.DlnaSendPolicy191

/** DLNA send fallback order and SOAP construction, with no screen/UI dependency. */
class DlnaSend191(
    private val dlnaControl191: DlnaControlTransport191,
    private val mime: (String) -> String,
    private val proxyUrl: (String) -> String,
    private val prepareRelay: (String) -> String,
    private val relayMime: (String) -> String,
    private val postMovie: (String, String, String, String) -> Pair<Int, String>,
    private val startProxy: () -> Unit,
    private val current: () -> Boolean
) {
    data class Result(val sent: Boolean, val service: String, val detail: String)

    fun send(
        ctrl: String,
        url: String,
        title: String,
        prepared187: Boolean,
        movieLocal171: Boolean,
        commandTicket: Long = dlnaControl191.beginCommand()
    ): Result {
        if (!current()) return Result(false, "", "")
        var detail172 = ""
        fun post172(action: String, body: String): Int {
            if (!current()) throw java.io.InterruptedIOException("Replaced DLNA command")
            if (!movieLocal171) return dlnaControl191.post(commandTicket, ctrl, action, body)
            dlnaControl191.lastAction = action
            val result172 = postMovie(
                ctrl,
                if (dlnaControl191.serviceType.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else dlnaControl191.serviceType,
                action,
                body
            )
            detail172 = action + ": " + result172.second
            return result172.first
        }

        val svc = if (dlnaControl191.serviceType.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else dlnaControl191.serviceType
        val escT = DlnaSendPolicy191.escapeXml(title)
        val stopB = DlnaSendPolicy191.stopEnvelope(svc)
        startProxy()
        val candidates = DlnaSendPolicy191.planCandidates(
            url = url,
            prepared187 = prepared187,
            movieLocal171 = movieLocal171,
            mime = mime,
            proxyUrl = proxyUrl,
            prepareRelay = prepareRelay,
            relayMime = relayMime
        )
        var sent = false
        val playVars = DlnaSendPolicy191.playEnvelopes(svc)
        outer2@ for (candidate in candidates) {
            val bU = DlnaSendPolicy191.escapeXml(candidate.url)
            for (vi in 0 until 2) {
                val bSet = DlnaSendPolicy191.setUriEnvelope(svc, bU, escT, candidate.mime, vi == 0)
                for (playBody in playVars) {
                    try {
                        post172("Stop", stopB)
                    } catch (eS0: Exception) {
                        Diag.swallowed(eS0)
                    }
                    val ok1 = post172("SetAVTransportURI", bSet)
                    if (ok1 in 200..299) {
                        val ok2 = post172("Play", playBody)
                        if (ok2 in 200..299) {
                            sent = true
                            break@outer2
                        }
                    }
                }
            }
        }
        return Result(sent && current(), svc, detail172)
    }
}
