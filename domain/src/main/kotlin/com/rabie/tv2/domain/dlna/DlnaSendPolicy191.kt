package com.rabie.tv2.domain.dlna

/**
 * Pure-JVM DLNA send fallback candidate ordering, XML escaping, and SOAP/DIDL-Lite envelope
 * construction extracted from DlnaSend191 (continuation 100).
 */
object DlnaSendPolicy191 {
    data class Candidate(val url: String, val mime: String)

    private const val ENVELOPE_HEAD =
        "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>"
    private const val ENVELOPE_FOOT = "</s:Body></s:Envelope>"
    private const val PROTOCOL_INFO = "DLNA.ORG_OP=01;DLNA.ORG_CI=0"

    fun escapeXml(value: String): String =
        value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    fun stopEnvelope(service: String): String =
        "$ENVELOPE_HEAD<u:Stop xmlns:u=\"$service\"><InstanceID>0</InstanceID></u:Stop>$ENVELOPE_FOOT"

    /** Exact compact body retained by the foreground Service's legacy STOP callback. */
    fun serviceStopEnvelope(service: String): String =
        "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body><u:Stop xmlns:u=\"$service\"><InstanceID>0</InstanceID></u:Stop></s:Body></s:Envelope>"

    /** Transport-status probe body; URLConnection ownership and polling cadence remain Host-owned. */
    fun transportInfoEnvelope(service: String): String =
        "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:GetTransportInfo xmlns:u=\"$service\"><InstanceID>0</InstanceID></u:GetTransportInfo></s:Body></s:Envelope>"

    /** Extracts the legacy CurrentTransportState slice without imposing XML/parser recovery. */
    fun transportState(response: String): String? {
        val start = response.indexOf("<CurrentTransportState>")
        if (start < 0) return null
        val end = response.indexOf("</CurrentTransportState>", start)
        if (end <= start) return null
        // Preserve the source offset (+22), including its existing boundary behavior; correcting
        // that parser quirk is a separate behavior change from assigning ownership to Domain.
        return response.substring(start + 22, end).trim()
    }

    /** MIME mapping used by the live DLNA sender, including its legacy substring/fallback rules. */
    fun streamMime(url: String): String = try {
        val lower = url.toLowerCase()
        when {
            lower.contains(".m3u8") -> "application/vnd.apple.mpegurl"
            lower.contains(".ts") -> "video/mp2t"
            lower.contains(".mp4") -> "video/mp4"
            lower.contains(".mkv") -> "video/x-matroska"
            else -> "video/mpeg"
        }
    } catch (_: Exception) {
        "video/mpeg"
    }

    fun playEnvelopes(service: String): List<String> = listOf(
        "$ENVELOPE_HEAD<u:Play xmlns:u=\"$service\"><InstanceID>0</InstanceID><Speed>1</Speed></u:Play>$ENVELOPE_FOOT",
        "$ENVELOPE_HEAD<u:Play xmlns:u=\"$service\"><InstanceID>0</InstanceID></u:Play>$ENVELOPE_FOOT"
    )

    fun setUriEnvelope(
        service: String,
        escapedUrl: String,
        escapedTitle: String,
        mime: String,
        includeDidl: Boolean
    ): String {
        val didl = if (includeDidl) {
            "&lt;DIDL-Lite xmlns=&quot;urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/&quot; " +
                "xmlns:dc=&quot;http://purl.org/dc/elements/1.1/&quot; " +
                "xmlns:upnp=&quot;urn:schemas-upnp-org:metadata-1-0/upnp/&quot;&gt;" +
                "&lt;item id=&quot;0&quot; parentID=&quot;0&quot; restricted=&quot;1&quot;&gt;" +
                "&lt;dc:title&gt;$escapedTitle&lt;/dc:title&gt;" +
                "&lt;upnp:class&gt;object.item.videoItem&lt;/upnp:class&gt;" +
                "&lt;res protocolInfo=&quot;http-get:*:$mime:$PROTOCOL_INFO&quot;&gt;$escapedUrl&lt;/res&gt;" +
                "&lt;/item&gt;&lt;/DIDL-Lite&gt;"
        } else {
            ""
        }
        return "$ENVELOPE_HEAD<u:SetAVTransportURI xmlns:u=\"$service\"><InstanceID>0</InstanceID>" +
            "<CurrentURI>$escapedUrl</CurrentURI><CurrentURIMetaData>$didl</CurrentURIMetaData>" +
            "</u:SetAVTransportURI>$ENVELOPE_FOOT"
    }

    fun planCandidates(
        url: String,
        prepared187: Boolean,
        movieLocal171: Boolean,
        mime: (String) -> String,
        proxyUrl: (String) -> String,
        prepareRelay: (String) -> String,
        relayMime: (String) -> String
    ): List<Candidate> {
        val low = url.lowercase()
        val m0 = mime(url)
        val out = ArrayList<Candidate>()
        if (prepared187) {
            val pu = proxyUrl(url)
            if (pu.isNotEmpty()) out.add(Candidate(pu, "video/mp2t"))
        } else if (low.contains(".m3u8")) {
            val pu = proxyUrl(url)
            if (pu.isNotEmpty()) out.add(Candidate(pu, "video/mp2t"))
            out.add(Candidate(url, m0))
            val tsUrl = url.replace(".m3u8", ".ts")
            out.add(Candidate(tsUrl, "video/mp2t"))
            val pu2 = proxyUrl(tsUrl)
            if (pu2.isNotEmpty()) out.add(Candidate(pu2, "video/mp2t"))
        } else if (movieLocal171) {
            val pu = prepareRelay(url)
            if (pu.isNotEmpty()) out.add(Candidate(pu, relayMime(url)))
            out.add(Candidate(url, m0))
        } else {
            out.add(Candidate(url, m0))
            val pu = proxyUrl(url)
            if (pu.isNotEmpty()) out.add(Candidate(pu, "video/mp2t"))
        }
        return out
    }
}
